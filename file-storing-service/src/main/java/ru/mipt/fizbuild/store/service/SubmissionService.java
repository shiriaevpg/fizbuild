package ru.mipt.fizbuild.store.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.mipt.fizbuild.store.dto.SubmissionResponse;
import ru.mipt.fizbuild.store.exception.NotFoundException;
import ru.mipt.fizbuild.store.model.Artifact;
import ru.mipt.fizbuild.store.model.Submission;
import ru.mipt.fizbuild.store.repository.SubmissionRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ArtifactStorageService artifactStorageService;

    public SubmissionService(SubmissionRepository submissionRepository,
                              ArtifactStorageService artifactStorageService) {
        this.submissionRepository = submissionRepository;
        this.artifactStorageService = artifactStorageService;
    }

    public SubmissionResponse createSubmission(String studentName, String assignmentId, MultipartFile file) {
        Artifact artifact = artifactStorageService.store(file);

        Submission submission = new Submission(
                UUID.randomUUID().toString(),
                studentName,
                assignmentId,
                artifact.getId(),
                Instant.now());
        submissionRepository.save(submission);

        return toResponse(submission, artifact);
    }

    public SubmissionResponse getSubmission(String submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new NotFoundException("Сдача не найдена: " + submissionId));
        Artifact artifact = artifactStorageService.getMeta(submission.getArtifactId());
        return toResponse(submission, artifact);
    }

    public List<SubmissionResponse> getByAssignment(String assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(s -> toResponse(s, artifactStorageService.getMeta(s.getArtifactId())))
                .collect(Collectors.toList());
    }

    private SubmissionResponse toResponse(Submission submission, Artifact artifact) {
        return new SubmissionResponse(
                submission.getId(),
                artifact.getId(),
                submission.getAssignmentId(),
                submission.getStudentName(),
                artifact.getOriginalFilename(),
                artifact.getSizeBytes(),
                submission.getSubmittedAt());
    }
}
