package adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.AssignmentReports;
import application.DownstreamRejectedException;
import application.NewSubmission;
import application.Report;
import application.ServiceFailedException;
import application.ServiceUnavailableException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.FakeHttpService;

@DisplayName("HttpBuildAnalysis — синхронные вызовы Analysis")
class HttpBuildAnalysisTest {

    private static final Duration TIMEOUT = Duration.ofMillis(300);

    private static final String JSON = "application/json";

    private static final String PROBLEM = "application/problem+json";

    private static final int OK = 200;

    private static final int CREATED = 201;

    private static final int BAD_REQUEST = 400;

    private static final int BAD_GATEWAY = 502;

    private final UUID reportId = UUID.randomUUID();

    private final UUID artifactId = UUID.randomUUID();

    private byte[] reportJson() {
        return ("{\"id\":\"" + reportId + "\",\"student\":\"Анна\","
                + "\"assignmentId\":\"hw-1\",\"artifactId\":\"" + artifactId
                + "\",\"fileName\":\"hw.zip\","
                + "\"submittedAt\":\"2026-11-21T10:15:30Z\","
                + "\"builtAt\":\"2026-11-21T10:15:31Z\","
                + "\"status\":\"FAILED\",\"success\":false,"
                + "\"checks\":[{\"rule\":\"Есть исходный код\","
                + "\"passed\":false,\"message\":\"Нет исходников\"}]}")
                .getBytes(StandardCharsets.UTF_8);
    }

    private HttpBuildAnalysis analysisFor(FakeHttpService service) {
        return new HttpBuildAnalysis(service.client(TIMEOUT));
    }

    @Test
    @DisplayName("analyze: POST /reports с JSON-сдачей, отчёт разобран")
    void analyzePostsJson() throws Exception {
        AtomicReference<String> request = new AtomicReference<>();
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            request.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI().getPath() + "\n"
                    + new String(exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8));
            FakeHttpService.respond(exchange, CREATED, JSON, reportJson());
        })) {
            Report report = analysisFor(service).analyze(new NewSubmission(
                    "Анна", "hw-1", artifactId, "hw.zip"));

            assertTrue(request.get().startsWith("POST /reports\n"));
            assertTrue(request.get().contains("\"assignmentId\":\"hw-1\""));
            assertTrue(request.get().contains(artifactId.toString()));
            assertEquals(reportId, report.id());
            assertEquals("FAILED", report.status());
            assertEquals(false, report.success());
            assertEquals("Есть исходный код", report.checks().get(0).rule());
        }
    }

    @Test
    @DisplayName("report и assignment: пути, в том числе с кириллицей")
    void readsUseCorrectPaths() throws Exception {
        AtomicReference<String> path = new AtomicReference<>();
        String summary = "{\"assignmentId\":\"ДЗ-1\",\"total\":0,"
                + "\"successful\":0,\"failed\":0,\"reports\":[]}";
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            path.set(exchange.getRequestURI().getRawPath());
            FakeHttpService.respond(exchange, OK, JSON,
                    path.get().startsWith("/reports/") ? reportJson()
                            : summary.getBytes(StandardCharsets.UTF_8));
        })) {
            HttpBuildAnalysis analysis = analysisFor(service);

            analysis.report(reportId);
            assertEquals("/reports/" + reportId, path.get());

            AssignmentReports reports = analysis.assignment("ДЗ-1");
            assertEquals("/assignments/%D0%94%D0%97-1/reports", path.get());
            assertEquals("ДЗ-1", reports.assignmentId());
            assertEquals(0, reports.total());
        }
    }

    @Test
    @DisplayName("400 от Analysis → DownstreamRejectedException с текстом")
    void validationErrorIsPassedThrough() {
        String problem = "{\"status\":400,"
                + "\"detail\":\"Имя студента не может быть пустым\"}";
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, BAD_REQUEST, PROBLEM,
                        problem.getBytes(StandardCharsets.UTF_8)))) {
            DownstreamRejectedException e = assertThrows(
                    DownstreamRejectedException.class,
                    () -> analysisFor(service).analyze(new NewSubmission(
                            " ", "hw-1", artifactId, "hw.zip")));

            assertEquals("analysis", e.getService());
            assertEquals(BAD_REQUEST, e.getStatus());
            assertEquals("Имя студента не может быть пустым", e.getDetail());
        }
    }

    @Test
    @DisplayName("502 от Analysis (упал Store) → ServiceFailedException с цепочкой")
    void chainFailureIsReported() {
        String problem = "{\"status\":502,"
                + "\"detail\":\"Сервис store недоступен: отказ\"}";
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, BAD_GATEWAY, PROBLEM,
                        problem.getBytes(StandardCharsets.UTF_8)))) {
            ServiceFailedException e = assertThrows(
                    ServiceFailedException.class,
                    () -> analysisFor(service).report(reportId));

            assertEquals("analysis", e.getService());
            assertTrue(e.getMessage().contains("Сервис store недоступен"));
        }
    }

    @Test
    @DisplayName("Analysis выключен → ServiceUnavailableException")
    void analysisIsDown() {
        String deadUrl;
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, OK, JSON, new byte[0]))) {
            deadUrl = service.url();
        }
        HttpBuildAnalysis analysis = new HttpBuildAnalysis(
                FakeHttpService.client(deadUrl, TIMEOUT));

        ServiceUnavailableException e = assertThrows(
                ServiceUnavailableException.class,
                () -> analysis.report(reportId));

        assertEquals("analysis", e.getService());
    }
}
