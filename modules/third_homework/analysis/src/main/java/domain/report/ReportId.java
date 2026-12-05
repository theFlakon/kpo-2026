package domain.report;

import java.util.UUID;
import lombok.NonNull;

/**
 * Идентификатор отчёта.
 *
 * @param value значение идентификатора
 */
public record ReportId(@NonNull UUID value) {

    /**
     * Создаёт новый случайный идентификатор.
     *
     * @return идентификатор
     */
    public static ReportId random() {
        return new ReportId(UUID.randomUUID());
    }
}
