package domain.order;

/**
 * Статус заказа.
 *
 * <pre>
 *        оплата прошла
 *   NEW ──────────────▶ FINISHED
 *    │
 *    └────────────────▶ CANCELLED
 *        оплата не удалась
 * </pre>
 * Из FINISHED и CANCELLED переходов нет: итог оплаты окончательный.
 */
public enum OrderStatus {

    /** Создан, оплата в процессе. */
    NEW,

    /** Оплата прошла успешно. */
    FINISHED,

    /** Оплата не удалась. */
    CANCELLED
}
