package application;

import java.io.Serial;
import lombok.AccessLevel;
import lombok.experimental.StandardException;

/**
 * Корень иерархии исключений Gateway.
 */
@StandardException(access = AccessLevel.PROTECTED)
public abstract class GatewayException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
