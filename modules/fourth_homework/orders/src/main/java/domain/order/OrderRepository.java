package domain.order;

import domain.shared.UserId;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище заказов.
 */
public interface OrderRepository {

    /**
     * Сохраняет новый заказ.
     *
     * @param order заказ
     */
    void add(Order order);

    /**
     * Ищет заказ.
     *
     * @param id идентификатор
     * @return заказ, если есть
     */
    Optional<Order> find(OrderId id);

    /**
     * Заказы пользователя, новые первыми.
     *
     * @param userId пользователь
     * @return заказы
     */
    List<Order> byUser(UserId userId);

    /**
     * Записывает итог оплаты, только если заказ ещё в статусе NEW.
     *
     * <p>Проверка и запись — одна атомарная инструкция, поэтому два
     * одинаковых события, обработанные одновременно, не изменят заказ
     * дважды.
     *
     * @param completed заказ с итоговым статусом
     * @return {@code false}, если итог уже был записан
     */
    boolean completeIfNew(Order completed);
}
