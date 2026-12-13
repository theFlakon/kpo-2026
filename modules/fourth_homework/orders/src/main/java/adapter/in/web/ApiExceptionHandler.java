package adapter.in.web;

import domain.exception.InvalidValueException;
import domain.exception.UnknownOrderException;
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
 * Перевод исключений в ответы {@code application/problem+json}
 * (RFC 9457) с кодом и понятным описанием.
 */
@Slf4j
@RestControllerAdvice
public final class ApiExceptionHandler {

    /**
     * Некорректные данные.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(InvalidValueException.class)
    public ResponseEntity<ProblemDetail> invalid(InvalidValueException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Тело запроса не JSON или не той формы.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> unreadable(
            HttpMessageNotReadableException e) {
        return problem(HttpStatus.BAD_REQUEST, "Тело запроса должно быть "
                + "JSON вида {\"amount\": 100.00, \"description\": \"...\"}");
    }

    /**
     * Идентификатор заказа — не UUID.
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
     * Заказа нет.
     *
     * @param e исключение
     * @return 404
     */
    @ExceptionHandler(UnknownOrderException.class)
    public ResponseEntity<ProblemDetail> notFound(UnknownOrderException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Все остальные исключения.
     *
     * @param e исключение
     * @return код самой ошибки, если она его знает, иначе 500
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
                "Внутренняя ошибка Orders");
    }

    /**
     * Собирает ответ в формате Problem Details.
     *
     * @param status код ответа
     * @param detail описание ошибки
     * @return ответ
     */
    private static ResponseEntity<ProblemDetail> problem(HttpStatusCode status,
                                                         String detail) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetail.forStatusAndDetail(status, detail));
    }
}
