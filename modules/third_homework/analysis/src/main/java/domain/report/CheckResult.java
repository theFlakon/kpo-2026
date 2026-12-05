package domain.report;

import lombok.NonNull;

/**
 * Результат одной проверки: правило, прошла ли она и почему.
 *
 * @param rule    название проверки, например «Файл не пустой»
 * @param passed  прошла ли проверка
 * @param message пояснение для человека
 */
public record CheckResult(@NonNull String rule, boolean passed,
                          @NonNull String message) {

    /**
     * Проверка прошла.
     *
     * @param rule    название проверки
     * @param message пояснение
     * @return результат
     */
    public static CheckResult passed(String rule, String message) {
        return new CheckResult(rule, true, message);
    }

    /**
     * Проверка не прошла.
     *
     * @param rule    название проверки
     * @param message пояснение
     * @return результат
     */
    public static CheckResult failed(String rule, String message) {
        return new CheckResult(rule, false, message);
    }
}
