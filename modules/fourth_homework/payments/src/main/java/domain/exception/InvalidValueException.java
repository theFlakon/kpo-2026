package domain.exception;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Значение нарушает инвариант объекта-значения: некорректный объект не может существовать.
 */
@StandardException
public final class InvalidValueException extends PaymentsException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
