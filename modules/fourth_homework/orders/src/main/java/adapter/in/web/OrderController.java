package adapter.in.web;

import application.OrderService;
import domain.order.Order;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Заказы пользователя: создать, список, статус.
 *
 * <p>Создание отвечает сразу, не дожидаясь оплаты: заказ возвращается
 * в статусе NEW, итог виден позже в {@code GET /orders/{id}}.
 */
@RestController
@RequiredArgsConstructor
public final class OrderController {

    /** Заголовок с пользователем. */
    public static final String USER_ID = "X-User-Id";

    /** Сценарии заказов. */
    @NonNull
    private final OrderService orders;

    /**
     * Создаёт заказ; оплата запускается асинхронно.
     *
     * @param userId  покупатель
     * @param request сумма и описание
     * @return 201 и заказ в статусе NEW
     */
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(
            @RequestHeader(USER_ID) String userId,
            @RequestBody CreateOrderRequest request) {
        Order order = orders.create(userId, request.amount(),
                request.description());
        return ResponseEntity.created(URI.create("/orders/" + order.id()))
                .body(OrderResponse.of(order));
    }

    /**
     * Список заказов пользователя.
     *
     * @param userId пользователь
     * @return заказы, новые первыми
     */
    @GetMapping("/orders")
    public List<OrderResponse> list(@RequestHeader(USER_ID) String userId) {
        return orders.orders(userId).stream().map(OrderResponse::of).toList();
    }

    /**
     * Статус заказа.
     *
     * @param userId пользователь
     * @param id     заказ
     * @return заказ
     */
    @GetMapping("/orders/{id}")
    public OrderResponse order(@RequestHeader(USER_ID) String userId,
                               @PathVariable("id") UUID id) {
        return OrderResponse.of(orders.order(userId, id));
    }
}
