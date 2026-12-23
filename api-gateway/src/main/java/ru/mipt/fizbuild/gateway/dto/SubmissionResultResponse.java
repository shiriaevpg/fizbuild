package ru.mipt.fizbuild.gateway.dto;

/**
 * Итоговый ответ клиенту по сценарию "сдать работу": сдача + (если удалось) отчёт о сборке.
 */
public record SubmissionResultResponse(
        SubmissionResponse submission,
        BuildReportResponse report,
        String warning
) {
    public static SubmissionResultResponse of(SubmissionResponse submission, BuildReportResponse report) {
        return new SubmissionResultResponse(submission, report, null);
    }

    public static SubmissionResultResponse withoutReport(SubmissionResponse submission, String warning) {
        return new SubmissionResultResponse(submission, null, warning);
    }
}
