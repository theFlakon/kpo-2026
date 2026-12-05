package application;

import domain.exception.AnalysisException;
import java.io.Serial;
import java.util.UUID;

/**
 * Store не нашёл файл, на который ссылается сдача.
 *
 * <p>Объявлено в слое приложения рядом с портом {@link ProjectReader}:
 * адаптер переводит ответ Store «404» в ошибку сценария.
 */
public final class ArtifactMissingException extends AnalysisException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param id идентификатор файла
     */
    public ArtifactMissingException(UUID id) {
        super("Store не нашёл файл " + id);
    }
}
