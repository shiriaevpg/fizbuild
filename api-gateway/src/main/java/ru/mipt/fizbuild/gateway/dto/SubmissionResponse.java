package ru.mipt.fizbuild.gateway.dto;

import java.time.Instant;

public record SubmissionResponse(
        String submissionId,
        String artifactId,
        String assignmentId,
        String studentName,
        String filename,
        long sizeBytes,
        Instant submittedAt
) {}
