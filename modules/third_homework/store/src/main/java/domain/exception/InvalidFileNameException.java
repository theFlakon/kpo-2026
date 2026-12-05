package domain.exception;

import java.io.Serial;

/**
 * Имя файла пустое или слишком длинное.
 */
public final class InvalidFileNameException extends StoreException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с готовым сообщением.
     *
     * @param message сообщение для клиента
     */
    private InvalidFileNameException(String message) {
        super(message);
    }

    /**
     * Исключение для пустого имени.
     *
     * @return исключение
     */
    public static InvalidFileNameException blank() {
        return new InvalidFileNameException("Имя файла не может быть пустым");
    }

    /**
     * Исключение для слишком длинного имени.
     *
     * @param maxLength допустимая длина
     * @return исключение
     */
    public static InvalidFileNameException tooLong(int maxLength) {
        return new InvalidFileNameException(
                "Имя файла: не длиннее " + maxLength + " символов");
    }
}
