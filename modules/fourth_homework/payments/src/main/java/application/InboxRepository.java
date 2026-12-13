package application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Transactional Inbox: принятые, но ещё не обработанные запросы на оплату.
 */
public interface InboxRepository {

    /**
     * Сохраняет запрос, если сообщения с таким идентификатором ещё не было.
     *
     * @param request    запрос
     * @param receivedAt момент получения
     * @return {@code false}, если это повтор уже принятого сообщения
     */
    boolean add(PaymentRequested request, Instant receivedAt);

    /**
     * Необработанные запросы в порядке получения.
     *
     * @param limit сколько взять за раз
     * @return запросы
     */
    List<PaymentRequested> pending(int limit);

    /**
     * Отмечает запрос обработанным.
     *
     * @param messageId   идентификатор сообщения
     * @param processedAt момент обработки
     */
    void markProcessed(UUID messageId, Instant processedAt);
}
