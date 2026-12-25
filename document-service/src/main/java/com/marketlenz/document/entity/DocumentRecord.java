package com.marketlenz.document.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class DocumentRecord {
    @Id
    private UUID id;
    private UUID ownerId;
    private UUID workspaceId;
    private String fileName;
    private String objectKey;
    private String status;
    private Instant uploadedAt = Instant.now();

    public UUID getId() {
        return id;
    }

    public void setId(UUID v) {
        id = v;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID v) {
        ownerId = v;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(UUID v) {
        workspaceId = v;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String v) {
        fileName = v;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public void setObjectKey(String v) {
        objectKey = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        status = v;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}
