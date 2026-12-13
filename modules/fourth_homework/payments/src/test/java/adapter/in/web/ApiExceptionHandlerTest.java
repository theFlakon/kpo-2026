package adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import application.ConcurrentUpdateException;
import domain.exception.AccountAlreadyExistsException;
import domain.exception.InvalidValueException;
import domain.exception.UnknownAccountException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

@DisplayName("ApiExceptionHandler — коды и описания ошибок")
class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    private static void assertProblem(ResponseEntity<ProblemDetail> response,
                                      int status, String detail) {
        assertEquals(status, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PROBLEM_JSON,
                response.getHeaders().getContentType());
        assertEquals(detail, response.getBody().getDetail());
    }

    @Test
    @DisplayName("400, 404 и 409 с текстом исключения")
    void domainErrors() {
        assertProblem(handler.invalid(new InvalidValueException("плохо")),
                400, "плохо");
        assertProblem(handler.notFound(new UnknownAccountException("нет")),
                404, "нет");
        assertProblem(handler.conflict(
                new AccountAlreadyExistsException("есть")), 409, "есть");
        assertProblem(handler.conflict(
                new ConcurrentUpdateException("гонка")), 409, "гонка");
    }

    @Test
    @DisplayName("ошибки Spring сохраняют свой код, неизвестные — 500")
    void otherErrors() {
        assertEquals(404, handler.other(new ResponseStatusException(
                HttpStatus.NOT_FOUND)).getStatusCode().value());

        ResponseEntity<ProblemDetail> response =
                handler.other(new IllegalStateException("секрет"));
        assertEquals(500, response.getStatusCode().value());
        assertFalse(response.getBody().getDetail().contains("секрет"));
    }
}
