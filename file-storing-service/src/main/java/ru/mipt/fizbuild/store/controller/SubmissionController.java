package ru.mipt.fizbuild.store.controller;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.mipt.fizbuild.store.dto.SubmissionResponse;
import ru.mipt.fizbuild.store.service.SubmissionService;

import java.util.List;

/**
 * API для фиксации сдач и получения их метаданных.
 * Это единственная точка входа File Storing Service: сервис отвечает только за
 * хранение артефактов и факт сдачи, без какого-либо анализа содержимого.
 */
@RestController
@Validated
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping(value = "/submissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResponse> createSubmission(
            @RequestParam @NotBlank String studentName,
            @RequestParam @NotBlank String assignmentId,
            @RequestPart("file") MultipartFile file) {

        SubmissionResponse response = submissionService.createSubmission(studentName, assignmentId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/submissions/{submissionId}")
    public ResponseEntity<SubmissionResponse> getSubmission(@PathVariable String submissionId) {
        return ResponseEntity.ok(submissionService.getSubmission(submissionId));
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public ResponseEntity<List<SubmissionResponse>> getByAssignment(@PathVariable String assignmentId) {
        return ResponseEntity.ok(submissionService.getByAssignment(assignmentId));
    }
}
