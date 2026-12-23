package ru.mipt.fizbuild.analyze.model;

import java.time.Instant;

public class BuildReport {

    private final String id;
    private final String submissionId;
    private final String assignmentId;
    private final String artifactId;
    private final BuildStatus status;
    private final String details;
    private final Instant analyzedAt;

    public BuildReport(String id, String submissionId, String assignmentId, String artifactId,
                        BuildStatus status, String details, Instant analyzedAt) {
        this.id = id;
        this.submissionId = submissionId;
        this.assignmentId = assignmentId;
        this.artifactId = artifactId;
        this.status = status;
        this.details = details;
        this.analyzedAt = analyzedAt;
    }

    public String getId() { return id; }
    public String getSubmissionId() { return submissionId; }
    public String getAssignmentId() { return assignmentId; }
    public String getArtifactId() { return artifactId; }
    public BuildStatus getStatus() { return status; }
    public String getDetails() { return details; }
    public Instant getAnalyzedAt() { return analyzedAt; }
    public boolean isSuccess() { return status == BuildStatus.SUCCESS; }
}
