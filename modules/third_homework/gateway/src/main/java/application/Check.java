package application;

/**
 * Результат одной проверки из отчёта Analysis.
 *
 * @param rule    название проверки
 * @param passed  прошла ли проверка
 * @param message пояснение
 */
public record Check(String rule, boolean passed, String message) {
}
