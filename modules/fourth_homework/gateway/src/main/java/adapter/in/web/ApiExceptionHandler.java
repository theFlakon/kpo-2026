package adapter.in.web;

import application.UnknownRouteException;
import application.UpstreamUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Собственные ошибки Gateway в формате {@code application/problem+json}.
 *
 * <p>Ошибки сервисов сюда не попадают: они пересылаются клиенту как есть.
 */
@Slf4j
@RestControllerAdvice
public final class ApiExceptionHandler {

    /** Имя поля с названием сервиса в ответе. */
    public static final String SERVICE_PROPERTY = "service";

    /**
     * Нет такого пути.
     *
     * @param e исключение
     * @return 404
     */
    @ExceptionHandler(UnknownRouteException.class)
    public ResponseEntity<ProblemDetail> unknownRoute(UnknownRouteException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Сервис не отвечает.
     *
     * @param e исключение
     * @return 503 с названием сервиса
     */
    @ExceptionHandler(UpstreamUnavailableException.class)
    public ResponseEntity<ProblemDetail> unavailable(
            UpstreamUnavailableException e) {
        log.warn("{}: {}", e.getMessage(), e.getCause().getMessage());
        ResponseEntity<ProblemDetail> response =
                problem(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        response.getBody().setProperty(SERVICE_PROPERTY, e.getService());
        return response;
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
                "Внутренняя ошибка Gateway");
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
