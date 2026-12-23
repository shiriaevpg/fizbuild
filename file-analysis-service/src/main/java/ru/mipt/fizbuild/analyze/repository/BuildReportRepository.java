package ru.mipt.fizbuild.analyze.repository;

import org.springframework.stereotype.Repository;
import ru.mipt.fizbuild.analyze.model.BuildReport;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class BuildReportRepository {

    private final Map<String, BuildReport> storage = new ConcurrentHashMap<>();

    public BuildReport save(BuildReport report) {
        storage.put(report.getId(), report);
        return report;
    }

    public Optional<BuildReport> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<BuildReport> findByAssignmentId(String assignmentId) {
        return storage.values().stream()
                .filter(r -> r.getAssignmentId().equals(assignmentId))
                .collect(Collectors.toList());
    }
}
