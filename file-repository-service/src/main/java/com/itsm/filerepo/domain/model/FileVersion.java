package com.itsm.filerepo.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "file_version")
public class FileVersion extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_record_id", nullable = false)
    private FileRecord fileRecord;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "file_name", length = 500, nullable = false)
    private String fileName;

    @Column(name = "mime_type", length = 255)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "checksum", length = 64)
    private String checksum;

    @Column(name = "storage_path", length = 1000)
    private String storagePath;

    @Column(name = "uploaded_by", length = 128)
    private String uploadedBy;

    @Column(name = "uploaded_on")
    private Instant uploadedOn;

    @Column(name = "change_note", length = 1000)
    private String changeNote;

    protected FileVersion() {}

    public FileVersion(FileRecord fileRecord, int versionNumber, String fileName,
                        long fileSize, String storagePath, String tenantId) {
        super(tenantId);
        this.fileRecord = Objects.requireNonNull(fileRecord);
        this.versionNumber = versionNumber;
        this.fileName = Objects.requireNonNull(fileName);
        this.fileSize = fileSize;
        this.storagePath = Objects.requireNonNull(storagePath);
        this.uploadedOn = Instant.now();
    }

    public FileRecord getFileRecord() { return fileRecord; }
    public void setFileRecord(FileRecord f) { this.fileRecord = f; }
    public int getVersionNumber() { return versionNumber; }
    public void setVersionNumber(int v) { this.versionNumber = v; }
    public String getFileName() { return fileName; }
    public void setFileName(String f) { this.fileName = f; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String m) { this.mimeType = m; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long s) { this.fileSize = s; }
    public String getChecksum() { return checksum; }
    public void setChecksum(String c) { this.checksum = c; }
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String s) { this.storagePath = s; }
    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String u) { this.uploadedBy = u; }
    public Instant getUploadedOn() { return uploadedOn; }
    public void setUploadedOn(Instant u) { this.uploadedOn = u; }
    public String getChangeNote() { return changeNote; }
    public void setChangeNote(String c) { this.changeNote = c; }
}
