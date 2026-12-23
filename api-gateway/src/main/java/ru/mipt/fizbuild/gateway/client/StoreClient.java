package ru.mipt.fizbuild.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import ru.mipt.fizbuild.gateway.dto.SubmissionResponse;
import ru.mipt.fizbuild.gateway.exception.UpstreamServiceException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;

/**
 * Синхронный клиент к File Storing Service.
 */
@Component
public class StoreClient {

    private final RestTemplate restTemplate;
    private final String storeBaseUrl;

    public StoreClient(RestTemplate restTemplate,
                        @Value("${fizbuild.clients.store-base-url}") String storeBaseUrl) {
        this.restTemplate = restTemplate;
        this.storeBaseUrl = storeBaseUrl;
    }

    /**
     * Список сдач по заданию — используется Gateway, чтобы сопоставить анонимные
     * submissionId из отчётов Analyze с именами студентов (Analyze этого не знает
     * и знать не должен — identity студента целиком хранит Store).
     */
    public List<SubmissionResponse> getSubmissionsForAssignment(String assignmentId) {
        try {
            SubmissionResponse[] response = restTemplate.getForObject(
                    storeBaseUrl + "/assignments/{assignmentId}/submissions",
                    SubmissionResponse[].class, assignmentId);
            return response != null ? Arrays.asList(response) : List.of();
        } catch (RestClientException e) {
            throw new UpstreamServiceException("file-storing-service", e);
        }
    }

    public SubmissionResponse saveSubmission(String studentName, String assignmentId, MultipartFile file) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("studentName", studentName);
        body.add("assignmentId", assignmentId);
        body.add("file", toResource(file));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            return restTemplate.postForObject(storeBaseUrl + "/submissions", entity, SubmissionResponse.class);
        } catch (RestClientException e) {
            throw new UpstreamServiceException("file-storing-service", e);
        }
    }

    private ByteArrayResource toResource(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            return new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать загруженный файл", e);
        }
    }
}
