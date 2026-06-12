package com.itsm.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.Objects;

/**
 * Base class for every entity that belongs to a specific tenant.
 * <p>
 * Extends {@link BaseEntity} with a mandatory {@code tenantId} column.
 * All user-facing data — records, workflows, rules, notifications,
 * audit entries — must extend this class.  Platform-level entities
 * that are shared across tenants (e.g. system configuration) extend
 * {@link BaseEntity} directly.
 * </p>
 *
 * <pre>{@code
 *   @Entity
 *   public class Incident extends TenantAwareEntity { ... }
 * }</pre>
 */
@MappedSuperclass
public abstract class TenantAwareEntity extends BaseEntity {

    /**
     * The tenant that owns this record.
     * Set automatically by the persistence layer from {@code TenantContext}.
     */
    @Column(name = "tenant_id", length = 32, nullable = false, updatable = false)
    private String tenantId;

    // ─── Constructors ────────────────────────────────────────────

    protected TenantAwareEntity() {
        // JPA requirement
    }

    protected TenantAwareEntity(String tenantId) {
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId must not be null");
    }

    // ─── Accessors ───────────────────────────────────────────────

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    // ─── Object contract ─────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TenantAwareEntity that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(tenantId, that.tenantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), tenantId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{sysId=" + getSysId()
                + ", tenantId=" + tenantId + "}";
    }
}
