package ru.mipt.fizbuild.analyze.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mipt.fizbuild.analyze.dto.AnalyzeRequest;
import ru.mipt.fizbuild.analyze.dto.AssignmentReportsResponse;
import ru.mipt.fizbuild.analyze.dto.BuildReportResponse;
import ru.mipt.fizbuild.analyze.service.AnalysisService;

@RestController
public class BuildReportController {

    private final AnalysisService analysisService;

    public BuildReportController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/reports")
    public ResponseEntity<BuildReportResponse> createReport(@Valid @RequestBody AnalyzeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(analysisService.analyze(request));
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<BuildReportResponse> getReport(@PathVariable String reportId) {
        return ResponseEntity.ok(analysisService.getReport(reportId));
    }

    @GetMapping("/assignments/{assignmentId}/reports")
    public ResponseEntity<AssignmentReportsResponse> getReportsForAssignment(@PathVariable String assignmentId) {
        return ResponseEntity.ok(analysisService.getReportsForAssignment(assignmentId));
    }
}
