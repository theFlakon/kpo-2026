package support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Готовые тестовые данные.
 */
public final class TestData {

    /** Фиксированные часы. */
    public static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private TestData() {
    }

    /**
     * Сумма из строки.
     *
     * @param amount сумма
     * @return число
     */
    public static BigDecimal rub(String amount) {
        return new BigDecimal(amount);
    }
}
