package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.DownstreamRejectedException;
import application.InvalidSubmissionException;
import application.ServiceFailedException;
import application.ServiceUnavailableException;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@DisplayName("ApiExceptionHandler — понятные ответы вместо пустых 500")
class ApiExceptionHandlerTest {

    private static final int BAD_REQUEST = 400;

    private static final int NOT_FOUND = 404;

    private static final int TOO_LARGE = 413;

    private static final int SERVER_ERROR = 500;

    private static final int BAD_GATEWAY = 502;

    private static final int UNAVAILABLE = 503;

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private static void assertProblem(ResponseEntity<ProblemDetail> response,
                                      int status) {
        assertEquals(status, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON,
                response.getHeaders().getContentType());
        assertEquals(status, response.getBody().getStatus());
    }

    @Test
    @DisplayName("неполная сдача → 400 с текстом")
    void invalidSubmission() {
        ResponseEntity<ProblemDetail> response = handler.invalid(
                new InvalidSubmissionException("Не указан студент"));

        assertProblem(response, BAD_REQUEST);
        assertEquals("Не указан студент", response.getBody().getDetail());
    }

    @Test
    @DisplayName("сервис не отвечает → 503 и название сервиса")
    void unavailable() {
        ResponseEntity<ProblemDetail> response = handler.unavailable(
                new ServiceUnavailableException("store",
                        new IOException("refused")));

        assertProblem(response, UNAVAILABLE);
        assertTrue(response.getBody().getDetail().contains("store"));
        assertEquals("store", response.getBody().getProperties()
                .get(ApiExceptionHandler.SERVICE_PROPERTY));
    }

    @Test
    @DisplayName("сервис ответил 5xx → 502 с его описанием")
    void failed() {
        ResponseEntity<ProblemDetail> response = handler.failed(
                new ServiceFailedException("analysis", SERVER_ERROR,
                        "Сервис store недоступен"));

        assertProblem(response, BAD_GATEWAY);
        assertTrue(response.getBody().getDetail()
                .contains("Сервис store недоступен"));
        assertEquals("analysis", response.getBody().getProperties()
                .get(ApiExceptionHandler.SERVICE_PROPERTY));
    }

    @Test
    @DisplayName("сервис отклонил запрос → тот же код и текст")
    void rejected() {
        ResponseEntity<ProblemDetail> response = handler.rejected(
                new DownstreamRejectedException("analysis", NOT_FOUND,
                        "Отчёт не найден"));

        assertProblem(response, NOT_FOUND);
        assertEquals("Отчёт не найден", response.getBody().getDetail());
    }

    @Test
    @DisplayName("слишком большой файл → 413")
    void tooLarge() {
        assertProblem(handler.tooLarge(new MaxUploadSizeExceededException(1)),
                TOO_LARGE);
    }

    @Test
    @DisplayName("встроенные ошибки Spring сохраняют свой код")
    void springErrorsKeepStatus() {
        ResponseEntity<ProblemDetail> response = handler.other(
                new ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));

        assertEquals(NOT_FOUND, response.getStatusCode().value());
    }

    @Test
    @DisplayName("неизвестная ошибка → 500 без подробностей наружу")
    void unexpected() {
        ResponseEntity<ProblemDetail> response = handler.other(
                new IllegalStateException("секрет внутренней реализации"));

        assertProblem(response, SERVER_ERROR);
        assertFalse(response.getBody().getDetail().contains("секрет"));
    }
}
