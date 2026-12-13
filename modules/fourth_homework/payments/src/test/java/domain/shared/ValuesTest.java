package domain.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static support.TestData.rub;

import domain.exception.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Объекты-значения: Money и UserId")
class ValuesTest {

    @Test
    @DisplayName("сумма нормализуется до копеек: 10 и 10.00 равны")
    void moneyIsNormalized() {
        assertEquals(new Money(rub("10.00")), new Money(rub("10")));
        assertEquals("10.50", new Money(rub("10.5")).amount().toPlainString());
    }

    @ParameterizedTest(name = "«{0}» — некорректная сумма")
    @ValueSource(strings = {"-1", "0.001", "1000000000000.01"})
    @DisplayName("отрицательная, с долями копейки и слишком большая сумма")
    void invalidMoney(String amount) {
        assertThrows(InvalidValueException.class, () -> new Money(rub(amount)));
    }

    @Test
    @DisplayName("для оплаты и пополнения сумма строго больше нуля")
    void positiveMoney() {
        assertThrows(InvalidValueException.class, () -> Money.positive(rub("0")));
        assertThrows(InvalidValueException.class, () -> Money.positive(null));
        assertEquals(new Money(rub("1")), Money.positive(rub("1.00")));
    }

    @Test
    @DisplayName("арифметика: вычитание не уходит в минус")
    void arithmetic() {
        Money ten = new Money(rub("10"));
        assertEquals(new Money(rub("15.5")), ten.plus(new Money(rub("5.5"))));
        assertEquals(Money.ZERO, ten.minus(ten));
        assertThrows(InvalidValueException.class,
                () -> ten.minus(new Money(rub("10.01"))));
    }

    @Test
    @DisplayName("пользователь: пробелы по краям убираются")
    void userIdIsStripped() {
        assertEquals(new UserId("anna"), new UserId("  anna "));
    }

    @ParameterizedTest(name = "«{0}» — некорректный пользователь")
    @ValueSource(strings = {"", "   "})
    @DisplayName("пустой пользователь недопустим")
    void blankUserId(String value) {
        assertThrows(InvalidValueException.class, () -> new UserId(value));
        assertThrows(InvalidValueException.class, () -> new UserId(null));
        assertThrows(InvalidValueException.class,
                () -> new UserId("x".repeat(UserId.MAX_LENGTH + 1)));
    }
}
