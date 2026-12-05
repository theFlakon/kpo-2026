package domain.report;

import domain.exception.UnknownReportException;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище отчётов — порт предметной области.
 *
 * <p>Интерфейс лежит рядом с агрегатом, а реализация — во внешнем слое
 * адаптеров.
 */
public interface ReportRepository {

    /**
     * Сохраняет отчёт.
     *
     * @param report отчёт
     */
    void save(BuildReport report);

    /**
     * Находит отчёт по идентификатору.
     *
     * @param id идентификатор
     * @return отчёт или пустой {@code Optional}
     */
    Optional<BuildReport> find(ReportId id);

    /**
     * Возвращает отчёты по заданию.
     *
     * @param assignment задание
     * @return неизменяемый список в порядке сдачи
     */
    List<BuildReport> findByAssignment(AssignmentId assignment);

    /**
     * Находит отчёт, который обязан существовать.
     *
     * <p>Метод по умолчанию: «не нашли — ошибка» одинаково для любого
     * хранилища и не повторяется в каждом сценарии.
     *
     * @param id идентификатор
     * @return отчёт
     * @throws UnknownReportException если отчёта нет
     */
    default BuildReport get(ReportId id) {
        return find(id).orElseThrow(
                () -> new UnknownReportException(id.value()));
    }
}
