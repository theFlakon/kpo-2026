package application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Transactional Outbox: события, записанные вместе с изменением данных
 * и ещё не отправленные в брокер.
 */
public interface Outbox {

    /**
     * Добавляет событие. Вызывается внутри бизнес-транзакции.
     *
     * @param event запрос на оплату
     */
    void add(PaymentRequested event);

    /**
     * Неотправленные сообщения в порядке добавления.
     *
     * @param limit сколько взять за раз
     * @return сообщения
     */
    List<OutboxMessage> pending(int limit);

    /**
     * Отмечает сообщение отправленным.
     *
     * @param id     идентификатор сообщения
     * @param sentAt момент отправки
     */
    void markSent(UUID id, Instant sentAt);
}
