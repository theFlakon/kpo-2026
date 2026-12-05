/**
 * Артефакт — сохранённый файл.
 *
 * <p>{@link domain.artifact.Artifact} описывает файл (имя, размер, время),
 * а его содержимое хранилище отдаёт отдельно: домену важны метаданные,
 * а не байты. Хранилище — порт {@link domain.artifact.ArtifactRepository}.
 */
package domain.artifact;
