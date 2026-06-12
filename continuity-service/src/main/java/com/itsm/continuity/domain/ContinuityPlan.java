package com.itsm.continuity.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="continuity_plan")
public class ContinuityPlan extends TenantAwareEntity {
    @Column(name="plan_name",length=255,nullable=false) private String planName;
    @Column(name="scope",length=500) private String scope;
    @Column(name="rto_hours") private int rtoHours;
    @Column(name="rpo_hours") private int rpoHours;
    @Column(name="impact_level",length=20) private String impactLevel;
    @Column(name="recovery_steps",columnDefinition="TEXT") private String recoverySteps;
    @Column(name="status",length=20) private String status="Draft";
    protected ContinuityPlan() {}
    public ContinuityPlan(String name, String tenantId) { super(tenantId); this.planName=Objects.requireNonNull(name); }
    public String getPlanName() { return planName; } public void setPlanName(String p) { this.planName=p; }
    public String getScope() { return scope; } public void setScope(String s) { this.scope=s; }
    public int getRtoHours() { return rtoHours; } public void setRtoHours(int r) { this.rtoHours=r; }
    public int getRpoHours() { return rpoHours; } public void setRpoHours(int r) { this.rpoHours=r; }
    public String getImpactLevel() { return impactLevel; } public void setImpactLevel(String i) { this.impactLevel=i; }
    public String getRecoverySteps() { return recoverySteps; } public void setRecoverySteps(String r) { this.recoverySteps=r; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
}
