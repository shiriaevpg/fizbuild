package ru.mipt.fizbuild.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.mipt.fizbuild.gateway.client.AnalyzeClient;
import ru.mipt.fizbuild.gateway.client.StoreClient;
import ru.mipt.fizbuild.gateway.dto.BuildReportResponse;
import ru.mipt.fizbuild.gateway.dto.SubmissionResponse;
import ru.mipt.fizbuild.gateway.dto.SubmissionResultResponse;
import ru.mipt.fizbuild.gateway.exception.GatewayException;
import ru.mipt.fizbuild.gateway.exception.UpstreamServiceException;

/**
 * Единственная точка входа для сценария "сдать работу":
 * Gateway -> Store (сохранить артефакт + сдачу) -> Analyze (прогнать эвристику) -> ответ клиенту.
 *
 * Если Store недоступен — сдача не создаётся, клиент получает 502 с понятным сообщением.
 * Если Analyze недоступен — сдача уже сохранена (это зафиксированный факт), поэтому клиенту
 * возвращается 202 с предупреждением вместо отчёта.
 */
@RestController
public class SubmissionGatewayController {

    private final StoreClient storeClient;
    private final AnalyzeClient analyzeClient;

    public SubmissionGatewayController(StoreClient storeClient, AnalyzeClient analyzeClient) {
        this.storeClient = storeClient;
        this.analyzeClient = analyzeClient;
    }

    @PostMapping(value = "/submissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResultResponse> submit(
            @RequestParam String studentName,
            @RequestParam String assignmentId,
            @RequestPart("file") MultipartFile file) {

        SubmissionResponse submission;
        try {
            submission = storeClient.saveSubmission(studentName, assignmentId, file);
        } catch (UpstreamServiceException e) {
            throw new GatewayException(HttpStatus.BAD_GATEWAY, "store",
                    "Не удалось сохранить сдачу: file-storing-service недоступен (" + e.getMessage() + ")");
        }

        BuildReportResponse report;
        try {
            report = analyzeClient.analyze(submission.submissionId(), assignmentId,
                    submission.artifactId(), submission.filename());
        } catch (UpstreamServiceException e) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                    SubmissionResultResponse.withoutReport(submission,
                            "Сдача сохранена, но file-analysis-service недоступен (" + e.getMessage() + ")"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(SubmissionResultResponse.of(submission, report));
    }
}
