package domain.exception;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Счёт у пользователя уже есть: у одного пользователя не больше одного счёта.
 */
@StandardException
public final class AccountAlreadyExistsException extends PaymentsException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
