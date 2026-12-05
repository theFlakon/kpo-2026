package application;

import java.io.Serial;
import lombok.AccessLevel;
import lombok.experimental.StandardException;

/**
 * Корень иерархии исключений Gateway.
 *
 * <p>Исключение непроверяемое. Класс абстрактный: бросать нужно конкретного
 * наследника, по типу которого веб-слой выбирает код ответа: «неверный
 * запрос», «сервис недоступен», «сервис ответил ошибкой», «сервис отклонил
 * запрос».
 */
@StandardException(access = AccessLevel.PROTECTED)
public abstract class GatewayException extends RuntimeException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;
}
