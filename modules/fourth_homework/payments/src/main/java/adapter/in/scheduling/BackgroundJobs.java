package adapter.in.scheduling;

import application.OutboxRelay;
import application.PaymentService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Периодические задачи: обработка inbox и отправка outbox.
 *
 * <p>Задачи выполняются по очереди в одном потоке планировщика, поэтому
 * один экземпляр сервиса не обрабатывает одно сообщение дважды
 * одновременно. Исключение в задаче журналируется, а задача повторяется
 * через {@code jobs.delay-ms}.
 */
@RequiredArgsConstructor
public final class BackgroundJobs {

    /** Обработка запросов на оплату. */
    @NonNull
    private final PaymentService payments;

    /** Отправка событий. */
    @NonNull
    private final OutboxRelay relay;

    /**
     * Transactional Inbox, часть 2.
     */
    @Scheduled(fixedDelayString = "${jobs.delay-ms}")
    public void processInbox() {
        payments.processPending();
    }

    /**
     * Transactional Outbox, часть 2.
     */
    @Scheduled(fixedDelayString = "${jobs.delay-ms}")
    public void relayOutbox() {
        relay.relayPending();
    }
}
