package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.ArtifactMissingException;
import application.StoreUnavailableException;
import domain.exception.InvalidTextException;
import domain.exception.UnknownReportException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;

@DisplayName("ApiExceptionHandler — ошибки как понятные ответы")
class ApiExceptionHandlerTest {

    private static final int BAD_REQUEST = 400;

    private static final int NOT_FOUND = 404;

    private static final int METHOD_NOT_ALLOWED = 405;

    private static final int INTERNAL_SERVER_ERROR = 500;

    private static final int BAD_GATEWAY = 502;

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private static void assertProblem(ResponseEntity<ProblemDetail> response,
                                      int status) {
        assertEquals(status, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON,
                response.getHeaders().getContentType());
        assertEquals(status, response.getBody().getStatus());
    }

    @Test
    @DisplayName("некорректные данные → 400 с текстом правила")
    void invalidValue() {
        ResponseEntity<ProblemDetail> response =
                handler.invalid(InvalidTextException.blank("Имя студента"));

        assertProblem(response, BAD_REQUEST);
        assertTrue(response.getBody().getDetail().contains("Имя студента"));
    }

    @Test
    @DisplayName("нет отчёта или файла → 404")
    void notFound() {
        assertProblem(handler.notFound(
                new UnknownReportException(UUID.randomUUID())), NOT_FOUND);
        assertProblem(handler.notFound(
                new ArtifactMissingException(UUID.randomUUID())), NOT_FOUND);
    }

    @Test
    @DisplayName("Store недоступен → 502 с названием сервиса")
    void storeUnavailable() {
        ResponseEntity<ProblemDetail> response = handler.storeUnavailable(
                new StoreUnavailableException("ответил кодом 500"));

        assertProblem(response, BAD_GATEWAY);
        assertTrue(response.getBody().getDetail().contains("store"));
    }

    @Test
    @DisplayName("нечитаемое тело → 400; ошибка Spring сохраняет код; чужая → 500")
    void otherExceptions() {
        assertProblem(handler.unreadable(new IllegalStateException()),
                BAD_REQUEST);
        assertProblem(handler.other(
                new HttpRequestMethodNotSupportedException("PUT")),
                METHOD_NOT_ALLOWED);
        assertProblem(handler.other(new IllegalStateException("boom")),
                INTERNAL_SERVER_ERROR);
    }
}
