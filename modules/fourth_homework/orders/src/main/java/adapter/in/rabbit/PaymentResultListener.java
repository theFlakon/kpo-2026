package adapter.in.rabbit;

import adapter.out.rabbit.Queues;
import application.OrderService;
import application.PaymentResult;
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
 * Получает итоги оплаты и обновляет статус заказа.
 *
 * <p>Подтверждение (ack) брокер получает после записи статуса. Если
 * сервис упадёт раньше, событие придёт повторно — и ничего не изменит:
 * статус меняется только из NEW. Сбой базы — исключение, событие
 * вернётся в очередь. Некорректное событие уходит в
 * {@code payment.results.dlq}.
 */
@Slf4j
@RequiredArgsConstructor
public final class PaymentResultListener {

    /** Сценарии заказов. */
    @NonNull
    private final OrderService orders;

    /** Разбор JSON. */
    @NonNull
    private final JsonMapper json;

    /**
     * Обрабатывает сообщение из очереди.
     *
     * @param message сообщение
     */
    @RabbitListener(queues = Queues.PAYMENT_RESULTS)
    public void onMessage(Message message) {
        try {
            orders.applyPaymentResult(json.readValue(message.getBody(),
                    PaymentResult.class));
        } catch (JacksonException | InvalidValueException e) {
            log.warn("Некорректное сообщение отправлено в DLQ: {}",
                    e.getMessage());
            throw new AmqpRejectAndDontRequeueException(
                    "Некорректное сообщение", e);
        }
    }
}
