package application;

import java.io.Serial;

/**
 * Запрос на сдачу неполный: нет студента, задания или файла.
 *
 * <p>Проверяется до обращения к Store: пустой запрос не должен оставлять
 * в хранилище файл.
 */
public final class InvalidSubmissionException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param message что не так с запросом
     */
    public InvalidSubmissionException(String message) {
        super(message);
    }
}
