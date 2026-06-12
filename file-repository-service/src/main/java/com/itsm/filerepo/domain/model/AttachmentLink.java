package com.itsm.filerepo.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "attachment_link")
public class AttachmentLink extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_record_id", nullable = false)
    private FileRecord fileRecord;

    @Column(name = "target_table_name", length = 255, nullable = false)
    private String targetTableName;

    @Column(name = "target_record_id", length = 32, nullable = false)
    private String targetRecordId;

    @Column(name = "target_field", length = 255)
    private String targetField;

    @Column(name = "attached_by", length = 128)
    private String attachedBy;

    @Column(name = "attached_on")
    private Instant attachedOn;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected AttachmentLink() {}

    public AttachmentLink(FileRecord fileRecord, String targetTableName,
                           String targetRecordId, String targetField, String tenantId) {
        super(tenantId);
        this.fileRecord = Objects.requireNonNull(fileRecord);
        this.targetTableName = Objects.requireNonNull(targetTableName);
        this.targetRecordId = Objects.requireNonNull(targetRecordId);
        this.targetField = targetField;
        this.attachedOn = Instant.now();
    }

    public FileRecord getFileRecord() { return fileRecord; }
    public void setFileRecord(FileRecord f) { this.fileRecord = f; }
    public String getTargetTableName() { return targetTableName; }
    public void setTargetTableName(String t) { this.targetTableName = t; }
    public String getTargetRecordId() { return targetRecordId; }
    public void setTargetRecordId(String t) { this.targetRecordId = t; }
    public String getTargetField() { return targetField; }
    public void setTargetField(String t) { this.targetField = t; }
    public String getAttachedBy() { return attachedBy; }
    public void setAttachedBy(String a) { this.attachedBy = a; }
    public Instant getAttachedOn() { return attachedOn; }
    public void setAttachedOn(Instant a) { this.attachedOn = a; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int s) { this.sortOrder = s; }
}
