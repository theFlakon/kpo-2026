package application;

/**
 * Отправка сообщения в брокер.
 */
public interface MessagePublisher {

    /**
     * Отправляет сообщение и дожидается подтверждения брокера.
     *
     * @param message сообщение
     * @throws PublishFailedException если брокер недоступен или не
     *                                подтвердил приём
     */
    void publish(OutboxMessage message);
}
