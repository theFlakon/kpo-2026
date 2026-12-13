package domain.route;

import java.util.List;
import java.util.Optional;

/**
 * Таблица маршрутов.
 *
 * @param routes маршруты; побеждает первый подходящий
 */
public record Routes(List<Route> routes) {

    /**
     * Копирует список: таблица неизменяема.
     */
    public Routes {
        routes = List.copyOf(routes);
    }

    /**
     * Ищет маршрут для пути.
     *
     * @param path путь запроса
     * @return маршрут, если путь кому-то принадлежит
     */
    public Optional<Route> find(String path) {
        return routes.stream().filter(route -> route.matches(path))
                .findFirst();
    }
}
