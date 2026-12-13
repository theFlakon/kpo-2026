package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static support.TestData.rub;

import domain.exception.InvalidValueException;
import domain.shared.Money;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.DirectTransactions;
import support.InMemoryAccounts;
import support.InMemoryInbox;
import support.InMemoryOutbox;
import support.InMemoryPayments;
import support.TestData;

@DisplayName("PaymentService — inbox, списание, outbox")
class PaymentServiceTest {

    private final InMemoryInbox inbox = new InMemoryInbox();

    private final InMemoryPayments payments = new InMemoryPayments();

    private final AccountService accounts =
            new AccountService(new InMemoryAccounts());

    private final InMemoryOutbox outbox = new InMemoryOutbox();

    private final DirectTransactions transactions = new DirectTransactions();

    private final PaymentService service = new PaymentService(inbox, payments,
            accounts, outbox, transactions, TestData.CLOCK);

    @BeforeEach
    void richAnna() {
        accounts.open("anna");
        accounts.topUp("anna", rub("100"));
    }

    private Money balance() {
        return accounts.balance("anna").balance();
    }

    @Nested
    @DisplayName("приём (inbox, часть 1)")
    class Receive {

        @Test
        @DisplayName("сообщение сохраняется, но ещё не обрабатывается")
        void storesWithoutProcessing() {
            assertTrue(service.receive(TestData.request("anna", "30")));

            assertEquals(1, inbox.size());
            assertEquals(new Money(rub("100")), balance());
        }

        @Test
        @DisplayName("повтор того же сообщения отбрасывается")
        void duplicateIsIgnored() {
            PaymentRequested request = TestData.request("anna", "30");

            service.receive(request);

            assertFalse(service.receive(request));
            assertEquals(1, inbox.size());
        }

        @Test
        @DisplayName("некорректное сообщение не попадает в inbox")
        void invalidIsRejected() {
            assertThrows(InvalidValueException.class, () -> service.receive(
                    TestData.request("anna", "-1")));
            assertThrows(InvalidValueException.class, () -> service.receive(
                    TestData.request(" ", "1")));
            assertThrows(InvalidValueException.class, () -> service.receive(
                    new PaymentRequested(null, UUID.randomUUID(), "anna",
                            rub("1"))));
            assertEquals(0, inbox.size());
        }
    }

    @Nested
    @DisplayName("обработка (inbox, часть 2, и outbox, часть 1)")
    class Process {

        @Test
        @DisplayName("успех: деньги списаны, событие SUCCESS в outbox")
        void success() {
            PaymentRequested request = TestData.request("anna", "30");
            service.receive(request);

            assertEquals(1, service.processPending());

            assertEquals(new Money(rub("70")), balance());
            PaymentResult result = outbox.events.get(0);
            assertEquals(request.orderId(), result.orderId());
            assertTrue(result.success());
            assertTrue(inbox.pending(10).isEmpty());
        }

        @Test
        @DisplayName("денег не хватает: баланс не меняется, событие FAIL")
        void insufficientFunds() {
            service.receive(TestData.request("anna", "100.01"));

            service.processPending();

            assertEquals(new Money(rub("100")), balance());
            PaymentResult result = outbox.events.get(0);
            assertFalse(result.success());
            assertTrue(result.reason().contains("Недостаточно средств"));
        }

        @Test
        @DisplayName("нет счёта: событие FAIL с причиной")
        void noAccount() {
            service.receive(TestData.request("ghost", "1"));

            service.processPending();

            assertFalse(outbox.events.get(0).success());
            assertTrue(outbox.events.get(0).reason().contains("нет счёта"));
        }

        @Test
        @DisplayName("каждый запрос — отдельная транзакция")
        void transactionPerRequest() {
            service.receive(TestData.request("anna", "1"));
            service.receive(TestData.request("anna", "2"));
            int before = transactions.started;

            service.processPending();

            assertEquals(2, transactions.started - before);
        }

        @Test
        @DisplayName("пустой inbox — ничего не происходит")
        void nothingToDo() {
            assertEquals(0, service.processPending());
            assertTrue(outbox.events.isEmpty());
        }
    }

    @Nested
    @DisplayName("exactly once: одно списание на заказ")
    class ExactlyOnce {

        @Test
        @DisplayName("дубль сообщения после обработки ничего не списывает")
        void duplicateAfterProcessing() {
            PaymentRequested request = TestData.request("anna", "30");
            service.receive(request);
            service.processPending();

            service.receive(request);
            service.processPending();

            assertEquals(new Money(rub("70")), balance());
            assertEquals(1, outbox.events.size());
        }

        @Test
        @DisplayName("другое сообщение для того же заказа ничего не списывает")
        void sameOrderDifferentMessage() {
            PaymentRequested first = TestData.request("anna", "30");
            PaymentRequested again = new PaymentRequested(UUID.randomUUID(),
                    first.orderId(), "anna", rub("30"));
            service.receive(first);
            service.receive(again);

            service.processPending();

            assertEquals(new Money(rub("70")), balance());
            assertEquals(1, outbox.events.size());
            assertEquals(1, payments.payments.size());
            assertTrue(inbox.pending(10).isEmpty());
        }
    }
}
