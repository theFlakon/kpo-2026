package support;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Настоящий HTTP-сервер на свободном порту — подменяет соседний сервис.
 *
 * <p>Так проверяется именно сетевой адаптер: URL, коды ответов,
 * недоступность и таймаут, — а не его пересказ заглушкой.
 */
public final class FakeHttpService implements AutoCloseable {

    /** Запущенный сервер. */
    private final HttpServer server;

    private FakeHttpService(HttpServer server) {
        this.server = server;
    }

    /**
     * Запускает сервер с одним обработчиком на все пути.
     *
     * @param handler обработчик запросов
     * @return запущенный сервер
     */
    public static FakeHttpService start(HttpHandler handler) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(
                    InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", handler);
            server.start();
            return new FakeHttpService(server);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Отвечает на запрос.
     *
     * @param exchange    обмен
     * @param status      код ответа
     * @param contentType тип содержимого
     * @param body        тело, возможно пустое
     * @throws IOException если запись не удалась
     */
    public static void respond(HttpExchange exchange, int status,
                               String contentType, byte[] body)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, body.length == 0 ? -1
                : body.length);
        if (body.length > 0) {
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
        exchange.close();
    }

    /**
     * Адрес сервера.
     *
     * @return базовый URL
     */
    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    /**
     * Клиент к этому серверу с заданным таймаутом чтения.
     *
     * @param readTimeout таймаут ожидания ответа
     * @return клиент
     */
    public RestClient client(Duration readTimeout) {
        return client(url(), readTimeout);
    }

    /**
     * Клиент к произвольному адресу с заданным таймаутом чтения.
     *
     * @param baseUrl     базовый URL
     * @param readTimeout таймаут ожидания ответа
     * @return клиент
     */
    public static RestClient client(String baseUrl, Duration readTimeout) {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(readTimeout);
        return RestClient.builder().baseUrl(baseUrl)
                .requestFactory(factory).build();
    }

    /**
     * Останавливает сервер.
     */
    @Override
    public void close() {
        server.stop(0);
    }
}
