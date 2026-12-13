package domain.payment;

import java.util.UUID;

/**
 * Хранилище оплат: не больше одной записи на заказ.
 */
public interface PaymentRepository {

    /**
     * Есть ли уже итог оплаты заказа.
     *
     * @param orderId заказ
     * @return {@code true}, если заказ уже обрабатывался
     */
    boolean exists(UUID orderId);

    /**
     * Сохраняет итог оплаты. Вторая запись для того же заказа невозможна
     * (уникальный ключ), такая попытка откатывает всю транзакцию.
     *
     * @param payment итог оплаты
     */
    void save(Payment payment);
}
