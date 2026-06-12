package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Role definition supporting hierarchical inheritance.
 * <p>
 * Roles form a hierarchy: a role can contain other roles.
 * For example, {@code incident_manager} contains {@code itil},
 * so an incident manager inherits all ITIL permissions.
 * </p>
 */
@Entity
@Table(name = "itsm_role")
public class Role extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    /** Parent role for hierarchy (null for root roles). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_role_id")
    private Role parentRole;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_permission",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions = new HashSet<>();

    /** Contained roles — flattens to inherit their permissions. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_contains_role",
            joinColumns = @JoinColumn(name = "parent_id"),
            inverseJoinColumns = @JoinColumn(name = "child_id"))
    private Set<Role> containedRoles = new HashSet<>();

    protected Role() {}

    public Role(String name, String description, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.description = description;
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public Role getParentRole() { return parentRole; }
    public void setParentRole(Role p) { this.parentRole = p; }

    public Set<Permission> getPermissions() { return permissions; }
    public void setPermissions(Set<Permission> p) { this.permissions = p; }

    public Set<Role> getContainedRoles() { return containedRoles; }
    public void setContainedRoles(Set<Role> cr) { this.containedRoles = cr; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role r)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, r.name) && Objects.equals(getTenantId(), r.getTenantId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, getTenantId());
    }
}
