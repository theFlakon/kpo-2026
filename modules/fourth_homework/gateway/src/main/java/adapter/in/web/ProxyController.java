package adapter.in.web;

import application.ProxyRequest;
import application.ProxyResponse;
import application.RoutingService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Принимает запрос клиента и пересылает его в нужный сервис.
 *
 * <p>Пересылаются метод, путь, строка запроса, тело и заголовки
 * {@code Content-Type}, {@code Accept} и {@code X-User-Id}.
 */
@RestController
@RequiredArgsConstructor
public final class ProxyController {

    /** Заголовок с пользователем: его выставляет инфраструктура компании. */
    public static final String USER_ID = "X-User-Id";

    /** Заголовки запроса, которые уходят в сервис. */
    private static final List<String> FORWARDED = List.of(
            HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT, USER_ID);

    /** Маршрутизация. */
    @NonNull
    private final RoutingService routing;

    /**
     * Пересылает запрос.
     *
     * @param request запрос клиента
     * @param body    тело или {@code null}
     * @return ответ сервиса как есть
     */
    @RequestMapping({"/accounts/**", "/orders/**"})
    public ResponseEntity<byte[]> proxy(HttpServletRequest request,
                                        @RequestBody(required = false)
                                        byte[] body) {
        Map<String, String> headers = new LinkedHashMap<>();
        for (String name : FORWARDED) {
            String value = request.getHeader(name);
            if (value != null) {
                headers.put(name, value);
            }
        }
        ProxyResponse response = routing.forward(new ProxyRequest(
                request.getMethod(), request.getRequestURI(),
                request.getQueryString(), headers,
                body == null ? new byte[0] : body));
        ResponseEntity.BodyBuilder reply =
                ResponseEntity.status(response.status());
        response.headers().forEach((name, value) -> reply.header(name, value));
        return reply.body(response.body());
    }
}
