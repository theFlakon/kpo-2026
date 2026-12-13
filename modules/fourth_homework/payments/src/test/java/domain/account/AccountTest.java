package domain.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static support.TestData.rub;

import domain.exception.InsufficientFundsException;
import domain.shared.Money;
import domain.shared.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Account — счёт как неизменяемый снимок")
class AccountTest {

    private final Account empty = Account.open(new UserId("anna"));

    @Test
    @DisplayName("новый счёт пустой, версия 0")
    void newAccountIsEmpty() {
        assertEquals(Money.ZERO, empty.balance());
        assertEquals(0, empty.version());
    }

    @Test
    @DisplayName("пополнение и списание дают новый снимок со следующей версией")
    void operationsProduceNextVersion() {
        Account topped = empty.deposit(new Money(rub("100")));
        Account paid = topped.withdraw(new Money(rub("30")));

        assertEquals(new Money(rub("70")), paid.balance());
        assertEquals(2, paid.version());
        assertEquals(Money.ZERO, empty.balance());
    }

    @Test
    @DisplayName("списать больше баланса нельзя")
    void cannotOverdraw() {
        Account topped = empty.deposit(new Money(rub("10")));

        assertThrows(InsufficientFundsException.class,
                () -> topped.withdraw(new Money(rub("10.01"))));
        assertEquals(Money.ZERO,
                topped.withdraw(new Money(rub("10"))).balance());
    }
}
