package ru.mipt.fizbuild.store.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.mipt.fizbuild.store.exception.NotFoundException;
import ru.mipt.fizbuild.store.model.Artifact;
import ru.mipt.fizbuild.store.repository.ArtifactRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

@Service
public class ArtifactStorageService {

    private final ArtifactRepository artifactRepository;
    private final Path rootDir;

    public ArtifactStorageService(ArtifactRepository artifactRepository,
                                   @Value("${fizbuild.storage.root-dir}") String rootDir) {
        this.artifactRepository = artifactRepository;
        this.rootDir = Path.of(rootDir);
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось создать директорию хранилища: " + rootDir, e);
        }
    }

    public Artifact store(MultipartFile file) {
        String artifactId = UUID.randomUUID().toString();
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "artifact.bin";
        Path targetPath = rootDir.resolve(artifactId + "-" + sanitize(originalFilename));

        try {
            file.transferTo(targetPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить файл: " + originalFilename, e);
        }

        Artifact artifact = new Artifact(artifactId, originalFilename, targetPath.toString(),
                file.getSize(), Instant.now());
        return artifactRepository.save(artifact);
    }

    public Artifact getMeta(String artifactId) {
        return artifactRepository.findById(artifactId)
                .orElseThrow(() -> new NotFoundException("Артефакт не найден: " + artifactId));
    }

    public byte[] readContent(String artifactId) {
        Artifact artifact = getMeta(artifactId);
        try {
            return Files.readAllBytes(Path.of(artifact.getStoredPath()));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать файл артефакта: " + artifactId, e);
        }
    }

    private String sanitize(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
