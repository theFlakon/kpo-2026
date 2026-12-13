package application;

import domain.exception.InvalidValueException;
import domain.exception.UnknownOrderException;
import domain.order.Order;
import domain.order.OrderId;
import domain.order.OrderRepository;
import domain.shared.Money;
import domain.shared.UserId;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Сценарии заказов.
 *
 * <p>Создание заказа — Transactional Outbox, часть 1: заказ и запрос
 * на оплату записываются <b>одной</b> транзакцией. Не бывает ни заказа
 * без запроса на оплату (завис бы в NEW), ни запроса без заказа.
 * Отправку в брокер делает {@link OutboxRelay}.
 *
 * <p>Итог оплаты применяется идемпотентно: статус меняется только
 * из NEW, повтор события ничего не меняет. Поэтому для входящих событий
 * inbox не нужен — как и сказано в схеме задания.
 */
@Slf4j
@RequiredArgsConstructor
public final class OrderService {

    /** Заказы. */
    @NonNull
    private final OrderRepository orders;

    /** Запросы на оплату. */
    @NonNull
    private final Outbox outbox;

    /** Транзакции хранилища. */
    @NonNull
    private final Transactions transactions;

    /** Часы. */
    @NonNull
    private final Clock clock;

    /**
     * Создаёт заказ и запрос на его оплату.
     *
     * @param userId      покупатель
     * @param amount      сумма
     * @param description описание
     * @return заказ в статусе NEW
     */
    public Order create(String userId, BigDecimal amount, String description) {
        Order order = Order.create(new UserId(userId), Money.positive(amount),
                description, clock.instant());
        PaymentRequested request = new PaymentRequested(UUID.randomUUID(),
                order.id().value(), order.userId().value(),
                order.amount().amount());
        transactions.run(() -> {
            orders.add(order);
            outbox.add(request);
        });
        return order;
    }

    /**
     * Заказы пользователя.
     *
     * @param userId пользователь
     * @return заказы, новые первыми
     */
    public List<Order> orders(String userId) {
        return orders.byUser(new UserId(userId));
    }

    /**
     * Заказ пользователя.
     *
     * @param userId  пользователь
     * @param orderId заказ
     * @return заказ
     * @throws UnknownOrderException если заказа нет или он чужой
     */
    public Order order(String userId, UUID orderId) {
        UserId user = new UserId(userId);
        return orders.find(new OrderId(orderId))
                .filter(order -> order.userId().equals(user))
                .orElseThrow(() -> new UnknownOrderException(
                        "Заказ " + orderId + " не найден"));
    }

    /**
     * Применяет итог оплаты.
     *
     * @param result событие от Payments
     * @return {@code true}, если статус заказа изменился
     * @throws InvalidValueException если в событии нет заказа
     */
    public boolean applyPaymentResult(PaymentResult result) {
        if (result.orderId() == null) {
            throw new InvalidValueException("В событии нет orderId");
        }
        Optional<Order> found = orders.find(new OrderId(result.orderId()));
        if (found.isEmpty()) {
            log.warn("Итог оплаты для неизвестного заказа {}", result.orderId());
            return false;
        }
        Order order = found.get();
        if (!order.isNew()) {
            log.info("Повтор итога оплаты заказа {}: уже {}", order.id(),
                    order.status());
            return false;
        }
        Order completed = result.success() ? order.finish(clock.instant())
                : order.cancel(result.reason(), clock.instant());
        return orders.completeIfNew(completed);
    }
}
