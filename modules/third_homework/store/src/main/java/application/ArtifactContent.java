package application;

import domain.artifact.Artifact;

/**
 * Артефакт вместе с содержимым — то, что нужно для скачивания.
 *
 * @param artifact метаданные
 * @param content  содержимое, возможно пустое
 */
public record ArtifactContent(Artifact artifact, byte[] content) {
}
