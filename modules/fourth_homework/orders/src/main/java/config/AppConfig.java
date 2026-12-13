package config;

import adapter.in.rabbit.PaymentResultListener;
import adapter.in.scheduling.BackgroundJobs;
import adapter.in.web.ApiExceptionHandler;
import adapter.in.web.OrderController;
import adapter.out.jdbc.JdbcOrders;
import adapter.out.jdbc.JdbcOutbox;
import adapter.out.jdbc.SpringTransactions;
import adapter.out.rabbit.Queues;
import adapter.out.rabbit.RabbitPublisher;
import application.OrderService;
import application.OutboxRelay;
import java.time.Clock;
import javax.sql.DataSource;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/**
 * Конфигурация Orders: весь граф зависимостей в одном месте.
 *
 * <p>Классы приложения не помечены аннотациями Spring: бины объявлены
 * здесь явно. Автоконфигурация Spring Boot даёт только инфраструктуру:
 * {@code DataSource}, менеджер транзакций, {@code RabbitTemplate},
 * веб-сервер. Адреса базы и брокера — свойства {@code spring.datasource.*}
 * и {@code spring.rabbitmq.*} (в Docker — переменные окружения).
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
@EnableScheduling
public final class AppConfig {

    /**
     * Часы приложения.
     *
     * @return системные часы в UTC
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * JSON для сообщений: тот же формат, что в REST API.
     *
     * @return преобразователь JSON
     */
    @Bean
    public JsonMapper messageJson() {
        return JsonMapper.builder().build();
    }

    /**
     * Доступ к базе.
     *
     * @param dataSource пул соединений
     * @return клиент JDBC
     */
    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

    /**
     * Очереди RabbitMQ: объявляются при первом подключении.
     *
     * @return очереди
     */
    @Bean
    public Declarables queues() {
        return Queues.declarables();
    }

    /**
     * Transactional Outbox: запросы на оплату для Payments.
     *
     * @param jdbc  доступ к базе
     * @param json  JSON для событий
     * @param clock часы
     * @return outbox
     */
    @Bean
    public JdbcOutbox outbox(JdbcClient jdbc, JsonMapper json, Clock clock) {
        return new JdbcOutbox(jdbc, json, clock);
    }

    /**
     * Сценарии заказов.
     *
     * @param jdbc               доступ к базе
     * @param outbox             outbox
     * @param transactionManager менеджер транзакций
     * @param clock              часы
     * @return сервис заказов
     */
    @Bean
    public OrderService orderService(JdbcClient jdbc, JdbcOutbox outbox,
                                     PlatformTransactionManager
                                             transactionManager,
                                     Clock clock) {
        return new OrderService(new JdbcOrders(jdbc), outbox,
                new SpringTransactions(
                        new TransactionTemplate(transactionManager)),
                clock);
    }

    /**
     * Отправка outbox в очередь {@code payment.requests}.
     *
     * @param outbox outbox
     * @param rabbit клиент RabbitMQ
     * @param clock  часы
     * @return ретранслятор
     */
    @Bean
    public OutboxRelay outboxRelay(JdbcOutbox outbox, RabbitTemplate rabbit,
                                   Clock clock) {
        return new OutboxRelay(outbox,
                new RabbitPublisher(rabbit, Queues.PAYMENT_REQUESTS), clock);
    }

    /**
     * Фоновая отправка outbox.
     *
     * @param relay ретранслятор
     * @return задачи
     */
    @Bean
    public BackgroundJobs backgroundJobs(OutboxRelay relay) {
        return new BackgroundJobs(relay);
    }

    /**
     * Потребитель итогов оплаты.
     *
     * @param orders сервис заказов
     * @param json   разбор JSON
     * @return слушатель очереди
     */
    @Bean
    public PaymentResultListener paymentResultListener(OrderService orders,
                                                       JsonMapper json) {
        return new PaymentResultListener(orders, json);
    }

    /**
     * REST API заказов.
     *
     * @param orders сервис заказов
     * @return контроллер
     */
    @Bean
    public OrderController orderController(OrderService orders) {
        return new OrderController(orders);
    }

    /**
     * Перевод исключений в ответы.
     *
     * @return обработчик
     */
    @Bean
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }
}
