package adapter.in.web;

import domain.report.CheckResult;

/**
 * Результат одной проверки в ответах API.
 *
 * @param rule    название проверки
 * @param passed  прошла ли проверка
 * @param message пояснение
 */
public record CheckResponse(String rule, boolean passed, String message) {

    /**
     * Строит ответ из результата проверки.
     *
     * @param check результат
     * @return запись для JSON
     */
    public static CheckResponse of(CheckResult check) {
        return new CheckResponse(check.rule(), check.passed(),
                check.message());
    }
}
