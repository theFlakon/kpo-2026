package domain.route;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Routes — какой сервис отвечает за путь")
class RoutesTest {

    private final Routes routes = new Routes(List.of(
            new Route("/orders", "orders", "http://orders:8081/"),
            new Route("/accounts", "payments", "http://payments:8082")));

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
        "/orders,              orders",
        "/orders/123,          orders",
        "/accounts/top-up,     payments",
        "/accounts,            payments"
    })
    @DisplayName("путь и всё под ним принадлежат сервису")
    void findsService(String path, String service) {
        assertEquals(service, routes.find(path).orElseThrow().service());
    }

    @ParameterizedTest(name = "{0} — ничей")
    @CsvSource({"/ordersX", "/", "/account", "/admin/orders"})
    @DisplayName("похожие пути не подходят")
    void unknownPath(String path) {
        assertTrue(routes.find(path).isEmpty());
    }

    @Test
    @DisplayName("адрес в сервисе: путь и строка запроса сохраняются")
    void target() {
        Route orders = routes.find("/orders").orElseThrow();

        assertEquals(URI.create("http://orders:8081/orders/1?x=%20y"),
                orders.target("/orders/1", "x=%20y"));
        assertEquals(URI.create("http://orders:8081/orders"),
                orders.target("/orders", null));
    }
}
