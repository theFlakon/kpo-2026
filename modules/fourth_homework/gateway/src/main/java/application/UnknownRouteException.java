package application;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Путь не принадлежит ни одному сервису.
 */
@StandardException
public final class UnknownRouteException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
