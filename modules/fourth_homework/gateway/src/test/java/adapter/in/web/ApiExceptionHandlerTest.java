package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import application.UnknownRouteException;
import application.UpstreamUnavailableException;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@DisplayName("ApiExceptionHandler — собственные ошибки Gateway")
class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    @DisplayName("сервис не отвечает → 503 с названием сервиса")
    void unavailable() {
        ResponseEntity<ProblemDetail> response = handler.unavailable(
                new UpstreamUnavailableException("orders",
                        new IOException("refused")));

        assertEquals(503, response.getStatusCode().value());
        assertEquals("orders", response.getBody().getProperties()
                .get(ApiExceptionHandler.SERVICE_PROPERTY));
    }

    @Test
    @DisplayName("ничей путь → 404; неизвестная ошибка → 500 без подробностей")
    void otherErrors() {
        assertEquals(404, handler.unknownRoute(new UnknownRouteException("x"))
                .getStatusCode().value());

        ResponseEntity<ProblemDetail> response =
                handler.other(new IllegalStateException("секрет"));
        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().getDetail().contains("секрет"));
    }
}
