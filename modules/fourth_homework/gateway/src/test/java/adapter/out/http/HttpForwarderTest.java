package adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import application.ProxyRequest;
import application.ProxyResponse;
import application.UpstreamUnavailableException;
import domain.route.Route;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import support.FakeHttpService;

@DisplayName("HttpForwarder — пересылка на настоящий HTTP-сервер")
class HttpForwarderTest {

    private static final Duration TIMEOUT = Duration.ofMillis(300);

    private final HttpForwarder forwarder =
            new HttpForwarder(FakeHttpService.client(TIMEOUT));

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("метод, путь, запрос, заголовки и тело доходят до сервиса")
    void forwardsEverything() {
        AtomicReference<String> seen = new AtomicReference<>();
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            seen.set(exchange.getRequestMethod() + " "
                    + exchange.getRequestURI() + " "
                    + exchange.getRequestHeaders().getFirst("X-User-Id") + " "
                    + new String(exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8));
            exchange.getResponseHeaders().set("Location", "/orders/1");
            FakeHttpService.respond(exchange, 201, "application/json",
                    utf8("{\"id\":1}"));
        })) {
            ProxyResponse response = forwarder.forward(
                    new Route("/orders", "orders", service.url()),
                    new ProxyRequest("POST", "/orders", "a=1",
                            Map.of("X-User-Id", "anna",
                                    "Content-Type", "application/json"),
                            utf8("{\"amount\":5}")));

            assertEquals("POST /orders?a=1 anna {\"amount\":5}", seen.get());
            assertEquals(201, response.status());
            assertEquals("/orders/1", response.headers().get("Location"));
            assertEquals("application/json",
                    response.headers().get("Content-Type"));
            assertArrayEquals(utf8("{\"id\":1}"), response.body());
        }
    }

    @Test
    @DisplayName("ошибка сервиса возвращается как есть")
    void errorIsPassedThrough() {
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, 404,
                        "application/problem+json", utf8("{\"status\":404}")))) {
            ProxyResponse response = forwarder.forward(
                    new Route("/accounts", "payments", service.url()),
                    new ProxyRequest("GET", "/accounts/balance", null,
                            Map.of(), new byte[0]));

            assertEquals(404, response.status());
            assertArrayEquals(utf8("{\"status\":404}"), response.body());
        }
    }

    @Test
    @DisplayName("сервис выключен → UpstreamUnavailableException с названием")
    void serviceIsDown() {
        String deadUrl;
        try (FakeHttpService service = FakeHttpService.start(exchange ->
                FakeHttpService.respond(exchange, 200, "text/plain",
                        new byte[0]))) {
            deadUrl = service.url();
        }

        UpstreamUnavailableException e = assertThrows(
                UpstreamUnavailableException.class,
                () -> forwarder.forward(new Route("/orders", "orders", deadUrl),
                        new ProxyRequest("GET", "/orders", null, Map.of(),
                                new byte[0])));

        assertEquals("orders", e.getService());
    }

    @Test
    @DisplayName("сервис завис → по таймауту UpstreamUnavailableException")
    void serviceHangs() {
        try (FakeHttpService service = FakeHttpService.start(exchange -> {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        })) {
            assertThrows(UpstreamUnavailableException.class,
                    () -> forwarder.forward(
                            new Route("/orders", "orders", service.url()),
                            new ProxyRequest("GET", "/orders", null, Map.of(),
                                    new byte[0])));
        }
    }
}
