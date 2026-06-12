package com.itsm.filerepo.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "file_record")
public class FileRecord extends TenantAwareEntity {

    @Column(name = "file_name", length = 500, nullable = false)
    private String fileName;

    @Column(name = "original_file_name", length = 500, nullable = false)
    private String originalFileName;

    @Column(name = "mime_type", length = 255, nullable = false)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "storage_path", length = 1000, nullable = false)
    private String storagePath;

    @Column(name = "storage_backend", length = 20, nullable = false)
    private String storageBackend;  // LOCAL, S3, MINIO, GCS, AZURE

    @Column(name = "checksum", length = 64, nullable = false)
    private String checksum;  // SHA-256

    @Column(name = "status", length = 20, nullable = false)
    private String status;  // UPLOADING, AVAILABLE, ARCHIVED, DELETED

    @Column(name = "uploaded_by", length = 128)
    private String uploadedBy;

    @Column(name = "uploaded_on", nullable = false)
    private Instant uploadedOn;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "is_encrypted", nullable = false)
    private boolean isEncrypted;

    @Column(name = "encryption_key_id", length = 64)
    private String encryptionKeyId;

    @Column(name = "version", nullable = false)
    private int version = 1;

    @Column(name = "file_metadata", columnDefinition = "jsonb")
    private String metadata;  // JSON: custom tags, description, source

    public static final String STATUS_UPLOADING = "UPLOADING";
    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_ARCHIVED = "ARCHIVED";
    public static final String STATUS_DELETED = "DELETED";

    public static final String LOCAL = "LOCAL";
    public static final String S3 = "S3";
    public static final String MINIO = "MINIO";
    public static final String GCS = "GCS";
    public static final String AZURE = "AZURE";

    protected FileRecord() {}

    public FileRecord(String fileName, String originalFileName, String mimeType,
                       long fileSize, String storagePath, String storageBackend,
                       String checksum, String tenantId) {
        super(tenantId);
        this.fileName = Objects.requireNonNull(fileName);
        this.originalFileName = Objects.requireNonNull(originalFileName);
        this.mimeType = Objects.requireNonNull(mimeType);
        this.fileSize = fileSize;
        this.storagePath = Objects.requireNonNull(storagePath);
        this.storageBackend = Objects.requireNonNull(storageBackend);
        this.checksum = Objects.requireNonNull(checksum);
        this.status = STATUS_AVAILABLE;
        this.uploadedOn = Instant.now();
    }

    public String getFileName() { return fileName; }
    public void setFileName(String f) { this.fileName = f; }
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String o) { this.originalFileName = o; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String m) { this.mimeType = m; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long s) { this.fileSize = s; }
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String s) { this.storagePath = s; }
    public String getStorageBackend() { return storageBackend; }
    public void setStorageBackend(String s) { this.storageBackend = s; }
    public String getChecksum() { return checksum; }
    public void setChecksum(String c) { this.checksum = c; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String u) { this.uploadedBy = u; }
    public Instant getUploadedOn() { return uploadedOn; }
    public void setUploadedOn(Instant u) { this.uploadedOn = u; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant e) { this.expiresAt = e; }
    public boolean isEncrypted() { return isEncrypted; }
    public void setEncrypted(boolean e) { this.isEncrypted = e; }
    public String getEncryptionKeyId() { return encryptionKeyId; }
    public void setEncryptionKeyId(String e) { this.encryptionKeyId = e; }
    public int getVersion() { return version; }
    public void setVersion(int v) { this.version = v; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String m) { this.metadata = m; }
}
