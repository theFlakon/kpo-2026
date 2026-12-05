package adapter.in.web;

import domain.artifact.Artifact;
import java.time.Instant;
import java.util.UUID;

/**
 * Карточка файла в ответах API.
 *
 * <p>Отдельный тип вместо доменного {@link Artifact}: форма JSON —
 * контракт сервиса, и меняться вслед за внутренней моделью она не должна.
 *
 * @param id       идентификатор файла
 * @param fileName имя файла
 * @param size     размер в байтах
 * @param storedAt момент сохранения
 */
public record ArtifactResponse(UUID id, String fileName, long size,
                               Instant storedAt) {

    /**
     * Строит ответ из артефакта.
     *
     * @param artifact артефакт
     * @return карточка для JSON
     */
    public static ArtifactResponse of(Artifact artifact) {
        return new ArtifactResponse(artifact.id().value(),
                artifact.fileName(), artifact.size(), artifact.storedAt());
    }
}
