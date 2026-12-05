package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.exception.InvalidFileNameException;
import domain.exception.StorageFailedException;
import domain.exception.UnknownArtifactException;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@DisplayName("ApiExceptionHandler — ошибки как понятные ответы")
class ApiExceptionHandlerTest {

    private static final int BAD_REQUEST = 400;

    private static final int NOT_FOUND = 404;

    private static final int METHOD_NOT_ALLOWED = 405;

    private static final int PAYLOAD_TOO_LARGE = 413;

    private static final int INTERNAL_SERVER_ERROR = 500;

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private static void assertProblem(ResponseEntity<ProblemDetail> response,
                                      int status) {
        assertEquals(status, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON,
                response.getHeaders().getContentType());
        assertEquals(status, response.getBody().getStatus());
    }

    @Test
    @DisplayName("нет файла → 404 с идентификатором в описании")
    void unknownArtifact() {
        UUID id = UUID.randomUUID();

        ResponseEntity<ProblemDetail> response =
                handler.notFound(new UnknownArtifactException(id));

        assertProblem(response, NOT_FOUND);
        assertTrue(response.getBody().getDetail().contains(id.toString()));
    }

    @Test
    @DisplayName("плохое имя → 400, слишком большой файл → 413")
    void clientErrors() {
        assertProblem(handler.badName(InvalidFileNameException.blank()),
                BAD_REQUEST);
        assertProblem(handler.tooLarge(new MaxUploadSizeExceededException(1)),
                PAYLOAD_TOO_LARGE);
    }

    @Test
    @DisplayName("сбой хранилища → 500 без технических подробностей")
    void storageFailureHidesDetails() {
        ResponseEntity<ProblemDetail> response = handler.storageFailed(
                new StorageFailedException("сохранить файл",
                        new IOException("/secret/path: disk full")));

        assertProblem(response, INTERNAL_SERVER_ERROR);
        assertFalse(response.getBody().getDetail().contains("/secret"));
    }

    @Test
    @DisplayName("ошибка Spring MVC сохраняет свой код, чужая — 500")
    void otherExceptions() {
        assertProblem(handler.other(
                new HttpRequestMethodNotSupportedException("PUT")),
                METHOD_NOT_ALLOWED);
        assertProblem(handler.other(new IllegalStateException("boom")),
                INTERNAL_SERVER_ERROR);
    }

}
