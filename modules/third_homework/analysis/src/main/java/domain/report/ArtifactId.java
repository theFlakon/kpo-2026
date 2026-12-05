package domain.report;

import domain.exception.MissingValueException;
import java.util.UUID;

/**
 * Ссылка на файл в сервисе Store.
 *
 * <p>Объект-значение: сервис анализа не владеет файлом, он знает только
 * его идентификатор.
 *
 * @param value идентификатор файла в Store
 */
public record ArtifactId(UUID value) {

    /**
     * Проверяет, что идентификатор передан.
     *
     * @throws MissingValueException если идентификатор не передан
     */
    public ArtifactId {
        if (value == null) {
            throw new MissingValueException("Идентификатор файла");
        }
    }
}
