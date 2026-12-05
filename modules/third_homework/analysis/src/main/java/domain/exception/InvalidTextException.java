package domain.exception;

import java.io.Serial;

/**
 * Текстовое поле пустое или слишком длинное.
 *
 * <p>Одно исключение на все текстовые поля модели (имя студента, задание,
 * имя файла): правило у них общее, отличается только поле.
 */
public final class InvalidTextException extends InvalidValueException {

    /** Версия формы сериализации. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с готовым сообщением.
     *
     * @param message сообщение для клиента
     */
    private InvalidTextException(String message) {
        super(message);
    }

    /**
     * Исключение для пустого значения.
     *
     * @param field поле с ошибкой, например «Имя студента»
     * @return исключение
     */
    public static InvalidTextException blank(String field) {
        return new InvalidTextException(field + " не может быть пустым");
    }

    /**
     * Исключение для слишком длинного значения.
     *
     * @param field     поле с ошибкой
     * @param maxLength допустимая длина
     * @return исключение
     */
    public static InvalidTextException tooLong(String field, int maxLength) {
        return new InvalidTextException(
                field + ": не длиннее " + maxLength + " символов");
    }
}
