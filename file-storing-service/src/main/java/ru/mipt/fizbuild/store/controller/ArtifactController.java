package ru.mipt.fizbuild.store.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.mipt.fizbuild.store.dto.ArtifactMetaResponse;
import ru.mipt.fizbuild.store.model.Artifact;
import ru.mipt.fizbuild.store.service.ArtifactStorageService;

/**
 * Выдача сырых байтов артефакта (используется File Analysis Service для анализа)
 * и его метаданных.
 */
@RestController
public class ArtifactController {

    private final ArtifactStorageService artifactStorageService;

    public ArtifactController(ArtifactStorageService artifactStorageService) {
        this.artifactStorageService = artifactStorageService;
    }

    @GetMapping("/artifacts/{artifactId}")
    public ResponseEntity<byte[]> downloadArtifact(@PathVariable String artifactId) {
        Artifact meta = artifactStorageService.getMeta(artifactId);
        byte[] content = artifactStorageService.readContent(artifactId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getOriginalFilename() + "\"")
                .body(content);
    }

    @GetMapping("/artifacts/{artifactId}/meta")
    public ResponseEntity<ArtifactMetaResponse> getMeta(@PathVariable String artifactId) {
        Artifact meta = artifactStorageService.getMeta(artifactId);
        return ResponseEntity.ok(new ArtifactMetaResponse(
                meta.getId(), meta.getOriginalFilename(), meta.getSizeBytes(), meta.getUploadedAt()));
    }
}
