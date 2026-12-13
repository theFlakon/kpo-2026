package adapter.in.web;

import domain.order.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Заказ в ответе API.
 *
 * @param id          идентификатор
 * @param userId      покупатель
 * @param amount      сумма
 * @param description описание
 * @param status      NEW, FINISHED или CANCELLED
 * @param reason      причина неуспешной оплаты
 * @param createdAt   когда создан
 * @param updatedAt   когда менялся статус
 */
public record OrderResponse(UUID id, String userId, BigDecimal amount,
                            String description, String status, String reason,
                            Instant createdAt, Instant updatedAt) {

    /**
     * Переводит заказ в ответ.
     *
     * @param order заказ
     * @return ответ
     */
    public static OrderResponse of(Order order) {
        return new OrderResponse(order.id().value(), order.userId().value(),
                order.amount().amount(), order.description(),
                order.status().name(), order.reason(), order.createdAt(),
                order.updatedAt());
    }
}
