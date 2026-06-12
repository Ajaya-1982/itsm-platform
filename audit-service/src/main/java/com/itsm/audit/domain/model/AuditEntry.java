package com.itsm.audit.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable audit record capturing exactly who changed what, when.
 * <p>
 * Every INSERT, UPDATE, and DELETE on a dynamic table produces an
 * AuditEntry.  The entry is immutable after write — it cannot be
 * modified or deleted by normal application logic.
 * </p>
 */
@Entity
@Table(name = "audit_entry")
public class AuditEntry extends TenantAwareEntity {

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "record_id", length = 32, nullable = false)
    private String recordId;

    @Column(name = "operation", length = 20, nullable = false)
    private String operation;  // INSERT, UPDATE, DELETE

    @Column(name = "changed_by", length = 128, nullable = false)
    private String changedBy;

    @Column(name = "changed_on", nullable = false)
    private Instant changedOn;

    @Column(name = "session_id", length = 64)
    private String sessionId;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "metadata", columnDefinition = "jsonb")
    private String metadata;

    @OneToMany(mappedBy = "auditEntry", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    private List<FieldChange> fieldChanges = new ArrayList<>();

    public static final String OP_INSERT = "INSERT";
    public static final String OP_UPDATE = "UPDATE";
    public static final String OP_DELETE = "DELETE";

    protected AuditEntry() {}

    public AuditEntry(String tableName, String recordId, String operation,
                       String changedBy, String tenantId) {
        super(tenantId);
        this.tableName = Objects.requireNonNull(tableName);
        this.recordId = Objects.requireNonNull(recordId);
        this.operation = Objects.requireNonNull(operation);
        this.changedBy = Objects.requireNonNull(changedBy);
        this.changedOn = Instant.now();
    }

    public void addFieldChange(FieldChange change) {
        change.setAuditEntry(this);
        this.fieldChanges.add(change);
    }

    // ─── Accessors ────────────────────────────────────────────────

    public String getTableName() { return tableName; }
    public void setTableName(String tn) { this.tableName = tn; }

    public String getRecordId() { return recordId; }
    public void setRecordId(String ri) { this.recordId = ri; }

    public String getOperation() { return operation; }
    public void setOperation(String op) { this.operation = op; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String cb) { this.changedBy = cb; }

    public Instant getChangedOn() { return changedOn; }
    public void setChangedOn(Instant co) { this.changedOn = co; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String si) { this.sessionId = si; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ip) { this.ipAddress = ip; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String md) { this.metadata = md; }

    public List<FieldChange> getFieldChanges() { return fieldChanges; }
    public void setFieldChanges(List<FieldChange> fc) { this.fieldChanges = fc; }
}
