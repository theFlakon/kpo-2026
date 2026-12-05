package domain.artifact;

import domain.exception.StorageFailedException;
import domain.exception.UnknownArtifactException;
import java.util.Optional;

/**
 * Хранилище артефактов — порт предметной области.
 *
 * <p>Интерфейс лежит рядом с артефактом, а реализация — во внешнем слое
 * адаптеров. Метаданные и содержимое разделены: список и карточка файла
 * не должны читать байты.
 */
public interface ArtifactRepository {

    /**
     * Сохраняет артефакт вместе с содержимым.
     *
     * @param artifact метаданные
     * @param content  содержимое, возможно пустое
     * @throws StorageFailedException если запись не удалась
     */
    void save(Artifact artifact, byte[] content);

    /**
     * Находит артефакт по идентификатору.
     *
     * @param id идентификатор
     * @return артефакт или пустой {@code Optional}
     * @throws StorageFailedException если чтение не удалось
     */
    Optional<Artifact> find(ArtifactId id);

    /**
     * Читает содержимое артефакта.
     *
     * @param id идентификатор существующего артефакта
     * @return содержимое
     * @throws StorageFailedException если чтение не удалось
     */
    byte[] content(ArtifactId id);

    /**
     * Удаляет артефакт; отсутствующий артефакт не считается ошибкой.
     *
     * @param id идентификатор
     * @throws StorageFailedException если удаление не удалось
     */
    void remove(ArtifactId id);

    /**
     * Находит артефакт, который обязан существовать.
     *
     * <p>Метод по умолчанию: «не нашли — ошибка» одинаково для любого
     * хранилища и не повторяется в каждом сценарии.
     *
     * @param id идентификатор
     * @return артефакт
     * @throws UnknownArtifactException если артефакта нет
     */
    default Artifact get(ArtifactId id) {
        return find(id).orElseThrow(
                () -> new UnknownArtifactException(id.value()));
    }
}
