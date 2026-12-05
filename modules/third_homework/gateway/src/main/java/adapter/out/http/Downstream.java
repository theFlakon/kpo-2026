package adapter.out.http;

import application.DownstreamRejectedException;
import application.ServiceFailedException;
import application.ServiceUnavailableException;
import java.io.IOException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Вызов соседнего сервиса с единым переводом сбоев в исключения Gateway.
 *
 * <p>Правила перевода одни для всех вызовов:
 * <ul>
 *   <li>нет соединения, неизвестный хост, таймаут — {@link
 *       ServiceUnavailableException} (клиенту 503);</li>
 *   <li>ответ 5xx или непонятный ответ — {@link ServiceFailedException}
 *       (клиенту 502);</li>
 *   <li>ответ 4xx — {@link DownstreamRejectedException}: тот же код и то
 *       же описание уходят клиенту.</li>
 * </ul>
 */
@RequiredArgsConstructor
final class Downstream {

    /** Описание ошибки, если сервис не прислал своего. */
    private static final String NO_DETAIL = "без описания";

    /** Название сервиса для сообщений. */
    @NonNull
    private final String service;

    /** HTTP-клиент с адресом сервиса и таймаутами. */
    @NonNull
    private final RestClient client;

    /**
     * Клиент для построения запроса.
     *
     * @return HTTP-клиент
     */
    RestClient client() {
        return client;
    }

    /**
     * GET-запрос с JSON-ответом.
     *
     * @param type      тип ответа
     * @param uri       шаблон пути
     * @param variables значения шаблона
     * @param <T>       тип ответа
     * @return ответ
     */
    <T> T get(Class<T> type, String uri, Object... variables) {
        return call(client.get().uri(uri, variables),
                (request, response) -> bodyOf(response, type));
    }

    /**
     * POST-запрос с телом и JSON-ответом.
     *
     * @param type        тип ответа
     * @param uri         путь
     * @param contentType тип тела запроса
     * @param body        тело запроса
     * @param <T>         тип ответа
     * @return ответ
     */
    <T> T post(Class<T> type, String uri, MediaType contentType, Object body) {
        return call(client.post().uri(uri).contentType(contentType)
                        .body(body),
                (request, response) -> bodyOf(response, type));
    }

    /**
     * DELETE-запрос без ответа.
     *
     * @param uri       шаблон пути
     * @param variables значения шаблона
     */
    void delete(String uri, Object... variables) {
        call(client.delete().uri(uri, variables), (request, response) -> null);
    }

    /**
     * Выполняет запрос и переводит сбои в исключения Gateway.
     *
     * @param spec      готовый запрос
     * @param onSuccess разбор успешного ответа
     * @param <T>       тип результата
     * @return результат разбора
     */
    <T> T call(RestClient.RequestHeadersSpec<?> spec,
               RestClient.RequestHeadersSpec.ExchangeFunction<T> onSuccess) {
        try {
            return spec.exchange((request, response) -> {
                if (response.getStatusCode().isError()) {
                    throw failure(response);
                }
                return onSuccess.exchange(request, response);
            });
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException(service, e);
        } catch (RestClientException e) {
            throw new ServiceFailedException(service,
                    HttpStatus.BAD_GATEWAY.value(),
                    "ответ не удалось разобрать");
        }
    }

    /**
     * Читает тело успешного ответа.
     *
     * @param response ответ
     * @param type     тип тела
     * @param <T>      тип тела
     * @return тело
     * @throws IOException если чтение не удалось
     */
    private <T> T bodyOf(
            RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse
                    response, Class<T> type) throws IOException {
        T body = response.bodyTo(type);
        if (body == null) {
            throw new ServiceFailedException(service,
                    HttpStatus.BAD_GATEWAY.value(), "пустой ответ");
        }
        return body;
    }

    /**
     * Строит исключение по ответу с ошибкой.
     *
     * @param response ответ с кодом 4xx или 5xx
     * @return исключение для броска
     * @throws IOException если код ответа не прочитать
     */
    private RuntimeException failure(
            RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse
                    response) throws IOException {
        int status = response.getStatusCode().value();
        String detail = detailOf(response);
        if (response.getStatusCode().is5xxServerError()) {
            return new ServiceFailedException(service, status, detail);
        }
        return new DownstreamRejectedException(service, status, detail);
    }

    /**
     * Достаёт описание ошибки из ответа в формате Problem Details.
     *
     * @param response ответ с ошибкой
     * @return описание или заглушка, если тело не разобрать
     */
    private static String detailOf(
            RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse
                    response) {
        try {
            ProblemDetail problem = response.bodyTo(ProblemDetail.class);
            if (problem != null && problem.getDetail() != null) {
                return problem.getDetail();
            }
        } catch (RuntimeException e) {
            return NO_DETAIL;
        }
        return NO_DETAIL;
    }
}
