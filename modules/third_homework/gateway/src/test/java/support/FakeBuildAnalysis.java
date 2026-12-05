package support;

import application.AssignmentReports;
import application.BuildAnalysis;
import application.NewSubmission;
import application.Report;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fake порта Analysis: запоминает запросы и умеет «ломаться».
 */
public final class FakeBuildAnalysis implements BuildAnalysis {

    /** Полученные запросы на проверку. */
    public final List<NewSubmission> submissions = new ArrayList<>();

    /** Что бросить при проверке; {@code null} — не бросать. */
    public RuntimeException failure;

    @Override
    public Report analyze(NewSubmission submission) {
        submissions.add(submission);
        if (failure != null) {
            throw failure;
        }
        return TestData.report(submission.student(),
                submission.assignmentId(), true);
    }

    @Override
    public Report report(UUID id) {
        return TestData.report("Анна", "hw-1", true);
    }

    @Override
    public AssignmentReports assignment(String assignmentId) {
        return TestData.summary(assignmentId);
    }
}
