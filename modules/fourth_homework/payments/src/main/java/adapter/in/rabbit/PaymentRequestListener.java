package adapter.in.rabbit;

import adapter.out.rabbit.Queues;
import application.PaymentRequested;
import application.PaymentService;
import domain.exception.InvalidValueException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Получает запросы на оплату и кладёт их в inbox.
 *
 * <p>Подтверждение (ack) брокер получает только после того, как метод
 * завершился, то есть после фиксации транзакции inbox. Если сервис упадёт
 * раньше, брокер доставит сообщение повторно, и inbox отбросит дубль.
 * Сбой базы — исключение, сообщение вернётся в очередь. Некорректное
 * сообщение повторять бессмысленно: оно отклоняется без возврата
 * и попадает в очередь «мёртвых писем» {@code payment.requests.dlq}.
 */
@Slf4j
@RequiredArgsConstructor
public final class PaymentRequestListener {

    /** Сценарии оплаты. */
    @NonNull
    private final PaymentService payments;

    /** Разбор JSON. */
    @NonNull
    private final JsonMapper json;

    /**
     * Обрабатывает сообщение из очереди.
     *
     * @param message сообщение
     */
    @RabbitListener(queues = Queues.PAYMENT_REQUESTS)
    public void onMessage(Message message) {
        try {
            PaymentRequested request = json.readValue(message.getBody(),
                    PaymentRequested.class);
            payments.receive(request);
        } catch (JacksonException | InvalidValueException e) {
            log.warn("Некорректное сообщение отправлено в DLQ: {}",
                    e.getMessage());
            throw new AmqpRejectAndDontRequeueException(
                    "Некорректное сообщение", e);
        }
    }
}
