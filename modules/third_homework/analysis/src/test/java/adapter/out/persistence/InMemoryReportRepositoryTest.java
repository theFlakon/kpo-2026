package adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.report.AssignmentId;
import domain.report.BuildReport;
import domain.report.CheckResult;
import domain.report.ReportId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.TestData;

@DisplayName("InMemoryReportRepository — отчёты в памяти")
class InMemoryReportRepositoryTest {

    private final InMemoryReportRepository repository =
            new InMemoryReportRepository();

    @Test
    @DisplayName("сохранённый отчёт находится, чужой идентификатор — нет")
    void saveAndFind() {
        BuildReport report = TestData.report("hw-1",
                CheckResult.passed("a", "ok"));

        repository.save(report);

        assertEquals(Optional.of(report), repository.find(report.id()));
        assertTrue(repository.find(ReportId.random()).isEmpty());
    }

    @Test
    @DisplayName("по заданию возвращаются только его отчёты")
    void findByAssignment() {
        BuildReport mine = TestData.report("hw-1",
                CheckResult.passed("a", "ok"));
        BuildReport other = TestData.report("hw-2",
                CheckResult.passed("a", "ok"));
        repository.save(mine);
        repository.save(other);

        assertEquals(List.of(mine),
                repository.findByAssignment(new AssignmentId("hw-1")));
        assertTrue(repository.findByAssignment(new AssignmentId("hw-3"))
                .isEmpty());
    }
}
