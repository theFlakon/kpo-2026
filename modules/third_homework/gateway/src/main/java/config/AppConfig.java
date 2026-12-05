package config;

import adapter.in.web.ApiExceptionHandler;
import adapter.in.web.ReportController;
import adapter.in.web.SubmissionController;
import adapter.out.http.HttpBuildAnalysis;
import adapter.out.http.HttpFileStore;
import application.BuildAnalysis;
import application.FileStore;
import application.ReportService;
import application.SubmissionService;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Конфигурация Gateway: весь граф зависимостей в одном месте.
 *
 * <p>Классы приложения не помечены аннотациями Spring (кроме веб-адаптера,
 * который по своей природе привязан к Spring MVC): бины объявлены здесь
 * явно. Адреса сервисов берутся из свойств {@code store.url} и
 * {@code analysis.url} (переменные окружения {@code STORE_URL} и
 * {@code ANALYSIS_URL}).
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public final class AppConfig {

    /** Сколько ждать установления соединения с сервисом. */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);

    /**
     * Сколько ждать ответа сервиса. Analysis сам ходит в Store, поэтому
     * его таймаут больше.
     */
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(15);

    /**
     * Store по HTTP.
     *
     * @param storeUrl адрес Store
     * @return хранилище файлов
     */
    @Bean
    public FileStore fileStore(@Value("${store.url}") String storeUrl) {
        return new HttpFileStore(restClient(storeUrl));
    }

    /**
     * Analysis по HTTP.
     *
     * @param analysisUrl адрес Analysis
     * @return анализ сборки
     */
    @Bean
    public BuildAnalysis buildAnalysis(
            @Value("${analysis.url}") String analysisUrl) {
        return new HttpBuildAnalysis(restClient(analysisUrl));
    }

    /**
     * Сценарии сдачи.
     *
     * @param files    хранилище файлов
     * @param analysis анализ сборки
     * @return сервис сдачи
     */
    @Bean
    public SubmissionService submissionService(FileStore files,
                                               BuildAnalysis analysis) {
        return new SubmissionService(files, analysis);
    }

    /**
     * Сценарии чтения отчётов.
     *
     * @param analysis анализ сборки
     * @return сервис отчётов
     */
    @Bean
    public ReportService reportService(BuildAnalysis analysis) {
        return new ReportService(analysis);
    }

    /**
     * Входной адаптер сдачи.
     *
     * @param submissions сценарии сдачи
     * @return контроллер
     */
    @Bean
    public SubmissionController submissionController(
            SubmissionService submissions) {
        return new SubmissionController(submissions);
    }

    /**
     * Входной адаптер отчётов.
     *
     * @param reports сценарии чтения отчётов
     * @return контроллер
     */
    @Bean
    public ReportController reportController(ReportService reports) {
        return new ReportController(reports);
    }

    /**
     * Перевод исключений в ответы с понятным описанием.
     *
     * @return обработчик исключений
     */
    @Bean
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }

    /**
     * HTTP-клиент с адресом и таймаутами: зависший сервис не должен
     * подвесить Gateway навсегда.
     *
     * @param baseUrl адрес сервиса
     * @return клиент
     */
    private static RestClient restClient(String baseUrl) {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
        JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(READ_TIMEOUT);
        return RestClient.builder().baseUrl(baseUrl)
                .requestFactory(factory).build();
    }
}
