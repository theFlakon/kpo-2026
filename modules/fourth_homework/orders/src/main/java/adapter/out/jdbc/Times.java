package adapter.out.jdbc;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Перевод моментов времени для столбцов {@code TIMESTAMPTZ}.
 */
final class Times {

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private Times() {
    }

    /**
     * Момент для параметра запроса.
     *
     * @param instant момент
     * @return то же время в UTC
     */
    static OffsetDateTime of(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
