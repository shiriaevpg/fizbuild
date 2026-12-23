package ru.mipt.fizbuild.store.repository;

import org.springframework.stereotype.Repository;
import ru.mipt.fizbuild.store.model.Artifact;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory хранилище метаданных артефактов.
 * TODO: при необходимости персистентности замените на Spring Data JPA + H2/Postgres.
 */
@Repository
public class ArtifactRepository {

    private final Map<String, Artifact> storage = new ConcurrentHashMap<>();

    public Artifact save(Artifact artifact) {
        storage.put(artifact.getId(), artifact);
        return artifact;
    }

    public Optional<Artifact> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }
}
