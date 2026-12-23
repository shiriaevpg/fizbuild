package ru.mipt.fizbuild.store.repository;

import org.springframework.stereotype.Repository;
import ru.mipt.fizbuild.store.model.Submission;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class SubmissionRepository {

    private final Map<String, Submission> storage = new ConcurrentHashMap<>();

    public Submission save(Submission submission) {
        storage.put(submission.getId(), submission);
        return submission;
    }

    public Optional<Submission> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Submission> findByAssignmentId(String assignmentId) {
        return storage.values().stream()
                .filter(s -> s.getAssignmentId().equals(assignmentId))
                .collect(Collectors.toList());
    }
}
