package ru.mipt.fizbuild.store.model;

import java.time.Instant;

/**
 * Факт сдачи: кто, когда, по какому заданию, ссылка на артефакт.
 */
public class Submission {

    private final String id;
    private final String studentName;
    private final String assignmentId;
    private final String artifactId;
    private final Instant submittedAt;

    public Submission(String id, String studentName, String assignmentId, String artifactId, Instant submittedAt) {
        this.id = id;
        this.studentName = studentName;
        this.assignmentId = assignmentId;
        this.artifactId = artifactId;
        this.submittedAt = submittedAt;
    }

    public String getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getAssignmentId() { return assignmentId; }
    public String getArtifactId() { return artifactId; }
    public Instant getSubmittedAt() { return submittedAt; }
}
