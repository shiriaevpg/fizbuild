package ru.mipt.fizbuild.gateway.dto;

import java.util.List;

public record AssignmentReportsResponse(
        String assignmentId,
        long total,
        long successCount,
        long failedCount,
        List<BuildReportResponse> reports
) {}
