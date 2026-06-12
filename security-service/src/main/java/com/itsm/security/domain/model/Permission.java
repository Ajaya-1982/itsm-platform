package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * A single permission grant (e.g. "READ:Incident", "WRITE:ChangeRequest").
 * <p>
 * Permissions follow the pattern {@code OPERATION:RESOURCE}.
 * They are assigned to roles and evaluated by the
 * {@link com.itsm.security.domain.engine.AccessDecisionManager}.
 * </p>
 */
@Entity
@Table(name = "itsm_permission")
public class Permission extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "resource_type", length = 64)
    private String resourceType;  // e.g. "table", "api", "file"

    @Column(name = "operation", length = 32)
    private String operation;     // READ, WRITE, DELETE, EXECUTE, ADMIN

    protected Permission() {}

    public Permission(String name, String resourceType, String operation, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.resourceType = resourceType;
        this.operation = operation;
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String rt) { this.resourceType = rt; }

    public String getOperation() { return operation; }
    public void setOperation(String op) { this.operation = op; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Permission p)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, p.name) && Objects.equals(getTenantId(), p.getTenantId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, getTenantId());
    }
}
