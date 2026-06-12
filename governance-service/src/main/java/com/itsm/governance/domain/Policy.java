package com.itsm.governance.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="governance_policy")
public class Policy extends TenantAwareEntity {
    @Column(name="policy_name",length=255,nullable=false) private String policyName;
    @Column(name="category",length=64) private String category;
    @Column(name="version",length=20) private String version="1.0";
    @Column(name="status",length=20) private String status="Draft";
    @Column(name="content",columnDefinition="TEXT") private String content;
    @Column(name="applicable_services",length=500) private String applicableServices;
    @Column(name="review_cycle_days") private int reviewCycleDays=365;
    protected Policy() {}
    public Policy(String name, String category, String tenantId) {
        super(tenantId); this.policyName=Objects.requireNonNull(name); this.category=category;
    }
    public String getPolicyName() { return policyName; } public void setPolicyName(String p) { this.policyName=p; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public String getVersion() { return version; } public void setVersion(String v) { this.version=v; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public String getContent() { return content; } public void setContent(String c) { this.content=c; }
    public String getApplicableServices() { return applicableServices; } public void setApplicableServices(String a) { this.applicableServices=a; }
    public int getReviewCycleDays() { return reviewCycleDays; } public void setReviewCycleDays(int r) { this.reviewCycleDays=r; }
}
