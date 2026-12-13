package domain.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static support.TestData.rub;

import domain.exception.InvalidValueException;
import domain.shared.Money;
import domain.shared.UserId;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Order — заказ и его статусы")
class OrderTest {

    private static final Instant T0 = Instant.parse("2026-12-20T10:00:00Z");

    private static final Instant T1 = T0.plusSeconds(1);

    private final Order order = Order.create(new UserId("anna"),
            new Money(rub("300")), "  Худи «Вышка»  ", T0);

    @Test
    @DisplayName("новый заказ в статусе NEW, описание без пробелов по краям")
    void newOrder() {
        assertEquals(OrderStatus.NEW, order.status());
        assertTrue(order.isNew());
        assertEquals("Худи «Вышка»", order.description());
        assertNull(order.reason());
    }

    @Test
    @DisplayName("оплата прошла → FINISHED, не прошла → CANCELLED с причиной")
    void transitions() {
        Order finished = order.finish(T1);
        Order cancelled = order.cancel("Недостаточно средств", T1);

        assertEquals(OrderStatus.FINISHED, finished.status());
        assertEquals(T1, finished.updatedAt());
        assertEquals(OrderStatus.CANCELLED, cancelled.status());
        assertEquals("Недостаточно средств", cancelled.reason());
        assertFalse(cancelled.isNew());
    }

    @Test
    @DisplayName("итог оплаты окончательный")
    void finalStatus() {
        Order finished = order.finish(T1);

        assertThrows(IllegalStateException.class, () -> finished.cancel("x", T1));
        assertThrows(IllegalStateException.class, () -> finished.finish(T1));
    }

    @Test
    @DisplayName("пустое или слишком длинное описание, нулевая сумма — ошибка")
    void invalid() {
        UserId anna = new UserId("anna");
        Money one = new Money(rub("1"));

        assertThrows(InvalidValueException.class,
                () -> Order.create(anna, one, " ", T0));
        assertThrows(InvalidValueException.class,
                () -> Order.create(anna, one, null, T0));
        assertThrows(InvalidValueException.class, () -> Order.create(anna, one,
                "x".repeat(Order.MAX_DESCRIPTION + 1), T0));
        assertThrows(InvalidValueException.class,
                () -> Order.create(anna, Money.ZERO, "чай", T0));
    }
}
