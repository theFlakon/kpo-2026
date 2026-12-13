package adapter.out.jdbc;

import domain.payment.Payment;
import domain.payment.PaymentRepository;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Оплаты в таблице {@code payments}: первичный ключ — заказ.
 */
@RequiredArgsConstructor
public final class JdbcPayments implements PaymentRepository {

    /** Доступ к базе. */
    @NonNull
    private final JdbcClient jdbc;

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean exists(UUID orderId) {
        return jdbc.sql("SELECT count(*) FROM payments WHERE order_id = :order")
                .param("order", orderId)
                .query(Long.class)
                .single() > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Payment payment) {
        jdbc.sql("""
                INSERT INTO payments
                    (order_id, user_id, amount, success, reason, processed_at)
                VALUES (:order, :user, :amount, :success, :reason, :at)""")
                .param("order", payment.orderId())
                .param("user", payment.userId().value())
                .param("amount", payment.amount().amount())
                .param("success", payment.success())
                .param("reason", payment.reason())
                .param("at", Times.of(payment.processedAt()))
                .update();
    }
}
