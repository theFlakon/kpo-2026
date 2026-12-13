package domain.exception;

import java.io.Serial;
import lombok.AccessLevel;
import lombok.experimental.StandardException;

/**
 * Корень иерархии исключений Payments.
 *
 * <p>Исключение непроверяемое: вызывающий код нарушенное правило на месте
 * не исправит. Класс абстрактный: бросать нужно конкретного наследника,
 * чтобы по типу было видно, что случилось.
 */
@StandardException(access = AccessLevel.PROTECTED)
public abstract class PaymentsException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
