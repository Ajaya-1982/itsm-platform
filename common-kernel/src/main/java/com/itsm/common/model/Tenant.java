package com.itsm.common.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a tenant (customer / organization) in the multi-tenant platform.
 * <p>
 * Each tenant has a unique identifier, a display name, a lifecycle status,
 * and a JSON configuration blob that holds tenant-specific settings such as
 * timezone, locale, branding, feature flags, and resource quotas.
 * </p>
 */
@Entity
@Table(name = "tenant")
public class Tenant extends BaseEntity {

    /** Unique short identifier (e.g. "acme-corp"). */
    @Column(name = "tenant_id", length = 32, nullable = false, unique = true, updatable = false)
    private String tenantId;

    /** Human-readable display name. */
    @Column(name = "display_name", length = 255, nullable = false)
    private String displayName;

    /** Contact email for the tenant administrator. */
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    /** Lifecycle status. */
    @Column(name = "status", length = 20, nullable = false)
    private String status;

    /** JSON configuration blob (TenantConfig serialised). */
    @Column(name = "config", columnDefinition = "jsonb")
    private String config;

    /** When the tenant was provisioned. */
    @Column(name = "created_at")
    private Instant createdAt;

    /** When the tenant was deprovisioned (null if active). */
    @Column(name = "deprovisioned_at")
    private Instant deprovisionedAt;

    // ─── Well-known statuses ────────────────────────────────────

    public static final String STATUS_PROVISIONING = "PROVISIONING";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SUSPENDED = "SUSPENDED";
    public static final String STATUS_DELETED = "DELETED";

    // ─── Constructors ──────────────────────────────────────────

    protected Tenant() {
        // JPA
    }

    public Tenant(String tenantId, String displayName, String contactEmail) {
        this.tenantId = Objects.requireNonNull(tenantId);
        this.displayName = Objects.requireNonNull(displayName);
        this.contactEmail = contactEmail;
        this.status = STATUS_PROVISIONING;
        this.createdAt = Instant.now();
    }

    // ─── Domain methods ────────────────────────────────────────

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public boolean isSuspended() {
        return STATUS_SUSPENDED.equals(status);
    }

    public void activate() {
        this.status = STATUS_ACTIVE;
    }

    public void suspend() {
        this.status = STATUS_SUSPENDED;
    }

    public void markDeleted() {
        this.status = STATUS_DELETED;
        this.deprovisionedAt = Instant.now();
    }

    // ─── Accessors ─────────────────────────────────────────────

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getConfig() { return config; }
    public void setConfig(String config) { this.config = config; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getDeprovisionedAt() { return deprovisionedAt; }
    public void setDeprovisionedAt(Instant deprovisionedAt) { this.deprovisionedAt = deprovisionedAt; }

    // ─── Object contract ───────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tenant that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(tenantId, that.tenantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), tenantId);
    }

    @Override
    public String toString() {
        return "Tenant{id=" + tenantId + ", name=" + displayName + ", status=" + status + "}";
    }
}
