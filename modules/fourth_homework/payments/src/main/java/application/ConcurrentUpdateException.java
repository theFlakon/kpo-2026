package application;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Счёт слишком часто меняли параллельно: операция не применена,
 * её можно повторить.
 */
@StandardException
public final class ConcurrentUpdateException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
