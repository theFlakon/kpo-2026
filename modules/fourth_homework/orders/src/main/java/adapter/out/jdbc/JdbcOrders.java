package adapter.out.jdbc;

import domain.order.Order;
import domain.order.OrderId;
import domain.order.OrderRepository;
import domain.order.OrderStatus;
import domain.shared.Money;
import domain.shared.UserId;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Заказы в таблице {@code orders}.
 */
@RequiredArgsConstructor
public final class JdbcOrders implements OrderRepository {

    /** Столбцы заказа. */
    private static final String COLUMNS = "id, user_id, amount, description, "
            + "status, reason, created_at, updated_at";

    /** Доступ к базе. */
    @NonNull
    private final JdbcClient jdbc;

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(Order order) {
        jdbc.sql("INSERT INTO orders (" + COLUMNS + ") VALUES (:id, :user, "
                        + ":amount, :description, :status, :reason, :created, "
                        + ":updated)")
                .param("id", order.id().value())
                .param("user", order.userId().value())
                .param("amount", order.amount().amount())
                .param("description", order.description())
                .param("status", order.status().name())
                .param("reason", order.reason())
                .param("created", Times.of(order.createdAt()))
                .param("updated", Times.of(order.updatedAt()))
                .update();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Order> find(OrderId id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM orders WHERE id = :id")
                .param("id", id.value())
                .query((rs, row) -> order(rs))
                .optional();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Order> byUser(UserId userId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM orders "
                        + "WHERE user_id = :user ORDER BY created_at DESC")
                .param("user", userId.value())
                .query((rs, row) -> order(rs))
                .list();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean completeIfNew(Order completed) {
        return jdbc.sql("""
                UPDATE orders
                SET status = :status, reason = :reason, updated_at = :updated
                WHERE id = :id AND status = 'NEW'""")
                .param("status", completed.status().name())
                .param("reason", completed.reason())
                .param("updated", Times.of(completed.updatedAt()))
                .param("id", completed.id().value())
                .update() == 1;
    }

    /**
     * Собирает заказ из строки результата.
     *
     * @param rs строка
     * @return заказ
     * @throws SQLException если столбец не прочитать
     */
    private static Order order(ResultSet rs) throws SQLException {
        return new Order(new OrderId(rs.getObject("id", UUID.class)),
                new UserId(rs.getString("user_id")),
                new Money(rs.getBigDecimal("amount")),
                rs.getString("description"),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getString("reason"),
                rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                rs.getObject("updated_at", OffsetDateTime.class).toInstant());
    }
}
