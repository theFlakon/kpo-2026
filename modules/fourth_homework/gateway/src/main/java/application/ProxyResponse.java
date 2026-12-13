package application;

import java.util.Map;

/**
 * Ответ сервиса, который нужно вернуть клиенту как есть.
 *
 * @param status  код ответа
 * @param headers возвращаемые заголовки
 * @param body    тело
 */
public record ProxyResponse(int status, Map<String, String> headers,
                            byte[] body) {
}
