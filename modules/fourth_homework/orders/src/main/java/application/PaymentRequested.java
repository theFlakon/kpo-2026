package application;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Исходящее событие для Payments: «оплатите заказ».
 *
 * <p>Это контракт между сервисами (JSON в очереди
 * {@code payment.requests}), поэтому поля простых типов.
 *
 * @param messageId уникальный идентификатор сообщения: ключ inbox
 * @param orderId   заказ: ключ идемпотентности оплаты
 * @param userId    пользователь
 * @param amount    сумма заказа
 */
public record PaymentRequested(UUID messageId, UUID orderId, String userId,
                               BigDecimal amount) {
}
