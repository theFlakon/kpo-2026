package domain.report;

/**
 * Итог проверки на сборку.
 */
public enum BuildStatus {

    /** «Собралось»: все проверки пройдены. */
    SUCCESS,

    /** «Не собралось»: хотя бы одна проверка не пройдена. */
    FAILED
}
