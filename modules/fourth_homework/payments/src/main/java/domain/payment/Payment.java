package domain.payment;

import domain.shared.Money;
import domain.shared.UserId;
import java.time.Instant;
import java.util.UUID;
import lombok.NonNull;

/**
 * Итог оплаты заказа — успешной или нет.
 *
 * <p>Для каждого заказа запись одна: это и гарантирует, что деньги
 * за заказ списываются не больше одного раза, сколько бы раз ни пришёл
 * запрос на оплату.
 *
 * @param orderId     заказ
 * @param userId      пользователь
 * @param amount      сумма заказа
 * @param success     списаны ли деньги
 * @param reason      причина неуспеха; {@code null} при успехе
 * @param processedAt когда обработана
 */
public record Payment(@NonNull UUID orderId, @NonNull UserId userId,
                      @NonNull Money amount, boolean success, String reason,
                      @NonNull Instant processedAt) {

    /**
     * Успешная оплата.
     *
     * @param orderId заказ
     * @param userId  пользователь
     * @param amount  списанная сумма
     * @param at      момент оплаты
     * @return запись об оплате
     */
    public static Payment succeeded(UUID orderId, UserId userId, Money amount,
                                    Instant at) {
        return new Payment(orderId, userId, amount, true, null, at);
    }

    /**
     * Неуспешная оплата: деньги не списаны.
     *
     * @param orderId заказ
     * @param userId  пользователь
     * @param amount  сумма заказа
     * @param reason  причина
     * @param at      момент обработки
     * @return запись об оплате
     */
    public static Payment failed(UUID orderId, UserId userId, Money amount,
                                 String reason, Instant at) {
        return new Payment(orderId, userId, amount, false, reason, at);
    }
}
