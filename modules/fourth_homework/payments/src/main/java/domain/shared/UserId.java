package domain.shared;

import domain.exception.InvalidValueException;

/**
 * Пользователь, сделавший запрос.
 *
 * <p>Идентификатор выдаёт внешняя инфраструктура компании и передаёт
 * в заголовке {@code X-User-Id}; сервис его только проверяет.
 *
 * @param value идентификатор: непустой, не длиннее 64 символов
 */
public record UserId(String value) {

    /** Наибольшая длина идентификатора. */
    public static final int MAX_LENGTH = 64;

    /**
     * Проверяет и нормализует идентификатор.
     *
     * @param value идентификатор
     */
    public UserId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException(
                    "Не указан пользователь (заголовок X-User-Id)");
        }
        value = value.strip();
        if (value.length() > MAX_LENGTH) {
            throw new InvalidValueException("Идентификатор пользователя "
                    + "длиннее " + MAX_LENGTH + " символов");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return value;
    }
}
