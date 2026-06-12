package com.itsm.improvement.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="improvement_register")
public class Improvement extends TenantAwareEntity {
    @Column(name="title",length=500,nullable=false) private String title;
    @Column(name="type",length=30) private String type;
    @Column(name="source",length=255) private String source;
    @Column(name="priority",length=10) private String priority;
    @Column(name="status",length=20) private String status;
    @Column(name="vision",columnDefinition="TEXT") private String vision;
    @Column(name="current_state",columnDefinition="TEXT") private String currentState;
    @Column(name="target_state",columnDefinition="TEXT") private String targetState;
    @Column(name="action_plan",columnDefinition="TEXT") private String actionPlan;
    @Column(name="success_criteria",columnDefinition="TEXT") private String successCriteria;
    @Column(name="estimated_cost") private double estimatedCost;
    @Column(name="estimated_benefit") private double estimatedBenefit;
    @Column(name="actual_cost") private double actualCost;
    @Column(name="actual_benefit") private double actualBenefit;
    @Column(name="roi") private double roi;
    protected Improvement() {}
    public Improvement(String title, String type, String tenantId) {
        super(tenantId); this.title=Objects.requireNonNull(title); this.type=type; this.status="Registered";
    }
    public void calculateRoi() { this.roi = estimatedCost>0 ? ((estimatedBenefit-estimatedCost)/estimatedCost)*100 : 0; }
    public String getTitle() { return title; } public void setTitle(String t) { this.title=t; }
    public String getType() { return type; } public void setType(String t) { this.type=t; }
    public String getSource() { return source; } public void setSource(String s) { this.source=s; }
    public String getPriority() { return priority; } public void setPriority(String p) { this.priority=p; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public String getVision() { return vision; } public void setVision(String v) { this.vision=v; }
    public String getCurrentState() { return currentState; } public void setCurrentState(String c) { this.currentState=c; }
    public String getTargetState() { return targetState; } public void setTargetState(String t) { this.targetState=t; }
    public String getActionPlan() { return actionPlan; } public void setActionPlan(String a) { this.actionPlan=a; }
    public String getSuccessCriteria() { return successCriteria; } public void setSuccessCriteria(String s) { this.successCriteria=s; }
    public double getEstimatedCost() { return estimatedCost; } public void setEstimatedCost(double e) { this.estimatedCost=e; }
    public double getEstimatedBenefit() { return estimatedBenefit; } public void setEstimatedBenefit(double e) { this.estimatedBenefit=e; }
    public double getActualCost() { return actualCost; } public void setActualCost(double a) { this.actualCost=a; }
    public double getActualBenefit() { return actualBenefit; } public void setActualBenefit(double a) { this.actualBenefit=a; }
    public double getRoi() { return roi; }
}
