package adapter.in.web;

import application.AssignmentReports;
import application.Report;
import application.ReportService;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Публичный API отчётов: JSON для программ и HTML для людей.
 *
 * <p>Страницы — те же данные, что и JSON, но нарисованные
 * ({@link ReportPages}): «карточка билда» и сводка по заданию.
 */
@RestController
@RequiredArgsConstructor
public final class ReportController {

    /** Тип ответа для страниц. */
    private static final String HTML = "text/html;charset=UTF-8";

    /** Сценарии чтения отчётов. */
    @NonNull
    private final ReportService reports;

    /**
     * Возвращает отчёт.
     *
     * @param id идентификатор отчёта
     * @return отчёт
     */
    @GetMapping("/reports/{id}")
    public Report report(@PathVariable("id") UUID id) {
        return reports.report(id);
    }

    /**
     * Возвращает отчёты по всем сдачам задания: сводка для преподавателя.
     *
     * @param assignmentId обозначение задания
     * @return сводка со счётчиками и отчётами
     */
    @GetMapping("/assignments/{assignmentId}/reports")
    public AssignmentReports assignment(
            @PathVariable("assignmentId") String assignmentId) {
        return reports.assignment(assignmentId);
    }

    /**
     * Рисует «карточку билда» — страницу с одним отчётом.
     *
     * @param id идентификатор отчёта
     * @return HTML-страница
     */
    @GetMapping(path = "/reports/{id}/card", produces = HTML)
    public String card(@PathVariable("id") UUID id) {
        return ReportPages.card(reports.report(id));
    }

    /**
     * Рисует сводку по заданию: зелёные и красные билды.
     *
     * @param assignmentId обозначение задания
     * @return HTML-страница
     */
    @GetMapping(path = "/assignments/{assignmentId}/reports/view",
            produces = HTML)
    public String summary(@PathVariable("assignmentId") String assignmentId) {
        return ReportPages.summary(reports.assignment(assignmentId));
    }
}
