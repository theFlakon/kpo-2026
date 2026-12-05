package adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import application.DownstreamRejectedException;
import application.Download;
import application.ServiceFailedException;
import application.ServiceUnavailableException;
import application.StoredFile;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.FakeHttpService;

@DisplayName("HttpFileStore — синхронные вызовы Store")
class HttpFileStoreTest {

    private static final Duration TIMEOUT = Duration.ofMillis(300);

    private static final String JSON = "application/json";

    private static final String PROBLEM = "application/problem+json";

    private static final int OK = 200;

    private static final int CREATED = 201;

    private static final int NO_CONTENT = 204;

    private static final int NOT_FOUND = 404;

    private static final int SERVER_ERROR = 500;

    private final UUID id = UUID.randomUUID();

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private HttpFileStore storeFor(FakeHttpService service) {
        return new HttpFileStore(service.client(TIMEOUT));
    }

    @Test
    @DisplayName("save: POST /files multipart с именем и байтами файла")
    void savePostsMultipart() throws Exception {
        AtomicReference<String> request = new AtomicReference<>();
        AtomicReference<String> contentType = new AtomicReference<>();
        String json = "{\"id\":\"" + id + "\",\"fileName\":\"hw.zip\","
                + "\"size\":7,\"storedAt\":\"2026-11-21T10:15:30Z\"}";
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            request.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI().getPath() + "\n"
                    + new String(exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8));
            contentType.set(exchange.getRequestHeaders()
                    .getFirst("Content-Type"));
            FakeHttpService.respond(exchange, CREATED, JSON, utf8(json));
        })) {
            StoredFile stored = storeFor(service).save("hw.zip",
                    utf8("payload"));

            assertTrue(contentType.get().startsWith("multipart/form-data"));
            assertTrue(request.get().startsWith("POST /files\n"));
            assertTrue(request.get().contains("filename=\"hw.zip\""));
            assertTrue(request.get().contains("payload"));
            assertEquals(id, stored.id());
            assertEquals(7, stored.size());
            assertEquals(Instant.parse("2026-11-21T10:15:30Z"),
                    stored.storedAt());
        }
    }

    @Test
    @DisplayName("download: GET /files/{id}, имя из Content-Disposition")
    void downloadReadsNameAndBytes() throws Exception {
        AtomicReference<String> path = new AtomicReference<>();
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            path.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI().getPath());
            exchange.getResponseHeaders().set("Content-Disposition",
                    "attachment; filename=\"hw.zip\"");
            FakeHttpService.respond(exchange, OK,
                    "application/octet-stream", utf8("bytes"));
        })) {
            Download download = storeFor(service).download(id);

            assertEquals("GET /files/" + id, path.get());
            assertEquals("hw.zip", download.fileName());
            assertArrayEquals(utf8("bytes"), download.content());
        }
    }

    @Test
    @DisplayName("download: пустой файл (200 без тела) скачивается")
    void downloadEmptyFile() {
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, OK,
                        "application/octet-stream", new byte[0]))) {
            Download download = storeFor(service).download(id);

            assertEquals(0, download.content().length);
            assertEquals("file", download.fileName());
        }
    }

    @Test
    @DisplayName("delete: DELETE /files/{id}")
    void deleteSendsDelete() {
        AtomicReference<String> path = new AtomicReference<>();
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            path.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI().getPath());
            FakeHttpService.respond(exchange, NO_CONTENT, JSON, new byte[0]);
        })) {
            storeFor(service).delete(id);

            assertEquals("DELETE /files/" + id, path.get());
        }
    }

    @Test
    @DisplayName("404 с описанием → DownstreamRejectedException с тем же текстом")
    void notFoundIsRejection() {
        String problem = "{\"status\":404,\"detail\":\"Файл не найден\"}";
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, NOT_FOUND, PROBLEM,
                        utf8(problem)))) {
            DownstreamRejectedException e = assertThrows(
                    DownstreamRejectedException.class,
                    () -> storeFor(service).download(id));

            assertEquals("store", e.getService());
            assertEquals(NOT_FOUND, e.getStatus());
            assertEquals("Файл не найден", e.getDetail());
        }
    }

    @Test
    @DisplayName("500 → ServiceFailedException; без JSON описание — заглушка")
    void serverErrorIsFailure() {
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, SERVER_ERROR, "text/plain",
                        utf8("oops")))) {
            ServiceFailedException e = assertThrows(
                    ServiceFailedException.class,
                    () -> storeFor(service).download(id));

            assertEquals("store", e.getService());
            assertEquals(SERVER_ERROR, e.getStatus());
            assertTrue(e.getMessage().contains("без описания"));
        }
    }

    @Test
    @DisplayName("Store выключен → ServiceUnavailableException")
    void storeIsDown() {
        String deadUrl;
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, OK, JSON, new byte[0]))) {
            deadUrl = service.url();
        }
        HttpFileStore store = new HttpFileStore(
                FakeHttpService.client(deadUrl, TIMEOUT));

        ServiceUnavailableException e = assertThrows(
                ServiceUnavailableException.class,
                () -> store.save("hw.zip", utf8("x")));

        assertEquals("store", e.getService());
    }

    @Test
    @DisplayName("Store завис → по таймауту ServiceUnavailableException")
    void storeHangs() {
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        })) {
            assertThrows(ServiceUnavailableException.class,
                    () -> storeFor(service).download(id));
        }
    }

    @Test
    @DisplayName("успех без тела там, где нужен JSON → ServiceFailedException")
    void emptyJsonBody() {
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, CREATED, JSON,
                        new byte[0]))) {
            assertThrows(ServiceFailedException.class,
                    () -> storeFor(service).save("hw.zip", utf8("x")));
        }
    }
}
