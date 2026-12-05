package adapter.in.web;

import domain.exception.InvalidFileNameException;
import domain.exception.StorageFailedException;
import domain.exception.UnknownArtifactException;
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
 * <p>Любая ошибка — это JSON {@code application/problem+json} с кодом
 * и текстом, а не пустой ответ. Ошибки самого Spring MVC (нет поля формы,
 * неверный путь, неверный метод) уже знают свой код и описание —
 * {@link ErrorResponse}; их общий обработчик отдаёт тот же формат.
 * Неожиданная ошибка в коде — 500 с общим текстом: подробности только
 * в журнале, чтобы не раскрывать устройство сервера.
 */
@Slf4j
@RestControllerAdvice
public final class ApiExceptionHandler {

    /** Код 413: у {@code HttpStatus} его имя менялось между версиями. */
    private static final int PAYLOAD_TOO_LARGE = 413;

    /**
     * Файла нет.
     *
     * @param e исключение
     * @return 404
     */
    @ExceptionHandler(UnknownArtifactException.class)
    public ResponseEntity<ProblemDetail> notFound(UnknownArtifactException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Имя файла некорректно.
     *
     * @param e исключение
     * @return 400
     */
    @ExceptionHandler(InvalidFileNameException.class)
    public ResponseEntity<ProblemDetail> badName(InvalidFileNameException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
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
     * Сбой хранилища.
     *
     * @param e исключение
     * @return 500 без технических подробностей
     */
    @ExceptionHandler(StorageFailedException.class)
    public ResponseEntity<ProblemDetail> storageFailed(
            StorageFailedException e) {
        log.error("Сбой хранилища", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR,
                "Хранилище не смогло выполнить операцию");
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
                "Внутренняя ошибка сервиса Store");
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
