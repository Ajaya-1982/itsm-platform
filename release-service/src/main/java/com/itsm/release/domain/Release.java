package com.itsm.release.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="release_record")
public class Release extends TenantAwareEntity {
    @Column(name="release_name",length=255,nullable=false) private String releaseName;
    @Column(name="version",length=50) private String version;
    @Column(name="type",length=20) private String type;
    @Column(name="status",length=20) private String status;
    @Column(name="changes",columnDefinition="jsonb") private String changes;
    @Column(name="release_packages",columnDefinition="jsonb") private String releasePackages;
    @Column(name="deployment_plan",columnDefinition="TEXT") private String deploymentPlan;
    @Column(name="rollback_plan",columnDefinition="TEXT") private String rollbackPlan;
    protected Release() {}
    public Release(String name, String version, String type, String tenantId) {
        super(tenantId); this.releaseName=Objects.requireNonNull(name); this.version=version; this.type=type; this.status="Planning";
    }
    public String getReleaseName() { return releaseName; } public void setReleaseName(String r) { this.releaseName=r; }
    public String getVersion() { return version; } public void setVersion(String v) { this.version=v; }
    public String getType() { return type; } public void setType(String t) { this.type=t; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public String getChanges() { return changes; } public void setChanges(String c) { this.changes=c; }
    public String getReleasePackages() { return releasePackages; } public void setReleasePackages(String r) { this.releasePackages=r; }
    public String getDeploymentPlan() { return deploymentPlan; } public void setDeploymentPlan(String d) { this.deploymentPlan=d; }
    public String getRollbackPlan() { return rollbackPlan; } public void setRollbackPlan(String r) { this.rollbackPlan=r; }
}
