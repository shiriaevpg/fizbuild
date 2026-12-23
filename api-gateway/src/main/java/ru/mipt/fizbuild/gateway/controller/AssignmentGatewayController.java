package ru.mipt.fizbuild.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.mipt.fizbuild.gateway.client.AnalyzeClient;
import ru.mipt.fizbuild.gateway.client.StoreClient;
import ru.mipt.fizbuild.gateway.dto.AssignmentReportsResponse;
import ru.mipt.fizbuild.gateway.dto.AssignmentSummaryResponse;
import ru.mipt.fizbuild.gateway.dto.BuildReportResponse;
import ru.mipt.fizbuild.gateway.dto.StudentReportView;
import ru.mipt.fizbuild.gateway.dto.SubmissionResponse;
import ru.mipt.fizbuild.gateway.exception.GatewayException;
import ru.mipt.fizbuild.gateway.exception.UpstreamServiceException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Аналитика для преподавателя: сводка по заданию — "у кого зелёный билд, у кого красный".
 *
 * Analyze хранит отчёты только по submissionId и ничего не знает об identity студента
 * (это сознательное разделение ответственности — см. README). Поэтому, чтобы отдать
 * преподавателю человекочитаемую сводку "у кого", Gateway запрашивает оба источника и
 * склеивает их сам: submissions (Store, есть studentName) + reports (Analyze, есть статус).
 *
 * Список строится от submissions, а не от reports: так в сводке видны и те сдачи, по которым
 * отчёт ещё не создан (например, Analyze был недоступен в момент сдачи — см.
 * SubmissionGatewayController) — такие строки помечаются статусом NOT_ANALYZED, а не теряются.
 */
@RestController
public class AssignmentGatewayController {

    private final AnalyzeClient analyzeClient;
    private final StoreClient storeClient;

    public AssignmentGatewayController(AnalyzeClient analyzeClient, StoreClient storeClient) {
        this.analyzeClient = analyzeClient;
        this.storeClient = storeClient;
    }

    @GetMapping("/assignments/{assignmentId}/reports")
    public ResponseEntity<AssignmentSummaryResponse> getReports(@PathVariable String assignmentId) {
        List<SubmissionResponse> submissions;
        try {
            submissions = storeClient.getSubmissionsForAssignment(assignmentId);
        } catch (UpstreamServiceException e) {
            throw new GatewayException(HttpStatus.BAD_GATEWAY, "store",
                    "Не удалось получить список сдач: file-storing-service недоступен (" + e.getMessage() + ")");
        }

        AssignmentReportsResponse reportsResponse;
        try {
            reportsResponse = analyzeClient.getAssignmentReports(assignmentId);
        } catch (UpstreamServiceException e) {
            throw new GatewayException(HttpStatus.BAD_GATEWAY, "analyze",
                    "Не удалось получить отчёты: file-analysis-service недоступен (" + e.getMessage() + ")");
        }

        Map<String, BuildReportResponse> reportsBySubmissionId = reportsResponse.reports().stream()
                .collect(Collectors.toMap(BuildReportResponse::submissionId, Function.identity()));

        List<StudentReportView> views = submissions.stream()
                .map(submission -> toView(submission, reportsBySubmissionId.get(submission.submissionId())))
                .collect(Collectors.toList());

        long successCount = views.stream().filter(StudentReportView::success).count();

        return ResponseEntity.ok(new AssignmentSummaryResponse(
                assignmentId, views.size(), successCount, views.size() - successCount, views));
    }

    private StudentReportView toView(SubmissionResponse submission, BuildReportResponse report) {
        if (report != null) {
            return new StudentReportView(
                    submission.submissionId(),
                    submission.studentName(),
                    submission.filename(),
                    report.status(),
                    report.success(),
                    report.details(),
                    report.analyzedAt());
        }
        return new StudentReportView(
                submission.submissionId(),
                submission.studentName(),
                submission.filename(),
                "NOT_ANALYZED",
                false,
                "Отчёт ещё не создан (анализ не выполнен или сервис был недоступен)",
                null);
    }
}
