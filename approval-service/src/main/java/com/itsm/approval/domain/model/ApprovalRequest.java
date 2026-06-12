package com.itsm.approval.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "approval_request")
public class ApprovalRequest extends TenantAwareEntity {

    @Column(name = "definition_id", length = 32, nullable = false)
    private String definitionId;

    @Column(name = "record_id", length = 32, nullable = false)
    private String recordId;

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "status", length = 20, nullable = false)
    private String status;  // PENDING, APPROVED, REJECTED, CANCELLED

    @Column(name = "current_level", nullable = false)
    private int currentLevel;

    @Column(name = "approvals", columnDefinition = "jsonb")
    private String approvals;  // JSON array of Approval records

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String CANCELLED = "CANCELLED";

    protected ApprovalRequest() {}

    public ApprovalRequest(String definitionId, String recordId, String tableName,
                            String tenantId) {
        super(tenantId);
        this.definitionId = Objects.requireNonNull(definitionId);
        this.recordId = Objects.requireNonNull(recordId);
        this.tableName = Objects.requireNonNull(tableName);
        this.status = PENDING;
        this.currentLevel = 1;
        this.startedAt = Instant.now();
    }

    public String getDefinitionId() { return definitionId; }
    public void setDefinitionId(String d) { this.definitionId = d; }
    public String getRecordId() { return recordId; }
    public void setRecordId(String r) { this.recordId = r; }
    public String getTableName() { return tableName; }
    public void setTableName(String t) { this.tableName = t; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int l) { this.currentLevel = l; }
    public String getApprovals() { return approvals; }
    public void setApprovals(String a) { this.approvals = a; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant s) { this.startedAt = s; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant c) { this.completedAt = c; }
}
