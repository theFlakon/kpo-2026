package support;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Готовые тестовые данные.
 */
public final class TestData {

    /** Момент, который показывают фиксированные часы. */
    public static final Instant NOW = Instant.parse("2026-11-21T10:15:30Z");

    /** Фиксированные часы: время сохранения в тестах предсказуемо. */
    public static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private TestData() {
    }

    /**
     * Содержимое файла из текста.
     *
     * @param text текст
     * @return байты в UTF-8
     */
    public static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
