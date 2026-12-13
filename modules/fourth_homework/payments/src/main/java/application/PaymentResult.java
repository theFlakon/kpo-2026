package application;

import java.util.UUID;

/**
 * Исходящее событие для Orders: итог оплаты заказа.
 *
 * <p>Контракт между сервисами (JSON в очереди {@code payment.results}).
 *
 * @param messageId уникальный идентификатор сообщения
 * @param orderId   заказ
 * @param success   списаны ли деньги
 * @param reason    причина неуспеха; {@code null} при успехе
 */
public record PaymentResult(UUID messageId, UUID orderId, boolean success,
                            String reason) {
}
