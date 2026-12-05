package adapter.in.web;

import application.DownstreamRejectedException;
import application.InvalidSubmissionException;
import application.ServiceFailedException;
import application.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Перевод исключений в ответы с понятным описанием.
 *
 * <p>Клиент никогда не видит пустой 500 и оборванное соединение: любая
 * ошибка — это JSON {@code application/problem+json} с кодом и текстом.
 * Если виноват соседний сервис, в ответе есть поле {@code service} с его
 * названием:
 * <ul>
 *   <li>сервис не отвечает — 503;</li>
 *   <li>сервис ответил ошибкой сервера — 502;</li>
 *   <li>сервис отклонил запрос (нет объекта, плохие данные) — тот же код,
 *       что у сервиса.</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public final class ApiExceptionHandler {

    /** Имя поля с названием сервиса в ответе. */
    public static final String SERVICE_PROPERTY = "service";

    /** Код 413: у {@code HttpStatus} его имя менялось между версиями. */
    private static final int PAYLOAD_TOO_LARGE = 413;

    /**
     * Запрос на сдачу неполный.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(InvalidSubmissionException.class)
    public ResponseEntity<ProblemDetail> invalid(
            InvalidSubmissionException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Сервис недоступен.
     *
     * @param e исключение
     * @return 503 с названием сервиса
     */
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ProblemDetail> unavailable(
            ServiceUnavailableException e) {
        log.warn("Сервис недоступен: {}", e.getMessage());
        return withService(problem(HttpStatus.SERVICE_UNAVAILABLE,
                "Сервис " + e.getService()
                        + " недоступен. Повторите попытку позже."),
                e.getService());
    }

    /**
     * Сервис ответил ошибкой сервера.
     *
     * @param e исключение
     * @return 502 с названием сервиса и его описанием ошибки
     */
    @ExceptionHandler(ServiceFailedException.class)
    public ResponseEntity<ProblemDetail> failed(ServiceFailedException e) {
        log.warn("Сервис ответил ошибкой: {}", e.getMessage());
        return withService(problem(HttpStatus.BAD_GATEWAY, e.getMessage()),
                e.getService());
    }

    /**
     * Сервис отклонил запрос.
     *
     * @param e исключение
     * @return тот же код и описание, что у сервиса
     */
    @ExceptionHandler(DownstreamRejectedException.class)
    public ResponseEntity<ProblemDetail> rejected(
            DownstreamRejectedException e) {
        return withService(problem(HttpStatusCode.valueOf(e.getStatus()),
                e.getDetail()), e.getService());
    }

    /**
     * Файл больше допустимого размера.
     *
     * @param e исключение
     * @return 413
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> tooLarge(
            MaxUploadSizeExceededException e) {
        return problem(HttpStatusCode.valueOf(PAYLOAD_TOO_LARGE),
                "Файл больше допустимого размера");
    }

    /**
     * Идентификатор в пути не является UUID.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> badArgument(
            MethodArgumentTypeMismatchException e) {
        return problem(HttpStatus.BAD_REQUEST,
                "Некорректное значение параметра «" + e.getName() + "»");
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
                "Внутренняя ошибка Gateway");
    }

    /**
     * Добавляет в ответ название сервиса.
     *
     * @param response ответ
     * @param service  название сервиса
     * @return тот же ответ
     */
    private static ResponseEntity<ProblemDetail> withService(
            ResponseEntity<ProblemDetail> response, String service) {
        response.getBody().setProperty(SERVICE_PROPERTY, service);
        return response;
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
