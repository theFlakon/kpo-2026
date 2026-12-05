package application;

import java.util.UUID;

/**
 * Хранилище файлов — выходной порт слоя приложения (сервис Store).
 *
 * <p>Сценарии знают, что файл можно сохранить, скачать и удалить, а
 * адаптер — что это HTTP-вызовы. В тестах порт подменяется заглушкой.
 * Любой сбой связи — {@link GatewayException}.
 */
public interface FileStore {

    /**
     * Сохраняет файл.
     *
     * @param fileName имя файла
     * @param content  содержимое, возможно пустое
     * @return карточка сохранённого файла
     * @throws GatewayException если Store недоступен или отклонил файл
     */
    StoredFile save(String fileName, byte[] content);

    /**
     * Скачивает файл.
     *
     * @param id идентификатор файла
     * @return имя и содержимое
     * @throws GatewayException если Store недоступен или файла нет
     */
    Download download(UUID id);

    /**
     * Удаляет файл.
     *
     * @param id идентификатор файла
     * @throws GatewayException если Store недоступен или файла нет
     */
    void delete(UUID id);
}
