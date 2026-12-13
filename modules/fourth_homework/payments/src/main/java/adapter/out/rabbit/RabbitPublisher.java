package adapter.out.rabbit;

import application.MessagePublisher;
import application.OutboxMessage;
import application.PublishFailedException;
import java.nio.charset.StandardCharsets;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * Отправка сообщения в очередь с подтверждением брокера.
 *
 * <p>Метод возвращается только когда брокер подтвердил приём (publisher
 * confirms), а сообщение помечено как постоянное. Только после этого
 * outbox отмечает его отправленным.
 */
@RequiredArgsConstructor
public final class RabbitPublisher implements MessagePublisher {

    /** Сколько ждать подтверждения брокера, мс. */
    private static final long CONFIRM_TIMEOUT_MS = 5_000;

    /** Клиент RabbitMQ. */
    @NonNull
    private final RabbitTemplate rabbit;

    /** Очередь назначения. */
    @NonNull
    private final String queue;

    /**
     * {@inheritDoc}
     */
    @Override
    public void publish(OutboxMessage outgoing) {
        Message message = MessageBuilder
                .withBody(outgoing.payload().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setMessageId(outgoing.id().toString())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();
        try {
            rabbit.invoke(operations -> {
                // Обменник по умолчанию доставляет в очередь с именем ключа.
                operations.send("", queue, message);
                operations.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
                return null;
            });
        } catch (AmqpException e) {
            throw new PublishFailedException(e.getMessage(), e);
        }
    }
}
