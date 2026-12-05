package domain.exception;

import java.io.Serial;

/**
 * Хранилище не смогло выполнить операцию: например, нет места на диске.
 *
 * <p>Это сбой инфраструктуры, а не ошибка клиента: веб-слой отвечает
 * кодом 500, а подробности пишет в журнал и клиенту не показывает.
 * Исключение лежит в домене рядом с портом {@link
 * domain.artifact.ArtifactRepository}: адаптер переводит в него
 * свою техническую ошибку.
 */
public final class StorageFailedException extends StoreException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение.
     *
     * @param action что пытались сделать, например «сохранить файл»
     * @param cause  исходная техническая ошибка
     */
    public StorageFailedException(String action, Throwable cause) {
        super("Не удалось " + action + ": " + cause.getMessage(), cause);
    }
}
