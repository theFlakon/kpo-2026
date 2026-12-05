package application;

import domain.exception.AnalysisException;
import java.io.Serial;

/**
 * Store недоступен или ответил ошибкой: файл получить не удалось.
 *
 * <p>Веб-слой отвечает на это кодом 502: сам Analysis работает, но
 * сервис, от которого он зависит, — нет.
 */
public final class StoreUnavailableException extends AnalysisException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение без исходной ошибки.
     *
     * @param reason причина, например «ответил кодом 500»
     */
    public StoreUnavailableException(String reason) {
        super("Сервис store недоступен: " + reason);
    }

    /**
     * Создаёт исключение с исходной ошибкой.
     *
     * @param reason причина
     * @param cause  исходная техническая ошибка
     */
    public StoreUnavailableException(String reason, Throwable cause) {
        super("Сервис store недоступен: " + reason, cause);
    }
}
