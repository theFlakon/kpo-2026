package support;

import domain.order.Order;
import domain.order.OrderId;
import domain.order.OrderRepository;
import domain.shared.UserId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Заказы в памяти; {@link #completeIfNew} атомарен, как условный UPDATE.
 */
public final class InMemoryOrders implements OrderRepository {

    /** Заказы по идентификатору. */
    private final Map<OrderId, Order> orders = new ConcurrentHashMap<>();

    /** Сколько раз статус действительно менялся. */
    public int completions;

    @Override
    public void add(Order order) {
        orders.put(order.id(), order);
    }

    @Override
    public Optional<Order> find(OrderId id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> byUser(UserId userId) {
        return orders.values().stream()
                .filter(order -> order.userId().equals(userId))
                .sorted(Comparator.comparing(Order::createdAt).reversed())
                .toList();
    }

    @Override
    public synchronized boolean completeIfNew(Order completed) {
        Order current = orders.get(completed.id());
        if (current == null || !current.isNew()) {
            return false;
        }
        orders.put(completed.id(), completed);
        completions++;
        return true;
    }
}
