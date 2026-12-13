package domain.account;

import domain.exception.InsufficientFundsException;
import domain.shared.Money;
import domain.shared.UserId;
import lombok.NonNull;

/**
 * Счёт пользователя.
 *
 * <p>Неизменяемый снимок: операции возвращают новый снимок со следующей
 * версией. Пара «было → стало» и есть то, что хранилище применяет
 * атомарно (Compare-and-Swap по версии), поэтому параллельные операции
 * не теряют друг друга.
 *
 * @param userId  владелец; у пользователя не больше одного счёта
 * @param balance баланс
 * @param version номер версии снимка, растёт с каждой операцией
 */
public record Account(@NonNull UserId userId, @NonNull Money balance,
                      long version) {

    /**
     * Новый пустой счёт.
     *
     * @param userId владелец
     * @return счёт с нулевым балансом
     */
    public static Account open(UserId userId) {
        return new Account(userId, Money.ZERO, 0);
    }

    /**
     * Пополнение.
     *
     * @param amount сумма пополнения
     * @return новый снимок
     */
    public Account deposit(Money amount) {
        return new Account(userId, balance.plus(amount), version + 1);
    }

    /**
     * Списание; баланс не может уйти в минус.
     *
     * @param amount сумма списания
     * @return новый снимок
     * @throws InsufficientFundsException если денег не хватает
     */
    public Account withdraw(Money amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Недостаточно средств: "
                    + "на счёте " + balance.amount() + ", нужно "
                    + amount.amount());
        }
        return new Account(userId, balance.minus(amount), version + 1);
    }
}
