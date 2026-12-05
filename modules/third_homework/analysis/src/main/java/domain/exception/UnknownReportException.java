package domain.exception;

import java.io.Serial;
import java.util.UUID;

/**
 * Отчёта с таким идентификатором нет.
 */
public final class UnknownReportException extends AnalysisException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param id идентификатор, которого нет в хранилище
     */
    public UnknownReportException(UUID id) {
        super("Отчёт не найден: " + id);
    }
}
