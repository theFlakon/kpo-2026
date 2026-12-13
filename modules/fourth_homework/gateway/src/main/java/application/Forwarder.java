package application;

import domain.route.Route;

/**
 * Пересылка запроса в сервис.
 */
public interface Forwarder {

    /**
     * Пересылает запрос и возвращает ответ сервиса с любым кодом.
     *
     * @param route   маршрут
     * @param request запрос
     * @return ответ сервиса
     * @throws UpstreamUnavailableException если сервис не ответил
     */
    ProxyResponse forward(Route route, ProxyRequest request);
}
