package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Access Control List for a specific resource.
 * <p>
 * An ACL contains ACE (Access Control Entry) records that grant or deny
 * access to specific users or groups for a given resource.
 * </p>
 */
@Entity
@Table(name = "itsm_acl")
public class Acl extends TenantAwareEntity {

    @Column(name = "resource_type", length = 64, nullable = false)
    private String resourceType;

    @Column(name = "resource_id", length = 32, nullable = false)
    private String resourceId;

    @OneToMany(mappedBy = "acl", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Ace> entries = new ArrayList<>();

    protected Acl() {}

    public Acl(String resourceType, String resourceId, String tenantId) {
        super(tenantId);
        this.resourceType = Objects.requireNonNull(resourceType);
        this.resourceId = Objects.requireNonNull(resourceId);
    }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String rt) { this.resourceType = rt; }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String ri) { this.resourceId = ri; }

    public List<Ace> getEntries() { return entries; }
    public void setEntries(List<Ace> e) { this.entries = e; }
}
