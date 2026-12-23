package ru.mipt.fizbuild.gateway.dto;

import java.util.List;

public record AssignmentSummaryResponse(
        String assignmentId,
        long total,
        long successCount,
        long failedCount,
        List<StudentReportView> reports
) {}
