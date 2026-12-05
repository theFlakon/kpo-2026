package application;

import domain.report.AssignmentId;
import domain.report.BuildReport;
import java.util.List;
import lombok.NonNull;

/**
 * Сводка по заданию для преподавателя: отчёты по всем сдачам и счётчики.
 *
 * <p>Проекция: нигде не хранится, считается при каждом запросе и поэтому
 * не расходится с отчётами.
 *
 * @param assignment задание
 * @param reports    отчёты в порядке сдачи
 */
public record AssignmentReports(@NonNull AssignmentId assignment,
                                @NonNull List<BuildReport> reports) {

    /**
     * Копирует список отчётов.
     */
    public AssignmentReports {
        reports = List.copyOf(reports);
    }

    /**
     * Сколько всего сдач.
     *
     * @return число отчётов
     */
    public int total() {
        return reports.size();
    }

    /**
     * Сколько сдач собралось.
     *
     * @return число успешных отчётов
     */
    public int successful() {
        return (int) reports.stream().filter(BuildReport::success).count();
    }

    /**
     * Сколько сдач не собралось.
     *
     * @return число неуспешных отчётов
     */
    public int failed() {
        return total() - successful();
    }
}
