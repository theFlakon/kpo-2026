package application;

import java.util.List;

/**
 * Сводка по заданию, как её отдаёт Analysis.
 *
 * @param assignmentId обозначение задания
 * @param total      всего сдач
 * @param successful сколько собралось
 * @param failed     сколько не собралось
 * @param reports    отчёты по всем сдачам
 */
public record AssignmentReports(String assignmentId, int total,
                                int successful, int failed,
                                List<Report> reports) {
}
