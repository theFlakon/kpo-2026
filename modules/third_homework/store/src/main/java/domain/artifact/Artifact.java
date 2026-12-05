package domain.artifact;

import domain.exception.InvalidFileNameException;
import java.time.Instant;
import lombok.NonNull;

/**
 * Артефакт: сохранённый файл без содержимого.
 *
 * <p>Объект-значение с идентификатором. Имя файла — только последний
 * элемент пути: браузеры и некоторые клиенты присылают имя вместе
 * с каталогами, а в хранилище имя нужно лишь для показа и скачивания.
 * Пустой файл допустим: хранилище не оценивает содержимое, решать,
 * годится ли файл, — дело сервиса анализа.
 *
 * @param id       идентификатор
 * @param fileName имя файла без каталогов, не пустое
 * @param size     размер в байтах, не отрицательный
 * @param storedAt момент сохранения
 */
public record Artifact(@NonNull ArtifactId id, String fileName, long size,
                       @NonNull Instant storedAt) {

    /** Наибольшая допустимая длина имени файла. */
    public static final int MAX_NAME_LENGTH = 255;

    /**
     * Проверяет и нормализует поля.
     *
     * @throws InvalidFileNameException если имя пустое или слишком длинное
     * @throws IllegalArgumentException если размер отрицателен
     */
    public Artifact {
        fileName = baseName(fileName);
        if (size < 0) {
            throw new IllegalArgumentException(
                    "Размер файла не может быть отрицательным: " + size);
        }
    }

    /**
     * Оставляет в имени последний элемент пути.
     *
     * @param raw имя от клиента, возможно с каталогами
     * @return имя файла
     */
    private static String baseName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw InvalidFileNameException.blank();
        }
        String normalized = raw.strip().replace('\\', '/');
        String name = normalized.substring(normalized.lastIndexOf('/') + 1)
                .strip();
        if (name.isEmpty()) {
            throw InvalidFileNameException.blank();
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw InvalidFileNameException.tooLong(MAX_NAME_LENGTH);
        }
        return name;
    }
}
