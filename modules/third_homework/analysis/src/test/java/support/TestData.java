package support;

import domain.build.Project;
import domain.report.AssignmentId;
import domain.report.BuildReport;
import domain.report.ArtifactId;
import domain.report.CheckResult;
import domain.report.ReportId;
import domain.report.Submission;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Готовые тестовые данные (паттерн Object Mother).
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
     * Проект, который собирается: сборочный файл и исходники.
     *
     * @return проект
     */
    public static Project goodProject() {
        return new Project("hw.zip", 1000,
                List.of("build.gradle.kts", "src/main/java/app/Main.java"),
                true);
    }

    /**
     * «Архив из одного README».
     *
     * @return проект
     */
    public static Project readmeOnly() {
        return new Project("hw.zip", 100, List.of("README.md"), true);
    }

    /**
     * Пустой файл.
     *
     * @return проект
     */
    public static Project emptyFile() {
        return new Project("empty.zip", 0, List.of(), false);
    }

    /**
     * Отчёт с заданными проверками.
     *
     * @param assignment задание
     * @param checks     результаты проверок
     * @return отчёт
     */
    public static BuildReport report(String assignment,
                                     CheckResult... checks) {
        Submission submission = new Submission("Анна", new AssignmentId(assignment),
                new ArtifactId(UUID.randomUUID()), "hw.zip", NOW);
        return new BuildReport(ReportId.random(), submission,
                List.of(checks), NOW);
    }
}
