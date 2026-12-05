package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import adapter.out.persistence.InMemoryReportRepository;
import domain.build.BuildAnalyzer;
import domain.build.BuildScriptRule;
import domain.build.NotEmptyRule;
import domain.build.Project;
import domain.build.ReadableArchiveRule;
import domain.build.SourcesRule;
import domain.exception.InvalidTextException;
import domain.exception.MissingValueException;
import domain.exception.UnknownReportException;
import domain.report.AssignmentId;
import domain.report.BuildReport;
import domain.report.CheckResult;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.TestData;
import support.TickingClock;

@DisplayName("AnalysisService — сценарии анализа")
class AnalysisServiceTest {

    private final InMemoryReportRepository repository =
            new InMemoryReportRepository();

    private final AtomicInteger reads = new AtomicInteger();

    private Project project = TestData.goodProject();

    private final ProjectReader reader = (artifactId, fileName) -> {
        reads.incrementAndGet();
        return project;
    };

    private final AnalysisService service = new AnalysisService(repository,
            reader, new BuildAnalyzer(List.of(new NotEmptyRule(),
                    new ReadableArchiveRule(), new SourcesRule(),
                    new BuildScriptRule())), new TickingClock());

    private BuildReport submit(String assignment) {
        return service.analyze("Анна", assignment, UUID.randomUUID(), "hw.zip");
    }

    @Test
    @DisplayName("собирающийся проект: все проверки зелёные, отчёт сохранён")
    void successfulBuild() {
        BuildReport report = submit("hw-1");

        assertTrue(report.success());
        assertEquals(4, report.checks().size());
        assertTrue(report.builtAt().isAfter(report.submission().submittedAt()));
        assertEquals(report, service.report(report.id().value()));
    }

    @Test
    @DisplayName("«архив из одного README»: отчёт сохранён, красный")
    void failedBuildIsStillStored() {
        project = TestData.readmeOnly();

        BuildReport report = submit("hw-1");

        assertFalse(report.success());
        assertEquals(List.of("Есть исходный код", "Есть сборочный файл"),
                report.checks().stream().filter(c -> !c.passed())
                        .map(CheckResult::rule).toList());
        assertEquals(1, service.assignment("hw-1").total());
    }

    @Test
    @DisplayName("некорректные данные: ошибка до обращения к Store")
    void invalidDataStopsBeforeStore() {
        assertThrows(InvalidTextException.class,
                () -> service.analyze(" ", "hw-1", UUID.randomUUID(), "a.zip"));
        assertThrows(InvalidTextException.class,
                () -> service.analyze("Анна", "", UUID.randomUUID(), "a.zip"));
        assertThrows(MissingValueException.class,
                () -> service.analyze("Анна", "hw-1", null, "a.zip"));

        assertEquals(0, reads.get());
    }

    @Test
    @DisplayName("Store недоступен: ошибка пробрасывается, отчёт не сохраняется")
    void storeFailureIsNotStored() {
        AnalysisService broken = new AnalysisService(repository,
                (artifactId, fileName) -> {
                    throw new StoreUnavailableException("ответил кодом 500");
                }, new BuildAnalyzer(List.of(new NotEmptyRule())),
                new TickingClock());

        assertThrows(StoreUnavailableException.class, () -> broken.analyze(
                "Анна", "hw-1", UUID.randomUUID(), "a.zip"));

        assertEquals(0, service.assignment("hw-1").total());
    }

    @Test
    @DisplayName("сводка по заданию: счётчики и порядок сдач")
    void assignmentSummary() {
        BuildReport first = submit("hw-1");
        project = TestData.readmeOnly();
        BuildReport second = submit("hw-1");
        project = TestData.goodProject();
        submit("hw-1");
        submit("hw-2");

        AssignmentReports summary = service.assignment("hw-1");

        assertEquals(3, summary.total());
        assertEquals(2, summary.successful());
        assertEquals(1, summary.failed());
        assertEquals(List.of(first.id(), second.id()), summary.reports()
                .subList(0, 2).stream().map(BuildReport::id).toList());
        assertEquals(new AssignmentId("hw-1"), summary.assignment());
    }

    @Test
    @DisplayName("задание без сдач — пустая сводка, а не ошибка")
    void emptyAssignment() {
        AssignmentReports summary = service.assignment("hw-9");

        assertEquals(0, summary.total());
        assertEquals(0, summary.failed());
    }

    @Test
    @DisplayName("неизвестный отчёт — UnknownReportException")
    void unknownReport() {
        UUID id = UUID.randomUUID();

        assertThrows(UnknownReportException.class, () -> service.report(id));
    }
}
