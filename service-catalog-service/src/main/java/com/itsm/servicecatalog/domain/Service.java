package com.itsm.servicecatalog.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="service_catalog")
public class Service extends TenantAwareEntity {
    @Column(name="service_name",length=255,nullable=false) private String serviceName;
    @Column(name="type",length=20) private String type;
    @Column(name="status",length=20) private String status;
    @Column(name="owner",length=128) private String owner;
    @Column(name="criticality",length=20) private String criticality;
    protected Service() {}
    public Service(String name, String type, String tenantId) {
        super(tenantId); this.serviceName=Objects.requireNonNull(name); this.type=type; this.status="Catalog";
    }
    public String getServiceName() { return serviceName; } public void setServiceName(String s) { this.serviceName=s; }
    public String getType() { return type; } public void setType(String t) { this.type=t; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public String getOwner() { return owner; } public void setOwner(String o) { this.owner=o; }
    public String getCriticality() { return criticality; } public void setCriticality(String c) { this.criticality=c; }
}
