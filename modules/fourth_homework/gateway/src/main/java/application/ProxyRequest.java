package application;

import java.util.Map;

/**
 * Запрос клиента, который нужно переслать.
 *
 * @param method  HTTP-метод
 * @param path    путь (закодированный, как пришёл)
 * @param query   строка запроса или {@code null}
 * @param headers пересылаемые заголовки
 * @param body    тело, возможно пустое
 */
public record ProxyRequest(String method, String path, String query,
                           Map<String, String> headers, byte[] body) {
}
