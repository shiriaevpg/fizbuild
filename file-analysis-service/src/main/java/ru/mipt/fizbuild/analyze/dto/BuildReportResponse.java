package ru.mipt.fizbuild.analyze.dto;

import ru.mipt.fizbuild.analyze.model.BuildStatus;

import java.time.Instant;

public record BuildReportResponse(
        String reportId,
        String submissionId,
        String assignmentId,
        String artifactId,
        BuildStatus status,
        boolean success,
        String details,
        Instant analyzedAt
) {}
