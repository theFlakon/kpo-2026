package adapter.out.http;

import application.Forwarder;
import application.ProxyRequest;
import application.ProxyResponse;
import application.UpstreamUnavailableException;
import domain.route.Route;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Пересылка через {@link RestClient} с таймаутами.
 *
 * <p>Ответ сервиса возвращается с любым кодом — RestClient не превращает
 * 4xx и 5xx в исключения в режиме {@code exchange}. Исключение только одно:
 * сервис не ответил вовсе.
 */
@RequiredArgsConstructor
public final class HttpForwarder implements Forwarder {

    /** Заголовки ответа, которые возвращаются клиенту. */
    private static final List<String> RETURNED = List.of(
            HttpHeaders.CONTENT_TYPE, HttpHeaders.LOCATION);

    /** HTTP-клиент с таймаутами. */
    @NonNull
    private final RestClient client;

    /**
     * {@inheritDoc}
     */
    @Override
    public ProxyResponse forward(Route route, ProxyRequest request) {
        RestClient.RequestBodySpec spec = client
                .method(HttpMethod.valueOf(request.method()))
                .uri(route.target(request.path(), request.query()))
                .headers(headers -> request.headers().forEach(headers::set));
        if (request.body().length > 0) {
            spec = spec.body(request.body());
        }
        try {
            return spec.exchange((req, response) -> new ProxyResponse(
                    response.getStatusCode().value(),
                    returned(response.getHeaders()),
                    response.getBody().readAllBytes()));
        } catch (ResourceAccessException e) {
            throw new UpstreamUnavailableException(route.service(), e);
        }
    }

    /**
     * Заголовки ответа для клиента.
     *
     * @param headers заголовки ответа сервиса
     * @return выбранные заголовки
     */
    private static Map<String, String> returned(HttpHeaders headers) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String name : RETURNED) {
            String value = headers.getFirst(name);
            if (value != null) {
                result.put(name, value);
            }
        }
        return result;
    }
}
