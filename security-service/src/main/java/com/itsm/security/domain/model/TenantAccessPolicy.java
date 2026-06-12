package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Controls which users can access which tenants (MSP / cross-tenant access).
 * <p>
 * A user's primary tenant is stored on the User entity.  This table grants
 * additional cross-tenant access — e.g. an MSP administrator who manages
 * multiple client tenants.
 * </p>
 */
@Entity
@Table(name = "itsm_tenant_access_policy")
public class TenantAccessPolicy extends TenantAwareEntity {

    @Column(name = "user_id", length = 32, nullable = false)
    private String userId;

    @Column(name = "target_tenant_id", length = 32, nullable = false)
    private String targetTenantId;

    @Column(name = "access_level", length = 20, nullable = false)
    private String accessLevel;  // READ_ONLY, FULL, ADMIN

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String READ_ONLY = "READ_ONLY";
    public static final String FULL = "FULL";
    public static final String ADMIN = "ADMIN";

    protected TenantAccessPolicy() {}

    public TenantAccessPolicy(String userId, String targetTenantId,
                               String accessLevel, String tenantId) {
        super(tenantId);
        this.userId = Objects.requireNonNull(userId);
        this.targetTenantId = Objects.requireNonNull(targetTenantId);
        this.accessLevel = Objects.requireNonNull(accessLevel);
    }

    public String getUserId() { return userId; }
    public void setUserId(String uid) { this.userId = uid; }

    public String getTargetTenantId() { return targetTenantId; }
    public void setTargetTenantId(String tt) { this.targetTenantId = tt; }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String al) { this.accessLevel = al; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
