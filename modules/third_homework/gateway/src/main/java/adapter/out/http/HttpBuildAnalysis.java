package adapter.out.http;

import application.AssignmentReports;
import application.BuildAnalysis;
import application.NewSubmission;
import application.Report;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Analysis по HTTP: JSON-запросы на проверку и чтение отчётов.
 */
public final class HttpBuildAnalysis implements BuildAnalysis {

    /** Название сервиса в сообщениях об ошибках. */
    public static final String SERVICE = "analysis";

    /** Общая обработка сбоев. */
    private final Downstream analysis;

    /**
     * Создаёт адаптер.
     *
     * @param client HTTP-клиент с адресом Analysis и таймаутами
     */
    public HttpBuildAnalysis(@NonNull RestClient client) {
        this.analysis = new Downstream(SERVICE, client);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Report analyze(@NonNull NewSubmission submission) {
        return analysis.post(Report.class, "/reports",
                MediaType.APPLICATION_JSON, submission);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Report report(@NonNull UUID id) {
        return analysis.get(Report.class, "/reports/{id}", id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AssignmentReports assignment(@NonNull String assignmentId) {
        return analysis.get(AssignmentReports.class,
                "/assignments/{assignmentId}/reports", assignmentId);
    }
}
