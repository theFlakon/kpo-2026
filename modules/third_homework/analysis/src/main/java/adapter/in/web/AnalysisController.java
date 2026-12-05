package adapter.in.web;

import application.AnalysisService;
import domain.report.BuildReport;
import java.net.URI;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API анализа: проверить сдачу, получить отчёт, получить сводку.
 *
 * <p>Метод контроллера — тонкая прослойка: достать данные из запроса,
 * вызвать сценарий, собрать ответ. Правил здесь нет.
 */
@RestController
@RequiredArgsConstructor
public final class AnalysisController {

    /** Сценарии анализа. */
    @NonNull
    private final AnalysisService analysis;

    /**
     * Проверяет сдачу: Analysis сам загружает файл из Store.
     *
     * @param request сдача и ссылка на файл
     * @return 201 и отчёт
     */
    @PostMapping("/reports")
    public ResponseEntity<ReportResponse> analyze(
            @RequestBody AnalyzeRequest request) {
        BuildReport report = analysis.analyze(request.student(),
                request.assignmentId(), request.artifactId(),
                request.fileName());
        return ResponseEntity
                .created(URI.create("/reports/" + report.id().value()))
                .body(ReportResponse.of(report));
    }

    /**
     * Возвращает отчёт.
     *
     * @param id идентификатор отчёта
     * @return отчёт
     */
    @GetMapping("/reports/{id}")
    public ReportResponse report(@PathVariable("id") UUID id) {
        return ReportResponse.of(analysis.report(id));
    }

    /**
     * Возвращает отчёты по всем сдачам задания.
     *
     * @param assignment обозначение задания
     * @return сводка со счётчиками и отчётами
     */
    @GetMapping("/assignments/{assignment}/reports")
    public AssignmentReportsResponse assignment(
            @PathVariable("assignment") String assignment) {
        return AssignmentReportsResponse.of(analysis.assignment(assignment));
    }
}
