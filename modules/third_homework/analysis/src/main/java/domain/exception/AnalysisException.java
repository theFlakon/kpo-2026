package domain.exception;

import java.io.Serial;
import lombok.AccessLevel;
import lombok.experimental.StandardException;

/**
 * Корень иерархии исключений Analysis.
 *
 * <p>Исключение непроверяемое: вызывающий код нарушенное правило на месте
 * не исправит, а проверяемые исключения засорили бы сигнатуры всех слоёв.
 * Класс абстрактный: бросать нужно конкретного наследника, чтобы по типу
 * было видно, что случилось, и веб-слой мог выбрать код ответа.
 */
@StandardException(access = AccessLevel.PROTECTED)
public abstract class AnalysisException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
