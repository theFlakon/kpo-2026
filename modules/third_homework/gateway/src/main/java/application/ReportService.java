package application;

import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Сценарии чтения: отчёт и сводка по заданию для преподавателя.
 *
 * <p>Сервис — маршрутизация к Analysis. Он существует, чтобы входной
 * адаптер вызывал слой приложения, а не выходной порт напрямую.
 */
@RequiredArgsConstructor
public final class ReportService {

    /** Анализ сборки. */
    @NonNull
    private final BuildAnalysis analysis;

    /**
     * Возвращает отчёт.
     *
     * @param id идентификатор отчёта
     * @return отчёт
     * @throws GatewayException если Analysis недоступен или отчёта нет
     */
    public Report report(UUID id) {
        return analysis.report(id);
    }

    /**
     * Возвращает отчёты по всем сдачам задания.
     *
     * @param assignmentId обозначение задания
     * @return сводка со счётчиками
     * @throws GatewayException если Analysis недоступен или отклонил запрос
     */
    public AssignmentReports assignment(String assignmentId) {
        return analysis.assignment(assignmentId);
    }
}
