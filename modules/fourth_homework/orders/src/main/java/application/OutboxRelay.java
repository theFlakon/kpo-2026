package application;

import java.time.Clock;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Transactional Outbox, часть 2: пересылает события из outbox в брокер.
 *
 * <p>Сообщение отмечается отправленным только после подтверждения брокера.
 * Если сервис упадёт между отправкой и отметкой, сообщение уйдёт ещё раз:
 * доставка «хотя бы один раз» (at-least-once), а повторы гасит
 * идемпотентный получатель.
 */
@Slf4j
@RequiredArgsConstructor
public final class OutboxRelay {

    /** Сколько сообщений отправлять за один проход. */
    static final int BATCH_SIZE = 50;

    /** Неотправленные события. */
    @NonNull
    private final Outbox outbox;

    /** Брокер. */
    @NonNull
    private final MessagePublisher publisher;

    /** Часы. */
    @NonNull
    private final Clock clock;

    /**
     * Отправляет накопленные события по порядку. На первой ошибке
     * останавливается: остальное уйдёт на следующем проходе.
     *
     * @return сколько сообщений отправлено
     */
    public int relayPending() {
        int sent = 0;
        for (OutboxMessage message : outbox.pending(BATCH_SIZE)) {
            try {
                publisher.publish(message);
            } catch (PublishFailedException e) {
                log.warn("Брокер не принял сообщение {}, повторим позже: {}",
                        message.id(), e.getMessage());
                break;
            }
            outbox.markSent(message.id(), clock.instant());
            sent++;
        }
        return sent;
    }
}
