package app;

import config.AppConfig;
import org.springframework.boot.SpringApplication;

/**
 * Точка входа API Gateway: единая точка входа, только маршрутизация запросов.
 *
 * <p>Поднимает Spring Boot с единственной конфигурацией {@link AppConfig}:
 * сканирования компонентов нет, граф зависимостей описан явно.
 */
public final class Main {

    /**
     * Закрытый конструктор: класс содержит только точку входа.
     */
    private Main() {
    }

    /**
     * Запускает сервис.
     *
     * @param args аргументы командной строки, передаются Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(AppConfig.class, args);
    }
}
