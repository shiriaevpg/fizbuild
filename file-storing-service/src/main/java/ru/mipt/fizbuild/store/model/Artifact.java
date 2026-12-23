package ru.mipt.fizbuild.store.model;

import java.time.Instant;

/**
 * Метаданные сохранённого файла. Сами байты лежат на диске в fizbuild.storage.root-dir.
 */
public class Artifact {

    private final String id;
    private final String originalFilename;
    private final String storedPath;
    private final long sizeBytes;
    private final Instant uploadedAt;

    public Artifact(String id, String originalFilename, String storedPath, long sizeBytes, Instant uploadedAt) {
        this.id = id;
        this.originalFilename = originalFilename;
        this.storedPath = storedPath;
        this.sizeBytes = sizeBytes;
        this.uploadedAt = uploadedAt;
    }

    public String getId() { return id; }
    public String getOriginalFilename() { return originalFilename; }
    public String getStoredPath() { return storedPath; }
    public long getSizeBytes() { return sizeBytes; }
    public Instant getUploadedAt() { return uploadedAt; }
}
