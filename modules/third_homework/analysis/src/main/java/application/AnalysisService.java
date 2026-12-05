package application;

import domain.build.BuildAnalyzer;
import domain.build.Project;
import domain.report.ArtifactId;
import domain.report.AssignmentId;
import domain.report.BuildReport;
import domain.report.CheckResult;
import domain.report.ReportId;
import domain.report.ReportRepository;
import domain.report.Submission;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Сценарии анализа: проверить сдачу, показать отчёт, показать сводку.
 *
 * <p>Сценарий проверки — собрать сдачу, получить проект, прогнать
 * через правила, сохранить отчёт. Все проверки — в модели; сервис
 * только связывает шаги.
 */
@RequiredArgsConstructor
public final class AnalysisService {

    /** Хранилище отчётов. */
    @NonNull
    private final ReportRepository reports;

    /** Получение присланной работы. */
    @NonNull
    private final ProjectReader projects;

    /** Набор правил проверки. */
    @NonNull
    private final BuildAnalyzer analyzer;

    /** Источник времени сдачи и проверки. */
    @NonNull
    private final Clock clock;

    /**
     * Проверяет сдачу и сохраняет отчёт.
     *
     * @param student    имя студента
     * @param assignment обозначение задания
     * @param artifactId идентификатор файла в Store
     * @param fileName   имя файла
     * @return сохранённый отчёт
     * @throws domain.exception.InvalidValueException если данные сдачи
     *                                                некорректны
     * @throws ArtifactMissingException               если Store не знает файла
     * @throws StoreUnavailableException              если Store недоступен
     */
    public BuildReport analyze(String student, String assignment,
                               UUID artifactId, String fileName) {
        Submission submission = new Submission(student,
                new AssignmentId(assignment), new ArtifactId(artifactId),
                fileName, clock.instant());
        Project project = projects.read(submission.artifactId(),
                submission.fileName());
        List<CheckResult> checks = analyzer.analyze(project);
        Instant builtAt = clock.instant();
        BuildReport report = new BuildReport(ReportId.random(), submission,
                checks, builtAt);
        reports.save(report);
        return report;
    }

    /**
     * Возвращает отчёт.
     *
     * @param id идентификатор отчёта
     * @return отчёт
     * @throws domain.exception.UnknownReportException если отчёта нет
     */
    public BuildReport report(UUID id) {
        return reports.get(new ReportId(id));
    }

    /**
     * Возвращает отчёты по заданию со счётчиками.
     *
     * @param assignment обозначение задания
     * @return сводка; для задания без сдач — пустая
     * @throws domain.exception.InvalidTextException если обозначение пустое
     *                                               или слишком длинное
     */
    public AssignmentReports assignment(String assignment) {
        AssignmentId id = new AssignmentId(assignment);
        return new AssignmentReports(id, reports.findByAssignment(id));
    }
}
