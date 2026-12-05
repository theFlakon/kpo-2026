package adapter.in.web;

import application.ArtifactMissingException;
import application.StoreUnavailableException;
import domain.exception.InvalidValueException;
import domain.exception.UnknownReportException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Перевод исключений в ответы с понятным описанием.
 *
 * <p>Любая ошибка — это JSON {@code application/problem+json} с кодом
 * и текстом, а не пустой ответ. Недоступность Store — 502: Analysis
 * работает, но сервис, от которого он зависит, нет. Ошибки самого
 * Spring MVC уже знают свой код и описание ({@link ErrorResponse});
 * неожиданная ошибка — 500 с общим текстом, подробности только в журнале.
 */
@Slf4j
@RestControllerAdvice
public final class ApiExceptionHandler {

    /**
     * Данные сдачи или заданий некорректны.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(InvalidValueException.class)
    public ResponseEntity<ProblemDetail> invalid(InvalidValueException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Тело запроса не удалось разобрать.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler({HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ProblemDetail> unreadable(Exception e) {
        return problem(HttpStatus.BAD_REQUEST,
                "Запрос не удалось разобрать: проверьте формат полей");
    }

    /**
     * Отчёта или файла нет.
     *
     * @param e исключение
     * @return 404
     */
    @ExceptionHandler({UnknownReportException.class,
        ArtifactMissingException.class})
    public ResponseEntity<ProblemDetail> notFound(RuntimeException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Store недоступен.
     *
     * @param e исключение
     * @return 502
     */
    @ExceptionHandler(StoreUnavailableException.class)
    public ResponseEntity<ProblemDetail> storeUnavailable(
            StoreUnavailableException e) {
        log.warn("Store недоступен: {}", e.getMessage());
        return problem(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    /**
     * Все остальные исключения.
     *
     * @param e исключение
     * @return ответ с кодом самой ошибки, если она его знает, иначе 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> other(Exception e) {
        if (e instanceof ErrorResponse known) {
            return ResponseEntity.status(known.getStatusCode())
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(known.getBody());
        }
        log.error("Непредвиденная ошибка", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR,
                "Внутренняя ошибка сервиса Analysis");
    }

    /**
     * Собирает ответ в формате Problem Details.
     *
     * @param status код ответа
     * @param detail описание ошибки для клиента
     * @return ответ
     */
    private static ResponseEntity<ProblemDetail> problem(HttpStatusCode status,
                                                         String detail) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetail.forStatusAndDetail(status, detail));
    }
}
