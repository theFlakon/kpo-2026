package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static support.TestData.rub;

import domain.exception.InvalidValueException;
import domain.exception.UnknownOrderException;
import domain.order.Order;
import domain.order.OrderStatus;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.DirectTransactions;
import support.InMemoryOrders;
import support.InMemoryOutbox;
import support.TestData;

@DisplayName("OrderService — заказы и итог оплаты")
class OrderServiceTest {

    private final InMemoryOrders orders = new InMemoryOrders();

    private final InMemoryOutbox outbox = new InMemoryOutbox();

    private final DirectTransactions transactions = new DirectTransactions();

    private final OrderService service = new OrderService(orders, outbox,
            transactions, TestData.CLOCK);

    private PaymentResult result(Order order, boolean success, String reason) {
        return new PaymentResult(UUID.randomUUID(), order.id().value(),
                success, reason);
    }

    @Nested
    @DisplayName("создание (outbox, часть 1)")
    class Create {

        @Test
        @DisplayName("заказ NEW и запрос на оплату — в одной транзакции")
        void orderAndRequestTogether() {
            Order order = service.create("anna", rub("300"), "Худи");

            assertEquals(OrderStatus.NEW, order.status());
            assertEquals(1, transactions.started);
            PaymentRequested request = outbox.events.get(0);
            assertEquals(order.id().value(), request.orderId());
            assertEquals("anna", request.userId());
            assertEquals(rub("300.00"), request.amount());
        }

        @Test
        @DisplayName("некорректный заказ не создаётся и не оплачивается")
        void invalidOrder() {
            assertThrows(InvalidValueException.class,
                    () -> service.create("anna", rub("0"), "Худи"));
            assertThrows(InvalidValueException.class,
                    () -> service.create("anna", rub("10"), ""));
            assertThrows(InvalidValueException.class,
                    () -> service.create(null, rub("10"), "Худи"));

            assertTrue(outbox.events.isEmpty());
            assertEquals(0, transactions.started);
        }
    }

    @Nested
    @DisplayName("просмотр")
    class Read {

        @Test
        @DisplayName("список — только свои заказы")
        void ownOrdersOnly() {
            service.create("anna", rub("1"), "Чай");
            service.create("anna", rub("2"), "Кружка");
            service.create("boris", rub("3"), "Шарф");

            assertEquals(2, service.orders("anna").size());
            assertEquals(1, service.orders("boris").size());
        }

        @Test
        @DisplayName("чужой или несуществующий заказ не виден")
        void foreignOrderIsHidden() {
            Order order = service.create("anna", rub("1"), "Чай");

            assertEquals(order, service.order("anna", order.id().value()));
            assertThrows(UnknownOrderException.class,
                    () -> service.order("boris", order.id().value()));
            assertThrows(UnknownOrderException.class,
                    () -> service.order("anna", UUID.randomUUID()));
        }
    }

    @Nested
    @DisplayName("итог оплаты (идемпотентно)")
    class Result {

        @Test
        @DisplayName("успех → FINISHED")
        void success() {
            Order order = service.create("anna", rub("1"), "Чай");

            assertTrue(service.applyPaymentResult(result(order, true, null)));

            assertEquals(OrderStatus.FINISHED,
                    service.order("anna", order.id().value()).status());
        }

        @Test
        @DisplayName("неуспех → CANCELLED с причиной")
        void failure() {
            Order order = service.create("anna", rub("1"), "Чай");

            service.applyPaymentResult(result(order, false, "Нет счёта"));

            Order cancelled = service.order("anna", order.id().value());
            assertEquals(OrderStatus.CANCELLED, cancelled.status());
            assertEquals("Нет счёта", cancelled.reason());
        }

        @Test
        @DisplayName("повтор события ничего не меняет")
        void duplicateIsHarmless() {
            Order order = service.create("anna", rub("1"), "Чай");
            PaymentResult paid = result(order, true, null);

            service.applyPaymentResult(paid);

            assertFalse(service.applyPaymentResult(paid));
            assertFalse(service.applyPaymentResult(
                    result(order, false, "поздно")));
            assertEquals(1, orders.completions);
            assertEquals(OrderStatus.FINISHED,
                    service.order("anna", order.id().value()).status());
        }

        @Test
        @DisplayName("событие о неизвестном заказе игнорируется; без orderId — ошибка")
        void unknownOrder() {
            assertFalse(service.applyPaymentResult(new PaymentResult(
                    UUID.randomUUID(), UUID.randomUUID(), true, null)));
            assertThrows(InvalidValueException.class,
                    () -> service.applyPaymentResult(new PaymentResult(
                            UUID.randomUUID(), null, true, null)));
        }
    }
}
