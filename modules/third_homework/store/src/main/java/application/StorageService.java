package application;

import domain.artifact.Artifact;
import domain.artifact.ArtifactId;
import domain.artifact.ArtifactRepository;
import java.time.Clock;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Сценарии хранения: сохранить, найти, скачать, удалить.
 *
 * <p>Сервис ничего не знает о содержимом файлов: «только хранение и выдача».
 * Размер и время фиксируются здесь, чтобы клиент не мог их подделать.
 */
@RequiredArgsConstructor
public final class StorageService {

    /** Хранилище артефактов. */
    @NonNull
    private final ArtifactRepository artifacts;

    /** Источник времени сохранения. */
    @NonNull
    private final Clock clock;

    /**
     * Сохраняет файл.
     *
     * @param fileName имя файла от клиента
     * @param content  содержимое, возможно пустое
     * @return сохранённый артефакт
     * @throws domain.exception.InvalidFileNameException если имя некорректно
     * @throws domain.exception.StorageFailedException   если запись не удалась
     */
    public Artifact store(String fileName, @NonNull byte[] content) {
        Artifact artifact = new Artifact(ArtifactId.random(), fileName,
                content.length, clock.instant());
        artifacts.save(artifact, content);
        return artifact;
    }

    /**
     * Возвращает метаданные файла.
     *
     * @param id идентификатор
     * @return артефакт
     * @throws domain.exception.UnknownArtifactException если файла нет
     */
    public Artifact artifact(UUID id) {
        return artifacts.get(new ArtifactId(id));
    }

    /**
     * Возвращает файл для скачивания.
     *
     * @param id идентификатор
     * @return артефакт и его содержимое
     * @throws domain.exception.UnknownArtifactException если файла нет
     */
    public ArtifactContent download(UUID id) {
        ArtifactId artifactId = new ArtifactId(id);
        Artifact artifact = artifacts.get(artifactId);
        return new ArtifactContent(artifact, artifacts.content(artifactId));
    }

    /**
     * Удаляет файл.
     *
     * @param id идентификатор
     * @throws domain.exception.UnknownArtifactException если файла нет
     */
    public void delete(UUID id) {
        ArtifactId artifactId = new ArtifactId(id);
        artifacts.get(artifactId);
        artifacts.remove(artifactId);
    }
}
