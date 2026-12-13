package adapter.out.rabbit;

import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;

/**
 * Очереди системы — одинаковые в Orders и Payments.
 *
 * <p>Обе стороны объявляют обе очереди (объявление идемпотентно), поэтому
 * не важно, какой сервис стартует первым: сообщение не потеряется из-за
 * того, что очереди ещё нет. Параметры должны совпадать в обоих сервисах,
 * иначе RabbitMQ откажет в объявлении. Очереди долговечные (durable),
 * сообщения сохраняются на диск. У каждой очереди есть очередь «мёртвых
 * писем» с суффиксом {@code .dlq} для сообщений, которые не удалось
 * разобрать.
 */
public final class Queues {

    /** Запросы на оплату: Orders → Payments. */
    public static final String PAYMENT_REQUESTS = "payment.requests";

    /** Итоги оплаты: Payments → Orders. */
    public static final String PAYMENT_RESULTS = "payment.results";

    /** Суффикс очереди «мёртвых писем». */
    private static final String DEAD_LETTERS = ".dlq";

    /**
     * Закрытый конструктор: класс содержит только статические члены.
     */
    private Queues() {
    }

    /**
     * Все очереди для объявления в брокере.
     *
     * @return очереди и их DLQ
     */
    public static Declarables declarables() {
        return new Declarables(queue(PAYMENT_REQUESTS),
                deadLetters(PAYMENT_REQUESTS), queue(PAYMENT_RESULTS),
                deadLetters(PAYMENT_RESULTS));
    }

    /**
     * Рабочая очередь: отклонённые сообщения уходят в её DLQ.
     *
     * @param name имя очереди
     * @return очередь
     */
    private static Queue queue(String name) {
        return QueueBuilder.durable(name)
                .deadLetterExchange("")
                .deadLetterRoutingKey(name + DEAD_LETTERS)
                .build();
    }

    /**
     * Очередь «мёртвых писем».
     *
     * @param name имя рабочей очереди
     * @return очередь
     */
    private static Queue deadLetters(String name) {
        return QueueBuilder.durable(name + DEAD_LETTERS).build();
    }
}
