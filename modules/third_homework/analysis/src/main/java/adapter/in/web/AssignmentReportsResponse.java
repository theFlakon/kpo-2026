package adapter.in.web;

import application.AssignmentReports;
import java.util.List;

/**
 * Сводка по заданию в ответах API.
 *
 * @param assignmentId обозначение задания
 * @param total      всего сдач
 * @param successful сколько собралось
 * @param failed     сколько не собралось
 * @param reports    отчёты по всем сдачам
 */
public record AssignmentReportsResponse(String assignmentId, int total,
                                        int successful, int failed,
                                        List<ReportResponse> reports) {

    /**
     * Строит ответ из сводки.
     *
     * @param summary сводка
     * @return запись для JSON
     */
    public static AssignmentReportsResponse of(AssignmentReports summary) {
        return new AssignmentReportsResponse(summary.assignment().value(),
                summary.total(), summary.successful(), summary.failed(),
                summary.reports().stream().map(ReportResponse::of).toList());
    }
}
