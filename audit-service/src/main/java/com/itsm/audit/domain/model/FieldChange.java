package com.itsm.audit.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Captures the before/after values of a single field within an audit entry.
 */
@Entity
@Table(name = "field_change")
public class FieldChange extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_entry_id", nullable = false)
    private AuditEntry auditEntry;

    @Column(name = "field_name", length = 255, nullable = false)
    private String fieldName;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    protected FieldChange() {}

    public FieldChange(String fieldName, String oldValue, String newValue, String tenantId) {
        super(tenantId);
        this.fieldName = Objects.requireNonNull(fieldName);
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public AuditEntry getAuditEntry() { return auditEntry; }
    public void setAuditEntry(AuditEntry ae) { this.auditEntry = ae; }

    public String getFieldName() { return fieldName; }
    public void setFieldName(String fn) { this.fieldName = fn; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String ov) { this.oldValue = ov; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String nv) { this.newValue = nv; }
}
