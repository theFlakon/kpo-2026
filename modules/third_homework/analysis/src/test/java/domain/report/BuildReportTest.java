package domain.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.TestData;

@DisplayName("BuildReport — отчёт о сборке")
class BuildReportTest {

    private static final CheckResult OK = CheckResult.passed("a", "ok");

    private static final CheckResult BAD = CheckResult.failed("b", "bad");

    @Test
    @DisplayName("все проверки пройдены — SUCCESS")
    void successWhenAllPassed() {
        BuildReport report = TestData.report("hw-1", OK, OK);

        assertTrue(report.success());
        assertEquals(BuildStatus.SUCCESS, report.status());
    }

    @Test
    @DisplayName("одна непройденная проверка — FAILED")
    void failedWhenAnyFailed() {
        BuildReport report = TestData.report("hw-1", OK, BAD);

        assertEquals(false, report.success());
        assertEquals(BuildStatus.FAILED, report.status());
    }

    @Test
    @DisplayName("отчёт без проверок невозможен")
    void requiresChecks() {
        assertThrows(IllegalArgumentException.class,
                () -> TestData.report("hw-1"));
    }

    @Test
    @DisplayName("список проверок копируется: отчёт неизменяем")
    void checksAreCopied() {
        List<CheckResult> checks = new ArrayList<>(List.of(OK));
        BuildReport report = new BuildReport(ReportId.random(),
                TestData.report("hw-1", OK).submission(), checks,
                TestData.NOW);

        checks.add(BAD);

        assertTrue(report.success());
        assertEquals(1, report.checks().size());
    }
}
