package support;

import application.AssignmentReports;
import application.Check;
import application.Report;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Готовые тестовые данные.
 */
public final class TestData {

    /** Момент сдачи в тестах. */
    public static final Instant NOW = Instant.parse("2026-11-21T10:15:30Z");

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private TestData() {
    }

    /**
     * Отчёт с заданными данными.
     *
     * @param student      имя студента
     * @param assignmentId задание
     * @param success      прошли ли все проверки
     * @return отчёт
     */
    public static Report report(String student, String assignmentId,
                                boolean success) {
        return new Report(UUID.randomUUID(), student, assignmentId,
                UUID.randomUUID(), "hw.zip", NOW, NOW,
                success ? "SUCCESS" : "FAILED", success,
                List.of(new Check("Файл не пустой", true, "Размер: 10 байт"),
                        new Check("Есть исходный код", success,
                                success ? "Файлов: 2" : "Нет исходников")));
    }

    /**
     * Сводка по отчётам.
     *
     * @param assignmentId задание
     * @param reports      отчёты
     * @return сводка со счётчиками
     */
    public static AssignmentReports summary(String assignmentId,
                                            Report... reports) {
        int ok = (int) List.of(reports).stream().filter(Report::success)
                .count();
        return new AssignmentReports(assignmentId, reports.length, ok,
                reports.length - ok, List.of(reports));
    }
}
