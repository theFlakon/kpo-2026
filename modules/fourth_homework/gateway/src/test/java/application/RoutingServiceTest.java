package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import domain.route.Route;
import domain.route.Routes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RoutingService — пересылка по таблице маршрутов")
class RoutingServiceTest {

    private final List<String> forwarded = new ArrayList<>();

    private final ProxyResponse reply = new ProxyResponse(418, Map.of(),
            new byte[0]);

    private final RoutingService routing = new RoutingService(
            new Routes(List.of(new Route("/orders", "orders", "http://o"))),
            (route, request) -> {
                forwarded.add(route.service() + " " + request.path());
                return reply;
            });

    private static ProxyRequest get(String path) {
        return new ProxyRequest("GET", path, null, Map.of(), new byte[0]);
    }

    @Test
    @DisplayName("ответ сервиса возвращается как есть, с любым кодом")
    void forwardsToService() {
        assertSame(reply, routing.forward(get("/orders/1")));
        assertEquals(List.of("orders /orders/1"), forwarded);
    }

    @Test
    @DisplayName("ничей путь — UnknownRouteException, сервисы не вызываются")
    void unknownRoute() {
        assertThrows(UnknownRouteException.class,
                () -> routing.forward(get("/admin")));
        assertEquals(List.of(), forwarded);
    }
}
