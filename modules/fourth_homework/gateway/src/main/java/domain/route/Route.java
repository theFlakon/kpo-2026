package domain.route;

import java.net.URI;
import lombok.NonNull;

/**
 * Маршрут: запросы с путём {@code prefix} и ниже уходят в сервис.
 *
 * @param prefix  префикс пути, например {@code /orders}
 * @param service название сервиса для сообщений об ошибках
 * @param baseUrl адрес сервиса без завершающего {@code /}
 */
public record Route(@NonNull String prefix, @NonNull String service,
                   @NonNull String baseUrl) {

    /**
     * Нормализует адрес.
     */
    public Route {
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
    }

    /**
     * Подходит ли путь под маршрут: сам префикс или путь под ним.
     *
     * @param path путь запроса
     * @return {@code true}, если запрос нужно отправить в этот сервис
     */
    public boolean matches(String path) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }

    /**
     * Адрес в сервисе для запроса.
     *
     * @param path  путь запроса (уже закодированный)
     * @param query строка запроса или {@code null}
     * @return полный адрес
     */
    public URI target(String path, String query) {
        return URI.create(baseUrl + path + (query == null ? "" : "?" + query));
    }
}
