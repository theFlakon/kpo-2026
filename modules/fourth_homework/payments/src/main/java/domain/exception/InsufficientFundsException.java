package domain.exception;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * На счёте не хватает денег для списания.
 */
@StandardException
public final class InsufficientFundsException extends PaymentsException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
