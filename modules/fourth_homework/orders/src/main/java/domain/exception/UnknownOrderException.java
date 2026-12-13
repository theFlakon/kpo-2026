package domain.exception;

import java.io.Serial;
import lombok.experimental.StandardException;

/**
 * Заказа нет или он принадлежит другому пользователю.
 */
@StandardException
public final class UnknownOrderException extends OrdersException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
