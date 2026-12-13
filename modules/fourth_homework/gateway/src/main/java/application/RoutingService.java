package application;

import domain.route.Route;
import domain.route.Routes;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Маршрутизация: найти сервис по пути и переслать ему запрос.
 *
 * <p>Gateway не знает о счетах и заказах и ничего не проверяет в теле:
 * ответ сервиса — включая ошибки 4xx и 5xx — возвращается клиенту как
 * есть. Собственные ответы Gateway — только «нет такого пути» (404)
 * и «сервис не отвечает» (503).
 */
@RequiredArgsConstructor
public final class RoutingService {

    /** Таблица маршрутов. */
    @NonNull
    private final Routes routes;

    /** Пересылка. */
    @NonNull
    private final Forwarder forwarder;

    /**
     * Пересылает запрос.
     *
     * @param request запрос клиента
     * @return ответ сервиса
     */
    public ProxyResponse forward(ProxyRequest request) {
        Route route = routes.find(request.path()).orElseThrow(() ->
                new UnknownRouteException("Нет сервиса для пути "
                        + request.path()));
        return forwarder.forward(route, request);
    }
}
