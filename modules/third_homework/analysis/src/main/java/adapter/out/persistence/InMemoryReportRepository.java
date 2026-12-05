package adapter.out.persistence;

import domain.report.AssignmentId;
import domain.report.BuildReport;
import domain.report.ReportId;
import domain.report.ReportRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.NonNull;

/**
 * Отчёты в памяти процесса.
 *
 * <p>Потокобезопасно: веб-сервер обрабатывает запросы в разных потоках.
 * Отчёты живут, пока работает сервис; переход на БД — новый адаптер
 * порта {@link ReportRepository}, сценарии не меняются.
 */
public final class InMemoryReportRepository implements ReportRepository {

    /** Отчёты по идентификатору. */
    private final Map<ReportId, BuildReport> storage =
            new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(@NonNull BuildReport report) {
        storage.put(report.id(), report);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<BuildReport> find(@NonNull ReportId id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<BuildReport> findByAssignment(
            @NonNull AssignmentId assignment) {
        return storage.values().stream()
                .filter(report -> report.submission().assignment()
                        .equals(assignment))
                .sorted(Comparator.comparing(
                        (BuildReport report) -> report.submission()
                                .submittedAt()))
                .toList();
    }
}
