package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.FakeBuildAnalysis;
import support.FakeFileStore;

@DisplayName("SubmissionService — оркестрация сдачи")
class SubmissionServiceTest {

    private static final byte[] CONTENT = {1, 2, 3};

    private final FakeFileStore files = new FakeFileStore();

    private final FakeBuildAnalysis analysis = new FakeBuildAnalysis();

    private final SubmissionService service =
            new SubmissionService(files, analysis);

    @Nested
    @DisplayName("счастливый путь")
    class Success {

        @Test
        @DisplayName("Store → Analysis: проверке уходит идентификатор из Store")
        void storesThenAnalyzes() {
            Report report = service.submit("Анна", "hw-1", "hw.zip", CONTENT);

            assertEquals(List.of("save"), files.calls);
            NewSubmission sent = analysis.submissions.get(0);
            assertEquals(files.storedId, sent.artifactId());
            assertEquals("Анна", sent.student());
            assertEquals("hw-1", sent.assignmentId());
            assertEquals("hw.zip", sent.fileName());
            assertTrue(report.success());
        }

        @Test
        @DisplayName("пустой файл тоже уходит в Store: решает Analysis")
        void emptyFileIsForwarded() {
            service.submit("Анна", "hw-1", "empty.zip", new byte[0]);

            assertEquals(List.of("save"), files.calls);
            assertEquals(1, analysis.submissions.size());
        }
    }

    @Nested
    @DisplayName("сбои сервисов")
    class Failures {

        @Test
        @DisplayName("Store недоступен: ошибка клиенту, Analysis не вызывается")
        void storeDown() {
            files.saveFailure = new ServiceUnavailableException("store",
                    new IOException("refused"));

            ServiceUnavailableException e = assertThrows(
                    ServiceUnavailableException.class,
                    () -> service.submit("Анна", "hw-1", "hw.zip", CONTENT));

            assertEquals("store", e.getService());
            assertTrue(analysis.submissions.isEmpty());
        }

        @Test
        @DisplayName("Analysis недоступен: файл удаляется из Store (компенсация)")
        void analysisDownRemovesFile() {
            analysis.failure = new ServiceUnavailableException("analysis",
                    new IOException("refused"));

            assertThrows(ServiceUnavailableException.class,
                    () -> service.submit("Анна", "hw-1", "hw.zip", CONTENT));

            assertEquals(List.of("save", "delete:" + files.storedId),
                    files.calls);
        }

        @Test
        @DisplayName("Analysis отклонил данные (4xx): ошибка та же, файл удалён")
        void analysisRejectsRemovesFile() {
            DownstreamRejectedException rejected =
                    new DownstreamRejectedException("analysis", 400,
                            "Имя студента не может быть пустым");
            analysis.failure = rejected;

            assertSame(rejected, assertThrows(
                    DownstreamRejectedException.class,
                    () -> service.submit("Анна", "hw-1", "hw.zip", CONTENT)));

            assertEquals(List.of("save", "delete:" + files.storedId),
                    files.calls);
        }

        @Test
        @DisplayName("не удалась и компенсация: клиент видит исходную ошибку")
        void compensationFailureDoesNotMaskOriginal() {
            ServiceFailedException original = new ServiceFailedException(
                    "analysis", 502, "store недоступен");
            analysis.failure = original;
            files.deleteFailure = new ServiceUnavailableException("store",
                    new IOException("refused"));

            assertSame(original, assertThrows(ServiceFailedException.class,
                    () -> service.submit("Анна", "hw-1", "hw.zip", CONTENT)));
        }
    }

    @Test
    @DisplayName("неполный запрос отклоняется до обращения к Store")
    void incompleteRequestDoesNotTouchStore() {
        assertThrows(InvalidSubmissionException.class,
                () -> service.submit(" ", "hw-1", "hw.zip", CONTENT));
        assertThrows(InvalidSubmissionException.class,
                () -> service.submit("Анна", null, "hw.zip", CONTENT));
        assertThrows(InvalidSubmissionException.class,
                () -> service.submit("Анна", "hw-1", null, CONTENT));

        assertTrue(files.calls.isEmpty());
    }

    @Test
    @DisplayName("скачивание файла — вызов Store")
    void fileIsDownloadedFromStore() {
        Download download = service.file(files.storedId);

        assertEquals("hw.zip", download.fileName());
        assertEquals(List.of("download:" + files.storedId), files.calls);
    }

    @Test
    @DisplayName("ReportService передаёт запросы в Analysis")
    void reportServiceDelegates() {
        ReportService reports = new ReportService(analysis);

        assertEquals("hw-1", reports.report(files.storedId).assignmentId());
        assertEquals("hw-2", reports.assignment("hw-2").assignmentId());
    }
}
