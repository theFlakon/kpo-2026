package application;

import java.util.UUID;

/**
 * Сообщение, ожидающее отправки в брокер.
 *
 * @param id      идентификатор сообщения (он же {@code messageId} события)
 * @param payload готовое тело сообщения (JSON)
 */
public record OutboxMessage(UUID id, String payload) {
}
