package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Assignment group — used for task routing and row-level security.
 */
@Entity
@Table(name = "itsm_group")
public class Group extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    @Column(name = "type", length = 50)
    private String type;  // IT Support, Development, Operations, Security, Management

    protected Group() {}

    public Group(String name, String description, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.description = description;
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public User getManager() { return manager; }
    public void setManager(User m) { this.manager = m; }

    public String getType() { return type; }
    public void setType(String t) { this.type = t; }
}
