package adapter.out.jdbc;

import application.InboxRepository;
import application.PaymentRequested;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Transactional Inbox в таблице {@code inbox}: первичный ключ —
 * идентификатор сообщения.
 */
@RequiredArgsConstructor
public final class JdbcInbox implements InboxRepository {

    /** Доступ к базе. */
    @NonNull
    private final JdbcClient jdbc;

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean add(PaymentRequested request, Instant receivedAt) {
        return jdbc.sql("""
                INSERT INTO inbox
                    (message_id, order_id, user_id, amount, received_at)
                VALUES (:id, :order, :user, :amount, :at)
                ON CONFLICT (message_id) DO NOTHING""")
                .param("id", request.messageId())
                .param("order", request.orderId())
                .param("user", request.userId())
                .param("amount", request.amount())
                .param("at", Times.of(receivedAt))
                .update() == 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PaymentRequested> pending(int limit) {
        return jdbc.sql("""
                SELECT message_id, order_id, user_id, amount FROM inbox
                WHERE processed_at IS NULL
                ORDER BY received_at
                LIMIT :limit""")
                .param("limit", limit)
                .query((rs, row) -> new PaymentRequested(
                        rs.getObject("message_id", UUID.class),
                        rs.getObject("order_id", UUID.class),
                        rs.getString("user_id"),
                        rs.getBigDecimal("amount")))
                .list();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markProcessed(UUID messageId, Instant processedAt) {
        jdbc.sql("UPDATE inbox SET processed_at = :at WHERE message_id = :id")
                .param("at", Times.of(processedAt))
                .param("id", messageId)
                .update();
    }
}
