package adapter.out.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.ArtifactMissingException;
import application.StoreUnavailableException;
import domain.build.Project;
import domain.report.ArtifactId;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.FakeHttpService;
import support.Zips;

@DisplayName("StoreProjectReader — синхронный вызов Store")
class StoreProjectReaderTest {

    private static final Duration TIMEOUT = Duration.ofMillis(300);

    private static final int NOT_FOUND = 404;

    private static final int SERVER_ERROR = 500;

    private final ArtifactId id = new ArtifactId(UUID.randomUUID());

    private final ArchiveDescriber archives =
            new ArchiveDescriber(100, 1_000_000);

    private StoreProjectReader readerFor(FakeHttpService store) {
        return new StoreProjectReader(store.client(TIMEOUT), archives);
    }

    @Test
    @DisplayName("файл скачивается по GET /files/{id} и описывается")
    void downloadsAndDescribes() throws Exception {
        AtomicReference<String> path = new AtomicReference<>();
        byte[] zip = Zips.zip("build.gradle.kts", "x", "src/A.java", "y");
        try (FakeHttpService store = FakeHttpService.start(exchange -> {
            path.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI().getPath());
            FakeHttpService.respond(exchange, 200,
                    "application/octet-stream", zip);
        })) {
            Project project = readerFor(store).read(id, "hw.zip");

            assertEquals("GET /files/" + id.value(), path.get());
            assertTrue(project.readable());
            assertEquals(List.of("build.gradle.kts", "src/A.java"),
                    project.paths());
        }
    }

    @Test
    @DisplayName("пустой файл (200 без тела) — проект нулевого размера")
    void emptyBody() {
        try (FakeHttpService store = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, 200,
                        "application/octet-stream", new byte[0]))) {
            Project project = readerFor(store).read(id, "empty.zip");

            assertEquals(0, project.size());
            assertFalse(project.readable());
        }
    }

    @Test
    @DisplayName("404 от Store — ArtifactMissingException")
    void missingFile() {
        try (FakeHttpService store = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, NOT_FOUND,
                        "application/problem+json", new byte[0]))) {
            assertThrows(ArtifactMissingException.class,
                    () -> readerFor(store).read(id, "hw.zip"));
        }
    }

    @Test
    @DisplayName("500 от Store — StoreUnavailableException с кодом")
    void storeError() {
        try (FakeHttpService store = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, SERVER_ERROR,
                        "text/plain", new byte[0]))) {
            StoreUnavailableException e = assertThrows(
                    StoreUnavailableException.class,
                    () -> readerFor(store).read(id, "hw.zip"));

            assertTrue(e.getMessage().contains("500"));
        }
    }

    @Test
    @DisplayName("Store выключен: отказ в соединении — StoreUnavailableException")
    void storeIsDown() {
        String deadUrl;
        try (FakeHttpService store = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, 200, "text/plain",
                        new byte[0]))) {
            deadUrl = store.url();
        }
        StoreProjectReader reader = new StoreProjectReader(
                FakeHttpService.client(deadUrl, TIMEOUT), archives);

        assertThrows(StoreUnavailableException.class,
                () -> reader.read(id, "hw.zip"));
    }

    @Test
    @DisplayName("Store завис: по таймауту — StoreUnavailableException")
    void storeHangs() {
        try (FakeHttpService store = FakeHttpService.start(exchange -> {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        })) {
            assertThrows(StoreUnavailableException.class,
                    () -> readerFor(store).read(id, "hw.zip"));
        }
    }
}
