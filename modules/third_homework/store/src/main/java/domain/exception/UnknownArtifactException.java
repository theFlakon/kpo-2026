package domain.exception;

import java.io.Serial;
import java.util.UUID;

/**
 * Артефакта с таким идентификатором нет.
 */
public final class UnknownArtifactException extends StoreException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param id идентификатор, которого нет в хранилище
     */
    public UnknownArtifactException(UUID id) {
        super("Файл не найден: " + id);
    }
}
