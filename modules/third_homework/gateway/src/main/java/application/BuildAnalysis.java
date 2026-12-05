package application;

import java.util.UUID;

/**
 * Анализ сборки и отчёты — выходной порт слоя приложения (сервис Analysis).
 *
 * <p>Любой сбой связи — {@link GatewayException}.
 */
public interface BuildAnalysis {

    /**
     * Проверяет сохранённый файл и сохраняет отчёт.
     *
     * @param submission сдача и ссылка на файл в Store
     * @return отчёт
     * @throws GatewayException если Analysis недоступен или отклонил сдачу
     */
    Report analyze(NewSubmission submission);

    /**
     * Возвращает отчёт.
     *
     * @param id идентификатор отчёта
     * @return отчёт
     * @throws GatewayException если Analysis недоступен или отчёта нет
     */
    Report report(UUID id);

    /**
     * Возвращает отчёты по заданию.
     *
     * @param assignmentId обозначение задания
     * @return сводка со счётчиками
     * @throws GatewayException если Analysis недоступен
     */
    AssignmentReports assignment(String assignmentId);
}
