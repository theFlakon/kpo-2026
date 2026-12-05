package domain.exception;

import java.io.Serial;

/**
 * Обязательное значение не передано.
 */
public final class MissingValueException extends InvalidValueException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param field поле, которого не хватает
     */
    public MissingValueException(String field) {
        super(field + " обязателен");
    }
}
