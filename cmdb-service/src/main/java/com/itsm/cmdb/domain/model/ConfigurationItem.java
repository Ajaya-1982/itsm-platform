package com.itsm.cmdb.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "configuration_item")
public class ConfigurationItem extends TenantAwareEntity {

    @Column(name = "ci_id", length = 64, nullable = false, unique = true)
    private String ciId;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(name = "ci_type", length = 64, nullable = false)
    private String type;  // server, database, application, network_device, cloud_service, container

    @Column(name = "status", length = 32, nullable = false)
    private String status;  // Operational, Degraded, Maintenance, Retired

    @Column(name = "attributes", columnDefinition = "jsonb")
    private String attributes;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "owner", length = 128)
    private String owner;

    @Column(name = "service", length = 255)
    private String service;

    protected ConfigurationItem() {}

    public ConfigurationItem(String ciId, String name, String type, String tenantId) {
        super(tenantId);
        this.ciId = Objects.requireNonNull(ciId);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.status = "Operational";
    }

    public String getCiId() { return ciId; }
    public void setCiId(String c) { this.ciId = c; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getType() { return type; }
    public void setType(String t) { this.type = t; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public String getAttributes() { return attributes; }
    public void setAttributes(String a) { this.attributes = a; }
    public String getLocation() { return location; }
    public void setLocation(String l) { this.location = l; }
    public String getOwner() { return owner; }
    public void setOwner(String o) { this.owner = o; }
    public String getService() { return service; }
    public void setService(String s) { this.service = s; }
}
