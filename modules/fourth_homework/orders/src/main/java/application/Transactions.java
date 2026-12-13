package application;

import java.util.function.Supplier;

/**
 * Транзакция хранилища: всё внутри либо сохраняется вместе, либо
 * не сохраняется вовсе.
 *
 * <p>На этом держатся Transactional Inbox и Outbox: изменение данных
 * и запись сообщения фиксируются одной транзакцией.
 */
public interface Transactions {

    /**
     * Выполняет работу в транзакции. Исключение откатывает её.
     *
     * @param work работа
     * @param <T>  тип результата
     * @return результат работы
     */
    <T> T inTransaction(Supplier<T> work);

    /**
     * Выполняет работу без результата в транзакции.
     *
     * @param work работа
     */
    default void run(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }
}
