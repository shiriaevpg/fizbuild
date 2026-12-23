package ru.mipt.fizbuild.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import ru.mipt.fizbuild.gateway.dto.AssignmentReportsResponse;
import ru.mipt.fizbuild.gateway.dto.BuildReportResponse;
import ru.mipt.fizbuild.gateway.exception.UpstreamServiceException;

import java.util.Map;

/**
 * Синхронный клиент к File Analysis Service.
 */
@Component
public class AnalyzeClient {

    private final RestTemplate restTemplate;
    private final String analyzeBaseUrl;

    public AnalyzeClient(RestTemplate restTemplate,
                          @Value("${fizbuild.clients.analyze-base-url}") String analyzeBaseUrl) {
        this.restTemplate = restTemplate;
        this.analyzeBaseUrl = analyzeBaseUrl;
    }

    public BuildReportResponse analyze(String submissionId, String assignmentId, String artifactId, String filename) {
        Map<String, String> request = Map.of(
                "submissionId", submissionId,
                "assignmentId", assignmentId,
                "artifactId", artifactId,
                "filename", filename);
        try {
            return restTemplate.postForObject(analyzeBaseUrl + "/reports", request, BuildReportResponse.class);
        } catch (RestClientException e) {
            throw new UpstreamServiceException("file-analysis-service", e);
        }
    }

    public AssignmentReportsResponse getAssignmentReports(String assignmentId) {
        try {
            return restTemplate.getForObject(analyzeBaseUrl + "/assignments/{assignmentId}/reports",
                    AssignmentReportsResponse.class, assignmentId);
        } catch (RestClientException e) {
            throw new UpstreamServiceException("file-analysis-service", e);
        }
    }
}
