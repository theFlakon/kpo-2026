package adapter.in.web;

import domain.report.BuildReport;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Отчёт о сборке в ответах API.
 *
 * <p>Отдельный тип вместо доменного {@link BuildReport}: форма JSON —
 * контракт сервиса, и меняться вслед за внутренней моделью она не должна.
 *
 * @param id          идентификатор отчёта
 * @param student     имя студента
 * @param assignmentId обозначение задания
 * @param artifactId  идентификатор файла в Store
 * @param fileName    имя файла
 * @param submittedAt момент сдачи
 * @param builtAt     момент завершения проверки
 * @param status      итог: {@code SUCCESS} или {@code FAILED}
 * @param success     флаг «успешная проверка»
 * @param checks      результаты проверок
 */
public record ReportResponse(UUID id, String student, String assignmentId,
                             UUID artifactId, String fileName,
                             Instant submittedAt, Instant builtAt,
                             String status, boolean success,
                             List<CheckResponse> checks) {

    /**
     * Строит ответ из отчёта.
     *
     * @param report отчёт
     * @return запись для JSON
     */
    public static ReportResponse of(BuildReport report) {
        return new ReportResponse(report.id().value(),
                report.submission().student(),
                report.submission().assignment().value(),
                report.submission().artifactId().value(),
                report.submission().fileName(),
                report.submission().submittedAt(), report.builtAt(),
                report.status().name(), report.success(),
                report.checks().stream().map(CheckResponse::of).toList());
    }
}
