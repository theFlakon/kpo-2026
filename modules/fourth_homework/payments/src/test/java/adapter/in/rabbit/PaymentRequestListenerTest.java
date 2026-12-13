package adapter.in.rabbit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import application.AccountService;
import application.PaymentService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import support.DirectTransactions;
import support.InMemoryAccounts;
import support.InMemoryInbox;
import support.InMemoryOutbox;
import support.InMemoryPayments;
import support.TestData;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("PaymentRequestListener — разбор сообщения без брокера")
class PaymentRequestListenerTest {

    private final InMemoryInbox inbox = new InMemoryInbox();

    private final PaymentRequestListener listener = new PaymentRequestListener(
            new PaymentService(inbox, new InMemoryPayments(),
                    new AccountService(new InMemoryAccounts()),
                    new InMemoryOutbox(), new DirectTransactions(),
                    TestData.CLOCK),
            JsonMapper.builder().build());

    private static Message json(String body) {
        return new Message(body.getBytes(StandardCharsets.UTF_8),
                new MessageProperties());
    }

    @Test
    @DisplayName("корректный JSON попадает в inbox; дубль — нет")
    void validMessage() {
        Message message = json("""
                {"messageId":"11111111-1111-1111-1111-111111111111",
                 "orderId":"22222222-2222-2222-2222-222222222222",
                 "userId":"anna","amount":30.50}""");

        listener.onMessage(message);
        listener.onMessage(message);

        assertEquals(1, inbox.size());
        assertEquals("30.50",
                inbox.pending(1).get(0).amount().toPlainString());
    }

    @Test
    @DisplayName("не JSON или неверные данные — отказ без возврата в очередь")
    void poisonMessage() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onMessage(json("не json")));
        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onMessage(json("""
                        {"messageId":"11111111-1111-1111-1111-111111111111",
                         "orderId":"22222222-2222-2222-2222-222222222222",
                         "userId":"anna","amount":-5}""")));
        assertEquals(0, inbox.size());
    }
}
