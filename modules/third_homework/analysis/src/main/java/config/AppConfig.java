package config;

import adapter.in.web.AnalysisController;
import adapter.in.web.ApiExceptionHandler;
import adapter.out.persistence.InMemoryReportRepository;
import adapter.out.store.ArchiveDescriber;
import adapter.out.store.StoreProjectReader;
import application.AnalysisService;
import application.ProjectReader;
import domain.build.BuildAnalyzer;
import domain.build.BuildRule;
import domain.build.BuildScriptRule;
import domain.build.NotEmptyRule;
import domain.build.ReadableArchiveRule;
import domain.build.SourcesRule;
import domain.report.ReportRepository;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Конфигурация сервиса: весь граф зависимостей в одном месте.
 *
 * <p>Классы приложения не помечены аннотациями Spring (кроме веб-адаптера,
 * который по своей природе привязан к Spring MVC): бины объявлены здесь
 * явно. Адрес Store берётся из свойства {@code store.url}
 * (переменная окружения {@code STORE_URL}).
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public final class AppConfig {

    /** Сколько ждать установления соединения со Store. */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(2);

    /** Сколько ждать ответа Store. */
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

    /** Наибольшее число файлов в проверяемом архиве. */
    private static final int MAX_ENTRIES = 10_000;

    /** Наибольший распакованный объём архива: 200 МБ. */
    private static final long MAX_UNPACKED_BYTES = 200L * 1024 * 1024;

    /**
     * Системные часы — источник времени сдачи и проверки.
     *
     * @return часы в часовом поясе системы
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /**
     * Хранилище отчётов в памяти.
     *
     * @return единственное хранилище отчётов
     */
    @Bean
    public ReportRepository reportRepository() {
        return new InMemoryReportRepository();
    }

    /**
     * Доменный сервис проверки с набором правил.
     *
     * @return анализатор
     */
    @Bean
    public BuildAnalyzer buildAnalyzer() {
        return new BuildAnalyzer(buildRules());
    }

    /**
     * Разбор архивов с ограничениями.
     *
     * @return описатель архивов
     */
    @Bean
    public ArchiveDescriber archiveDescriber() {
        return new ArchiveDescriber(MAX_ENTRIES, MAX_UNPACKED_BYTES);
    }

    /**
     * Получение файла из Store по HTTP.
     *
     * @param storeUrl адрес Store
     * @param archives разбор архивов
     * @return читатель проектов
     */
    @Bean
    public ProjectReader projectReader(@Value("${store.url}") String storeUrl,
                                       ArchiveDescriber archives) {
        return new StoreProjectReader(restClient(storeUrl), archives);
    }

    /**
     * Сценарии анализа.
     *
     * @param reports  хранилище отчётов
     * @param projects получение присланной работы
     * @param analyzer набор правил
     * @param clock    источник времени
     * @return сервис анализа
     */
    @Bean
    public AnalysisService analysisService(ReportRepository reports,
                                           ProjectReader projects,
                                           BuildAnalyzer analyzer,
                                           Clock clock) {
        return new AnalysisService(reports, projects, analyzer, clock);
    }

    /**
     * Входной веб-адаптер.
     *
     * @param analysis сценарии анализа
     * @return контроллер
     */
    @Bean
    public AnalysisController analysisController(AnalysisService analysis) {
        return new AnalysisController(analysis);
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
     * Правила проверки в порядке показа в отчёте.
     *
     * <p>Новая проверка — новый класс, реализующий {@link BuildRule}, и
     * строка здесь; анализатор, сценарии и API не меняются.
     *
     * @return правила
     */
    static List<BuildRule> buildRules() {
        return List.of(new NotEmptyRule(), new ReadableArchiveRule(),
                new SourcesRule(), new BuildScriptRule());
    }

    /**
     * HTTP-клиент с адресом и таймаутами: зависший Store не должен
     * подвесить Analysis навсегда.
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
