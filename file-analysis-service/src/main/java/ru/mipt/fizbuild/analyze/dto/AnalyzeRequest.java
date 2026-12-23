package ru.mipt.fizbuild.analyze.dto;

import jakarta.validation.constraints.NotBlank;

public record AnalyzeRequest(
        @NotBlank String submissionId,
        @NotBlank String assignmentId,
        @NotBlank String artifactId,
        @NotBlank String filename
) {}
