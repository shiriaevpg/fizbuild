package ru.mipt.fizbuild.analyze.service;

import org.springframework.stereotype.Service;
import ru.mipt.fizbuild.analyze.client.StoreClient;
import ru.mipt.fizbuild.analyze.dto.AnalyzeRequest;
import ru.mipt.fizbuild.analyze.dto.AssignmentReportsResponse;
import ru.mipt.fizbuild.analyze.dto.BuildReportResponse;
import ru.mipt.fizbuild.analyze.exception.NotFoundException;
import ru.mipt.fizbuild.analyze.model.BuildReport;
import ru.mipt.fizbuild.analyze.repository.BuildReportRepository;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Эвристика "похоже ли это на собираемый проект".
 *
 * Правила (простейший вариант, см. README — доработайте под свой стек):
 *  1. Пустой файл -> FAILED.
 *  2. Для .zip: пустой архив -> FAILED; архив, где единственный файл — README* -> FAILED
 *     (ровно случай "сдал один README вместо решения" из брифа задания).
 *  3. Во всех остальных случаях -> SUCCESS.
 */
@Service
public class AnalysisService {

    private final StoreClient storeClient;
    private final BuildReportRepository reportRepository;

    public AnalysisService(StoreClient storeClient, BuildReportRepository reportRepository) {
        this.storeClient = storeClient;
        this.reportRepository = reportRepository;
    }

    public BuildReportResponse analyze(AnalyzeRequest request) {
        byte[] content = storeClient.fetchArtifactContent(request.artifactId());
        HeuristicResult result = runHeuristics(content, request.filename());

        BuildReport report = new BuildReport(
                UUID.randomUUID().toString(),
                request.submissionId(),
                request.assignmentId(),
                request.artifactId(),
                result.status(),
                result.details(),
                Instant.now());
        reportRepository.save(report);

        return toResponse(report);
    }

    public BuildReportResponse getReport(String reportId) {
        BuildReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("Отчёт не найден: " + reportId));
        return toResponse(report);
    }

    public AssignmentReportsResponse getReportsForAssignment(String assignmentId) {
        List<BuildReportResponse> reports = reportRepository.findByAssignmentId(assignmentId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        long successCount = reports.stream().filter(BuildReportResponse::success).count();

        return new AssignmentReportsResponse(
                assignmentId,
                reports.size(),
                successCount,
                reports.size() - successCount,
                reports);
    }

    private HeuristicResult runHeuristics(byte[] content, String filename) {
        if (content == null || content.length == 0) {
            return HeuristicResult.failed("Файл пуст");
        }
        if (filename != null && filename.toLowerCase().endsWith(".zip")) {
            return analyzeZip(content);
        }
        return HeuristicResult.success("Непустой файл, принят как потенциально собираемый");
    }

    private HeuristicResult analyzeZip(byte[] content) {
        List<String> entries = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(content))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    entries.add(entry.getName());
                }
            }
        } catch (IOException e) {
            return HeuristicResult.failed("Не удалось прочитать zip-архив: " + e.getMessage());
        }

        if (entries.isEmpty()) {
            return HeuristicResult.failed("Zip-архив не содержит файлов");
        }

        boolean onlyReadme = entries.size() == 1 && entries.get(0).toLowerCase().contains("readme");
        if (onlyReadme) {
            return HeuristicResult.failed("В архиве только README — решение, похоже, отсутствует");
        }

        return HeuristicResult.success("В архиве найдено файлов: " + entries.size());
    }

    private BuildReportResponse toResponse(BuildReport report) {
        return new BuildReportResponse(
                report.getId(),
                report.getSubmissionId(),
                report.getAssignmentId(),
                report.getArtifactId(),
                report.getStatus(),
                report.isSuccess(),
                report.getDetails(),
                report.getAnalyzedAt());
    }
}
