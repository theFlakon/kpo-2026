package adapter.in.web;

import java.math.BigDecimal;

/**
 * Тело запроса на пополнение.
 *
 * @param amount сумма, больше нуля, до двух знаков после запятой
 */
public record TopUpRequest(BigDecimal amount) {
}
