package config;

import adapter.in.rabbit.PaymentRequestListener;
import adapter.in.scheduling.BackgroundJobs;
import adapter.in.web.AccountController;
import adapter.in.web.ApiExceptionHandler;
import adapter.out.jdbc.JdbcAccounts;
import adapter.out.jdbc.JdbcInbox;
import adapter.out.jdbc.JdbcOutbox;
import adapter.out.jdbc.JdbcPayments;
import adapter.out.jdbc.SpringTransactions;
import adapter.out.rabbit.Queues;
import adapter.out.rabbit.RabbitPublisher;
import application.AccountService;
import application.OutboxRelay;
import application.PaymentService;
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
 * Конфигурация Payments: весь граф зависимостей в одном месте.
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
     * Транзакции базы для сценариев.
     *
     * @param transactionManager менеджер транзакций
     * @return порт транзакций
     */
    @Bean
    public SpringTransactions transactions(
            PlatformTransactionManager transactionManager) {
        return new SpringTransactions(
                new TransactionTemplate(transactionManager));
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
     * Сценарии счёта.
     *
     * @param jdbc доступ к базе
     * @return сервис счетов
     */
    @Bean
    public AccountService accountService(JdbcClient jdbc) {
        return new AccountService(new JdbcAccounts(jdbc));
    }

    /**
     * Transactional Outbox: события для Orders.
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
     * Сценарии оплаты.
     *
     * @param jdbc         доступ к базе
     * @param accounts     сервис счетов
     * @param outbox       outbox
     * @param transactions транзакции
     * @param clock        часы
     * @return сервис оплаты
     */
    @Bean
    public PaymentService paymentService(JdbcClient jdbc,
                                         AccountService accounts,
                                         JdbcOutbox outbox,
                                         SpringTransactions transactions,
                                         Clock clock) {
        return new PaymentService(new JdbcInbox(jdbc), new JdbcPayments(jdbc),
                accounts, outbox, transactions, clock);
    }

    /**
     * Отправка outbox в очередь {@code payment.results}.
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
                new RabbitPublisher(rabbit, Queues.PAYMENT_RESULTS), clock);
    }

    /**
     * Фоновые задачи inbox и outbox.
     *
     * @param payments сервис оплаты
     * @param relay    ретранслятор outbox
     * @return задачи
     */
    @Bean
    public BackgroundJobs backgroundJobs(PaymentService payments,
                                         OutboxRelay relay) {
        return new BackgroundJobs(payments, relay);
    }

    /**
     * Потребитель запросов на оплату.
     *
     * @param payments сервис оплаты
     * @param json     разбор JSON
     * @return слушатель очереди
     */
    @Bean
    public PaymentRequestListener paymentRequestListener(
            PaymentService payments, JsonMapper json) {
        return new PaymentRequestListener(payments, json);
    }

    /**
     * REST API счёта.
     *
     * @param accounts сервис счетов
     * @return контроллер
     */
    @Bean
    public AccountController accountController(AccountService accounts) {
        return new AccountController(accounts);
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
