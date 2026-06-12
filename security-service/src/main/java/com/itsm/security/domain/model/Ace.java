package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Access Control Entry — a single grant or denial within an ACL.
 */
@Entity
@Table(name = "itsm_ace")
public class Ace extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acl_id", nullable = false)
    private Acl acl;

    @Column(name = "principal_type", length = 20, nullable = false)
    private String principalType;  // USER or GROUP

    @Column(name = "principal_id", length = 32, nullable = false)
    private String principalId;

    @Column(name = "permission", length = 64, nullable = false)
    private String permission;  // READ, WRITE, DELETE

    @Column(name = "effect", length = 10, nullable = false)
    private String effect;  // ALLOW or DENY

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public static final String ALLOW = "ALLOW";
    public static final String DENY = "DENY";

    protected Ace() {}

    public Ace(Acl acl, String principalType, String principalId,
               String permission, String effect, String tenantId) {
        super(tenantId);
        this.acl = Objects.requireNonNull(acl);
        this.principalType = Objects.requireNonNull(principalType);
        this.principalId = Objects.requireNonNull(principalId);
        this.permission = Objects.requireNonNull(permission);
        this.effect = Objects.requireNonNull(effect);
    }

    public boolean isAllow() { return ALLOW.equals(effect); }
    public boolean isDeny() { return DENY.equals(effect); }

    public Acl getAcl() { return acl; }
    public void setAcl(Acl a) { this.acl = a; }

    public String getPrincipalType() { return principalType; }
    public void setPrincipalType(String pt) { this.principalType = pt; }

    public String getPrincipalId() { return principalId; }
    public void setPrincipalId(String pi) { this.principalId = pi; }

    public String getPermission() { return permission; }
    public void setPermission(String p) { this.permission = p; }

    public String getEffect() { return effect; }
    public void setEffect(String e) { this.effect = e; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int so) { this.sortOrder = so; }
}
