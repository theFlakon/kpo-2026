package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.InMemoryOutbox;
import support.RecordingPublisher;
import support.TestData;

@DisplayName("OutboxRelay — at-least-once отправка outbox")
class OutboxRelayTest {

    private final InMemoryOutbox outbox = new InMemoryOutbox();

    private final RecordingPublisher broker = new RecordingPublisher();

    private final OutboxRelay relay =
            new OutboxRelay(outbox, broker, TestData.CLOCK);

    private OutboxMessage message(String payload) {
        OutboxMessage message = new OutboxMessage(UUID.randomUUID(), payload);
        outbox.add(message);
        return message;
    }

    @Test
    @DisplayName("сообщения уходят по порядку и отмечаются отправленными")
    void sendsInOrder() {
        OutboxMessage first = message("1");
        OutboxMessage second = message("2");

        assertEquals(2, relay.relayPending());

        assertEquals(List.of(first, second), broker.published);
        assertTrue(outbox.pending(10).isEmpty());
    }

    @Test
    @DisplayName("брокер недоступен: сообщение остаётся и уходит позже")
    void keepsMessageWhenBrokerIsDown() {
        message("1");
        OutboxMessage second = message("2");
        broker.acceptBeforeFailure = 1;

        assertEquals(1, relay.relayPending());
        assertEquals(List.of(second), outbox.pending(10));

        broker.acceptBeforeFailure = -1;
        assertEquals(1, relay.relayPending());
        assertTrue(outbox.pending(10).isEmpty());
    }

    @Test
    @DisplayName("отправленное повторно не отправляется")
    void sentIsNotResent() {
        message("1");
        relay.relayPending();

        assertEquals(0, relay.relayPending());
        assertEquals(1, broker.published.size());
    }
}
