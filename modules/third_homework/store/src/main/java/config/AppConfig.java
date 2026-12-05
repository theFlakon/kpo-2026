package config;

import adapter.in.web.ApiExceptionHandler;
import adapter.in.web.StoreController;
import adapter.out.filesystem.FileSystemArtifactRepository;
import application.StorageService;
import domain.artifact.ArtifactRepository;
import java.nio.file.Path;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация сервиса: весь граф зависимостей в одном месте.
 *
 * <p>Классы приложения не помечены аннотациями Spring (кроме веб-адаптера,
 * который по своей природе привязан к Spring MVC): бины объявлены здесь
 * явно, поэтому домен и сценарии не зависят от фреймворка, а граф виден
 * целиком. Каталог хранилища берётся из свойства {@code store.dir}
 * (переменная окружения {@code STORE_DIR}).
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public final class AppConfig {

    /**
     * Системные часы — источник времени сохранения.
     *
     * @return часы в часовом поясе системы
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /**
     * Хранилище файлов в каталоге файловой системы.
     *
     * @param directory каталог хранилища
     * @return хранилище артефактов
     */
    @Bean
    public ArtifactRepository artifactRepository(
            @Value("${store.dir}") String directory) {
        return new FileSystemArtifactRepository(Path.of(directory));
    }

    /**
     * Сценарии хранения.
     *
     * @param artifacts хранилище артефактов
     * @param clock     источник времени
     * @return сервис хранения
     */
    @Bean
    public StorageService storageService(ArtifactRepository artifacts,
                                         Clock clock) {
        return new StorageService(artifacts, clock);
    }

    /**
     * Входной веб-адаптер.
     *
     * @param storage сценарии хранения
     * @return контроллер
     */
    @Bean
    public StoreController storeController(StorageService storage) {
        return new StoreController(storage);
    }

    /**
     * Перевод исключений в ответы с понятным описанием ошибки.
     *
     * @return обработчик исключений
     */
    @Bean
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }
}
