package adapter.in.scheduling;

import application.OutboxRelay;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Периодическая задача: отправка outbox в брокер.
 *
 * <p>Исключение в задаче журналируется, а задача повторяется через
 * {@code jobs.delay-ms}.
 */
@RequiredArgsConstructor
public final class BackgroundJobs {

    /** Отправка запросов на оплату. */
    @NonNull
    private final OutboxRelay relay;

    /**
     * Transactional Outbox, часть 2.
     */
    @Scheduled(fixedDelayString = "${jobs.delay-ms}")
    public void relayOutbox() {
        relay.relayPending();
    }
}
