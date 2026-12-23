package ru.mipt.fizbuild.store.dto;

import java.time.Instant;

public record ArtifactMetaResponse(
        String artifactId,
        String filename,
        long sizeBytes,
        Instant uploadedAt
) {}
