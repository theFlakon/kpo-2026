package application;

import java.io.Serial;
import lombok.Getter;

/**
 * Сервис ответил ошибкой сервера (5xx) или непонятным ответом.
 *
 * <p>Веб-слой отвечает кодом 502 и пересказывает описание, которое прислал
 * сервис. Так сбой цепочки Gateway → Analysis → Store виден клиенту целиком.
 */
@Getter
public final class ServiceFailedException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /** Название сервиса. */
    private final String service;

    /** Код, который вернул сервис. */
    private final int status;

    /**
     * Создаёт исключение.
     *
     * @param service название сервиса
     * @param status  код ответа сервиса
     * @param detail  описание ошибки от сервиса
     */
    public ServiceFailedException(String service, int status, String detail) {
        super("Сервис " + service + " вернул ошибку " + status + ": "
                + detail);
        this.service = service;
        this.status = status;
    }
}
