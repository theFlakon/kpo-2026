package domain.shared;

import domain.exception.InvalidValueException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Неотрицательная сумма в рублях с копейками.
 *
 * <p>Объект-значение: создаётся только корректным, арифметика возвращает
 * новый объект. Отрицательной суммы не бывает, поэтому и отрицательный
 * баланс невозможно даже записать.
 *
 * @param amount сумма, не больше двух знаков после запятой
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    /** Ноль рублей. */
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    /** Знаков после запятой: копейки. */
    private static final int SCALE = 2;

    /** Верхняя граница суммы: защищает столбец NUMERIC(15, 2). */
    private static final BigDecimal MAX = new BigDecimal("1000000000000");

    /**
     * Проверяет и нормализует сумму.
     *
     * @param amount сумма
     */
    public Money {
        if (amount == null) {
            throw new InvalidValueException("Сумма обязательна");
        }
        if (amount.signum() < 0) {
            throw new InvalidValueException(
                    "Сумма не может быть отрицательной: " + amount);
        }
        if (amount.stripTrailingZeros().scale() > SCALE) {
            throw new InvalidValueException(
                    "В сумме не больше двух знаков после запятой: " + amount);
        }
        if (amount.compareTo(MAX) > 0) {
            throw new InvalidValueException("Слишком большая сумма: "
                    + amount);
        }
        amount = amount.setScale(SCALE, RoundingMode.UNNECESSARY);
    }

    /**
     * Строго положительная сумма: для пополнения и оплаты.
     *
     * @param amount сумма
     * @return сумма
     */
    public static Money positive(BigDecimal amount) {
        Money money = new Money(amount);
        if (money.amount.signum() == 0) {
            throw new InvalidValueException("Сумма должна быть больше нуля");
        }
        return money;
    }

    /**
     * Сумма двух сумм.
     *
     * @param other слагаемое
     * @return новая сумма
     */
    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    /**
     * Разность сумм; результат не может быть отрицательным.
     *
     * @param other вычитаемое
     * @return новая сумма
     */
    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }
}
