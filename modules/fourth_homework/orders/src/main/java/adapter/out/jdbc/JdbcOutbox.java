package adapter.out.jdbc;

import application.Outbox;
import application.OutboxMessage;
import application.PaymentRequested;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.json.JsonMapper;

/**
 * Transactional Outbox в таблице {@code outbox}.
 *
 * <p>Событие хранится уже в виде JSON — ровно то, что уйдёт в брокер.
 */
@RequiredArgsConstructor
public final class JdbcOutbox implements Outbox {

    /** Доступ к базе. */
    @NonNull
    private final JdbcClient jdbc;

    /** Запись JSON. */
    @NonNull
    private final JsonMapper json;

    /** Часы. */
    @NonNull
    private final Clock clock;

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(PaymentRequested event) {
        jdbc.sql("""
                INSERT INTO outbox (id, payload, created_at)
                VALUES (:id, :payload, :at)""")
                .param("id", event.messageId())
                .param("payload", json.writeValueAsString(event))
                .param("at", Times.of(clock.instant()))
                .update();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OutboxMessage> pending(int limit) {
        return jdbc.sql("""
                SELECT id, payload FROM outbox
                WHERE sent_at IS NULL
                ORDER BY created_at
                LIMIT :limit""")
                .param("limit", limit)
                .query((rs, row) -> new OutboxMessage(
                        rs.getObject("id", UUID.class),
                        rs.getString("payload")))
                .list();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void markSent(UUID id, Instant sentAt) {
        jdbc.sql("UPDATE outbox SET sent_at = :at WHERE id = :id")
                .param("at", Times.of(sentAt))
                .param("id", id)
                .update();
    }
}
