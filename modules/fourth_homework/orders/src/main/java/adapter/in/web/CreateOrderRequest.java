package adapter.in.web;

import java.math.BigDecimal;

/**
 * Тело запроса на создание заказа.
 *
 * @param amount      сумма, больше нуля
 * @param description что покупается
 */
public record CreateOrderRequest(BigDecimal amount, String description) {
}
