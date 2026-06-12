package com.itsm.common.model;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Abstract base class for all JPA entities in the ITSM platform.
 * <p>
 * Provides common audit fields and lifecycle callbacks so that every
 * persistent entity automatically tracks creation and update timestamps
 * as well as optimistic-locking version numbers.
 * </p>
 *
 * <pre>{@code
 *   @Entity
 *   public class Incident extends BaseEntity { ... }
 * }</pre>
 */
@MappedSuperclass
public abstract class BaseEntity {

    /**
     * System-generated primary key stored as a UUID string.
     */
    @Id
    private String sysId;

    /**
     * Timestamp when the record was first persisted.
     */
    private Instant sysCreatedOn;

    /**
     * Identity (username or system token) that created the record.
     */
    private String sysCreatedBy;

    /**
     * Timestamp of the most recent update.
     */
    private Instant sysUpdatedOn;

    /**
     * Identity that performed the most recent update.
     */
    private String sysUpdatedBy;

    /**
     * Optimistic-locking version counter incremented on every update.
     */
    @Version
    private Long sysVersion;

    // -----------------------------------------------------------------------
    // Lifecycle callbacks
    // -----------------------------------------------------------------------

    /**
     * Assigns the primary key and stamps the creation / update instants.
     */
    @PrePersist
    protected void prePersist() {
        if (this.sysId == null || this.sysId.isBlank()) {
            this.sysId = UUID.randomUUID().toString();
        }
        Instant now = Instant.now();
        if (this.sysCreatedOn == null) {
            this.sysCreatedOn = now;
        }
        if (this.sysUpdatedOn == null) {
            this.sysUpdatedOn = now;
        }
    }

    /**
     * Touches the update instant before every merge.
     */
    @PreUpdate
    protected void preUpdate() {
        this.sysUpdatedOn = Instant.now();
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getSysId() {
        return sysId;
    }

    public void setSysId(String sysId) {
        this.sysId = sysId;
    }

    public Instant getSysCreatedOn() {
        return sysCreatedOn;
    }

    public void setSysCreatedOn(Instant sysCreatedOn) {
        this.sysCreatedOn = sysCreatedOn;
    }

    public String getSysCreatedBy() {
        return sysCreatedBy;
    }

    public void setSysCreatedBy(String sysCreatedBy) {
        this.sysCreatedBy = sysCreatedBy;
    }

    public Instant getSysUpdatedOn() {
        return sysUpdatedOn;
    }

    public void setSysUpdatedOn(Instant sysUpdatedOn) {
        this.sysUpdatedOn = sysUpdatedOn;
    }

    public String getSysUpdatedBy() {
        return sysUpdatedBy;
    }

    public void setSysUpdatedBy(String sysUpdatedBy) {
        this.sysUpdatedBy = sysUpdatedBy;
    }

    public Long getSysVersion() {
        return sysVersion;
    }

    public void setSysVersion(Long sysVersion) {
        this.sysVersion = sysVersion;
    }

    // -----------------------------------------------------------------------
    // equals / hashCode
    // -----------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity that)) return false;
        return Objects.equals(sysId, that.sysId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sysId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{sysId=" + sysId + "}";
    }
}
