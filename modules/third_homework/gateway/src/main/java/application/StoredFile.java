package application;

import java.time.Instant;
import java.util.UUID;

/**
 * Файл, сохранённый в Store.
 *
 * @param id       идентификатор файла
 * @param fileName имя файла
 * @param size     размер в байтах
 * @param storedAt момент сохранения
 */
public record StoredFile(UUID id, String fileName, long size,
                         Instant storedAt) {
}
