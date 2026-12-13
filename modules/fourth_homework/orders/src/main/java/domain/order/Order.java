package domain.order;

import domain.exception.InvalidValueException;
import domain.shared.Money;
import domain.shared.UserId;
import java.time.Instant;
import lombok.NonNull;

/**
 * Заказ: кто, на какую сумму, что купил и чем закончилась оплата.
 *
 * <p>Неизменяемый снимок; смена статуса возвращает новый снимок и
 * возможна только из {@link OrderStatus#NEW}.
 *
 * @param id          идентификатор
 * @param userId      покупатель
 * @param amount      сумма к оплате
 * @param description описание
 * @param status      статус
 * @param reason      почему не удалась оплата; {@code null} в остальных
 *                    случаях
 * @param createdAt   когда создан
 * @param updatedAt   когда менялся статус
 */
public record Order(@NonNull OrderId id, @NonNull UserId userId,
                    @NonNull Money amount, String description,
                    @NonNull OrderStatus status, String reason,
                    @NonNull Instant createdAt, @NonNull Instant updatedAt) {

    /** Наибольшая длина описания. */
    public static final int MAX_DESCRIPTION = 500;

    /**
     * Проверяет описание.
     */
    public Order {
        if (description == null || description.isBlank()) {
            throw new InvalidValueException("Описание заказа обязательно");
        }
        description = description.strip();
        if (description.length() > MAX_DESCRIPTION) {
            throw new InvalidValueException("Описание заказа длиннее "
                    + MAX_DESCRIPTION + " символов");
        }
    }

    /**
     * Новый заказ, ожидающий оплаты.
     *
     * @param userId      покупатель
     * @param amount      сумма, больше нуля
     * @param description описание
     * @param now         момент создания
     * @return заказ в статусе NEW
     */
    public static Order create(UserId userId, Money amount, String description,
                               Instant now) {
        if (amount.compareTo(Money.ZERO) == 0) {
            throw new InvalidValueException("Сумма заказа должна быть больше нуля");
        }
        return new Order(OrderId.random(), userId, amount, description,
                OrderStatus.NEW, null, now, now);
    }

    /**
     * Ждёт ли заказ оплаты.
     *
     * @return {@code true} для статуса NEW
     */
    public boolean isNew() {
        return status == OrderStatus.NEW;
    }

    /**
     * Оплата прошла.
     *
     * @param now момент
     * @return заказ в статусе FINISHED
     */
    public Order finish(Instant now) {
        return withStatus(OrderStatus.FINISHED, null, now);
    }

    /**
     * Оплата не удалась.
     *
     * @param reason причина
     * @param now    момент
     * @return заказ в статусе CANCELLED
     */
    public Order cancel(String reason, Instant now) {
        return withStatus(OrderStatus.CANCELLED, reason, now);
    }

    /**
     * Смена статуса из NEW.
     *
     * @param next   новый статус
     * @param why    причина
     * @param now    момент
     * @return новый снимок
     */
    private Order withStatus(OrderStatus next, String why, Instant now) {
        if (!isNew()) {
            throw new IllegalStateException("Заказ " + id + " уже в статусе "
                    + status);
        }
        return new Order(id, userId, amount, description, next, why,
                createdAt, now);
    }
}
