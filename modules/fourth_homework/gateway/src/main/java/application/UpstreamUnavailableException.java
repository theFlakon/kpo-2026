package application;

import java.io.Serial;
import lombok.Getter;

/**
 * Сервис не отвечает: отказ в соединении или таймаут.
 */
@Getter
public final class UpstreamUnavailableException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /** Название сервиса. */
    private final String service;

    /**
     * Создаёт исключение.
     *
     * @param service название сервиса
     * @param cause   техническая причина
     */
    public UpstreamUnavailableException(String service, Throwable cause) {
        super("Сервис " + service + " недоступен. Повторите попытку позже.",
                cause);
        this.service = service;
    }
}
