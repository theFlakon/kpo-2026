package support;

import application.InboxRepository;
import application.PaymentRequested;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Inbox в памяти.
 */
public final class InMemoryInbox implements InboxRepository {

    /** Принятые запросы по идентификатору сообщения. */
    private final Map<UUID, PaymentRequested> received = new LinkedHashMap<>();

    /** Момент обработки по идентификатору сообщения. */
    private final Map<UUID, Instant> processed = new LinkedHashMap<>();

    @Override
    public boolean add(PaymentRequested request, Instant receivedAt) {
        return received.putIfAbsent(request.messageId(), request) == null;
    }

    @Override
    public List<PaymentRequested> pending(int limit) {
        return received.values().stream()
                .filter(request -> !processed.containsKey(request.messageId()))
                .limit(limit).toList();
    }

    @Override
    public void markProcessed(UUID messageId, Instant processedAt) {
        processed.put(messageId, processedAt);
    }

    /**
     * Сколько сообщений принято всего.
     *
     * @return число записей
     */
    public int size() {
        return received.size();
    }
}
