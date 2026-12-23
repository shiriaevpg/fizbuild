package ru.mipt.fizbuild.gateway.dto;

import java.time.Instant;

public record BuildReportResponse(
        String reportId,
        String submissionId,
        String assignmentId,
        String artifactId,
        String status,
        boolean success,
        String details,
        Instant analyzedAt
) {}
