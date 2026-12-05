package domain.report;

import java.time.Instant;
import java.util.List;
import lombok.NonNull;

/**
 * Отчёт о сборке: сдача и результаты всех проверок.
 *
 * <p>Корень агрегата. Отчёт — неизменяемый снимок: перепроверка работы
 * даст новый отчёт, а не изменит этот, поэтому класс — запись. Итог
 * не хранится, а выводится из проверок: он не может разойтись
 * с результатами проверок.
 *
 * @param id        идентификатор отчёта
 * @param submission сдача, к которой относится отчёт
 * @param checks    результаты проверок в порядке выполнения, не пустые
 * @param builtAt   момент завершения проверки
 */
public record BuildReport(@NonNull ReportId id, @NonNull Submission submission,
                          @NonNull List<CheckResult> checks,
                          @NonNull Instant builtAt) {

    /**
     * Проверяет и копирует список проверок.
     *
     * @throws IllegalArgumentException если проверок нет: отчёт ни о чём
     *                                  не говорил бы
     */
    public BuildReport {
        if (checks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Отчёт без проверок не имеет смысла");
        }
        checks = List.copyOf(checks);
    }

    /**
     * Все ли проверки пройдены.
     *
     * @return {@code true}, если «собралось»
     */
    public boolean success() {
        return checks.stream().allMatch(CheckResult::passed);
    }

    /**
     * Итог проверки.
     *
     * @return {@link BuildStatus#SUCCESS} или {@link BuildStatus#FAILED}
     */
    public BuildStatus status() {
        return success() ? BuildStatus.SUCCESS : BuildStatus.FAILED;
    }
}
