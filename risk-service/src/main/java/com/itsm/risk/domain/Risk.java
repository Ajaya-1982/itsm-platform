package com.itsm.risk.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="risk_register")
public class Risk extends TenantAwareEntity {
    @Column(name="risk_name",length=255,nullable=false) private String riskName;
    @Column(name="category",length=64) private String category;
    @Column(name="inherent_likelihood") private int inherentLikelihood;
    @Column(name="inherent_impact") private int inherentImpact;
    @Column(name="inherent_risk_level",length=10) private String inherentRiskLevel;
    @Column(name="residual_likelihood") private int residualLikelihood;
    @Column(name="residual_impact") private int residualImpact;
    @Column(name="residual_risk_level",length=10) private String residualRiskLevel;
    @Column(name="controls",columnDefinition="TEXT") private String controls;
    @Column(name="treatment_option",length=30) private String treatmentOption;
    @Column(name="risk_owner",length=128) private String riskOwner;
    @Column(name="risk_score") private int riskScore;
    protected Risk() {}
    public Risk(String name, String category, String tenantId) {
        super(tenantId); this.riskName=Objects.requireNonNull(name); this.category=category;
    }
    public void calculateRiskLevels() {
        int inherent = inherentLikelihood * inherentImpact;
        this.inherentRiskLevel = inherent>=15?"Critical":inherent>=10?"High":inherent>=5?"Medium":"Low";
        int residual = residualLikelihood * residualImpact;
        this.residualRiskLevel = residual>=15?"Critical":residual>=10?"High":residual>=5?"Medium":"Low";
        this.riskScore = residual;
    }
    public String getRiskName() { return riskName; } public void setRiskName(String r) { this.riskName=r; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public int getInherentLikelihood() { return inherentLikelihood; } public void setInherentLikelihood(int i) { this.inherentLikelihood=i; }
    public int getInherentImpact() { return inherentImpact; } public void setInherentImpact(int i) { this.inherentImpact=i; }
    public String getInherentRiskLevel() { return inherentRiskLevel; }
    public int getResidualLikelihood() { return residualLikelihood; } public void setResidualLikelihood(int r) { this.residualLikelihood=r; }
    public int getResidualImpact() { return residualImpact; } public void setResidualImpact(int r) { this.residualImpact=r; }
    public String getResidualRiskLevel() { return residualRiskLevel; }
    public String getControls() { return controls; } public void setControls(String c) { this.controls=c; }
    public String getTreatmentOption() { return treatmentOption; } public void setTreatmentOption(String t) { this.treatmentOption=t; }
    public String getRiskOwner() { return riskOwner; } public void setRiskOwner(String r) { this.riskOwner=r; }
    public int getRiskScore() { return riskScore; }
}
