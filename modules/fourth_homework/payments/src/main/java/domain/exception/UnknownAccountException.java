package domain.exception;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * У пользователя нет счёта.
 */
@StandardException
public final class UnknownAccountException extends PaymentsException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
