package domain.order;

import java.util.UUID;
import lombok.NonNull;

/**
 * Идентификатор заказа.
 *
 * @param value значение
 */
public record OrderId(@NonNull UUID value) {

    /**
     * Новый уникальный идентификатор.
     *
     * @return идентификатор
     */
    public static OrderId random() {
        return new OrderId(UUID.randomUUID());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return value.toString();
    }
}
