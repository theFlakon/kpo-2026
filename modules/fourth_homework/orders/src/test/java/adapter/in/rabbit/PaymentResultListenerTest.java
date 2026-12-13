package adapter.in.rabbit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static support.TestData.rub;

import application.OrderService;
import domain.order.Order;
import domain.order.OrderStatus;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import support.DirectTransactions;
import support.InMemoryOrders;
import support.InMemoryOutbox;
import support.TestData;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("PaymentResultListener — разбор события без брокера")
class PaymentResultListenerTest {

    private final OrderService orders = new OrderService(new InMemoryOrders(),
            new InMemoryOutbox(), new DirectTransactions(), TestData.CLOCK);

    private final PaymentResultListener listener =
            new PaymentResultListener(orders, JsonMapper.builder().build());

    private static Message json(String body) {
        return new Message(body.getBytes(StandardCharsets.UTF_8),
                new MessageProperties());
    }

    @Test
    @DisplayName("событие CANCELLED с причиной применяется к заказу")
    void appliesResult() {
        Order order = orders.create("anna", rub("10"), "Чай");

        listener.onMessage(json("{\"messageId\":\"11111111-1111-1111-1111-"
                + "111111111111\",\"orderId\":\"" + order.id()
                + "\",\"success\":false,\"reason\":\"Недостаточно средств\"}"));

        Order updated = orders.order("anna", order.id().value());
        assertEquals(OrderStatus.CANCELLED, updated.status());
        assertEquals("Недостаточно средств", updated.reason());
    }

    @Test
    @DisplayName("не JSON или без orderId — отказ без возврата в очередь")
    void poisonMessage() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onMessage(json("{")));
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onMessage(json("{\"success\":true}")));
    }
}
