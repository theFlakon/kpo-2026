package config;

import adapter.in.web.ApiExceptionHandler;
import adapter.in.web.ProxyController;
import adapter.out.http.HttpForwarder;
import application.RoutingService;
import domain.route.Route;
import domain.route.Routes;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Конфигурация Gateway: таблица маршрутов и пересылка.
 *
 * <p>Адреса сервисов — свойства {@code orders.url} и {@code payments.url}
 * (переменные окружения {@code ORDERS_URL} и {@code PAYMENTS_URL}).
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public final class AppConfig {

    /** Сколько ждать соединения с сервисом. */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);

    /** Сколько ждать ответа сервиса: все его сценарии синхронные и быстрые. */
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

    /**
     * Таблица маршрутов.
     *
     * @param ordersUrl   адрес Orders
     * @param paymentsUrl адрес Payments
     * @return маршруты
     */
    @Bean
    public Routes routes(@Value("${orders.url}") String ordersUrl,
                         @Value("${payments.url}") String paymentsUrl) {
        return new Routes(List.of(
                new Route("/orders", "orders", ordersUrl),
                new Route("/accounts", "payments", paymentsUrl)));
    }

    /**
     * Маршрутизация.
     *
     * @param routes таблица маршрутов
     * @return сервис маршрутизации
     */
    @Bean
    public RoutingService routingService(Routes routes) {
        return new RoutingService(routes, new HttpForwarder(restClient()));
    }

    /**
     * Входной адаптер.
     *
     * @param routing маршрутизация
     * @return контроллер
     */
    @Bean
    public ProxyController proxyController(RoutingService routing) {
        return new ProxyController(routing);
    }

    /**
     * Собственные ошибки Gateway.
     *
     * @return обработчик
     */
    @Bean
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }

    /**
     * HTTP-клиент с таймаутами: зависший сервис не подвесит Gateway.
     *
     * @return клиент
     */
    private static RestClient restClient() {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder().requestFactory(factory).build();
    }
}
