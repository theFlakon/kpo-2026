package support;

import domain.payment.Payment;
import domain.payment.PaymentRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Оплаты в памяти; повторная запись для заказа — ошибка, как в базе.
 */
public final class InMemoryPayments implements PaymentRepository {

    /** Оплаты по заказу. */
    public final Map<UUID, Payment> payments = new LinkedHashMap<>();

    @Override
    public boolean exists(UUID orderId) {
        return payments.containsKey(orderId);
    }

    @Override
    public void save(Payment payment) {
        if (payments.putIfAbsent(payment.orderId(), payment) != null) {
            throw new IllegalStateException("Повтор ключа " + payment.orderId());
        }
    }
}
