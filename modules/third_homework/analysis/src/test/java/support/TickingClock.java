package support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Часы, которые при каждом обращении уходят на секунду вперёд.
 *
 * <p>Нужны, чтобы порядок сдач в тестах определялся временем, а не
 * случайностью.
 */
public final class TickingClock extends Clock {

    /** Сколько обращений к часам уже было. */
    private long ticks;

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        ticks++;
        return TestData.NOW.plusSeconds(ticks);
    }
}
