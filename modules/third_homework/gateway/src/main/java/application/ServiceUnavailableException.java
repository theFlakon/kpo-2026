package application;

import java.io.Serial;
import lombok.Getter;

/**
 * Сервис недоступен: отказ в соединении, неизвестный хост или таймаут.
 *
 * <p>Веб-слой отвечает кодом 503 и называет сервис, чтобы клиент понимал,
 * что именно не работает.
 */
@Getter
public final class ServiceUnavailableException extends GatewayException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /** Название сервиса: {@code store} или {@code analysis}. */
    private final String service;

    /**
     * Создаёт исключение.
     *
     * @param service название сервиса
     * @param cause   исходная техническая ошибка
     */
    public ServiceUnavailableException(String service, Throwable cause) {
        super("Сервис " + service + " недоступен: " + cause.getMessage(),
                cause);
        this.service = service;
    }
}
