package support;

import application.Outbox;
import application.OutboxMessage;
import application.PaymentRequested;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Outbox в памяти.
 */
public final class InMemoryOutbox implements Outbox {

    /** Добавленные события по порядку. */
    public final List<PaymentRequested> events = new ArrayList<>();

    /** Сообщения по порядку. */
    private final List<OutboxMessage> messages = new ArrayList<>();

    /** Отправленные сообщения. */
    public final Set<UUID> sent = new HashSet<>();

    @Override
    public void add(PaymentRequested event) {
        events.add(event);
        messages.add(new OutboxMessage(event.messageId(), event.toString()));
    }

    /**
     * Добавляет готовое сообщение.
     *
     * @param message сообщение
     */
    public void add(OutboxMessage message) {
        messages.add(message);
    }

    @Override
    public List<OutboxMessage> pending(int limit) {
        return messages.stream().filter(m -> !sent.contains(m.id()))
                .limit(limit).toList();
    }

    @Override
    public void markSent(UUID id, Instant sentAt) {
        sent.add(id);
    }
}
