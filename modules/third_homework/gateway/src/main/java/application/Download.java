package application;

/**
 * Файл, скачанный из Store.
 *
 * @param fileName имя файла
 * @param content  содержимое, возможно пустое
 */
public record Download(String fileName, byte[] content) {
}
