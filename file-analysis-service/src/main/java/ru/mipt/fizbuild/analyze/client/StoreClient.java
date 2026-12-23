package ru.mipt.fizbuild.analyze.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import ru.mipt.fizbuild.analyze.exception.UpstreamServiceException;

/**
 * Синхронный клиент к File Storing Service: Analyze сам забирает содержимое
 * артефакта, чтобы прогнать эвристику "на сборку".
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

    public byte[] fetchArtifactContent(String artifactId) {
        try {
            return restTemplate.getForObject(storeBaseUrl + "/artifacts/{artifactId}", byte[].class, artifactId);
        } catch (RestClientException e) {
            throw new UpstreamServiceException("file-storing-service", e);
        }
    }
}
