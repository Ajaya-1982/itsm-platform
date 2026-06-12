package com.itsm.portfolio.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="portfolio_entry")
public class PortfolioEntry extends TenantAwareEntity {
    @Column(name="service_name",length=255,nullable=false) private String serviceName;
    @Column(name="stage",length=20) private String stage;  // Pipeline, Catalog, Retired
    @Column(name="business_case",columnDefinition="TEXT") private String businessCase;
    @Column(name="strategic_alignment",length=50) private String strategicAlignment;
    @Column(name="investment_category",length=50) private String investmentCategory;
    @Column(name="priority",length=10) private String priority;
    @Column(name="estimated_cost") private double estimatedCost;
    @Column(name="actual_cost") private double actualCost;
    @Column(name="roi") private double roi;
    @Column(name="value_score") private int valueScore;
    protected PortfolioEntry() {}
    public PortfolioEntry(String service, String stage, String tenantId) {
        super(tenantId); this.serviceName=Objects.requireNonNull(service); this.stage=stage;
    }
    public String getServiceName() { return serviceName; } public void setServiceName(String s) { this.serviceName=s; }
    public String getStage() { return stage; } public void setStage(String s) { this.stage=s; }
    public String getBusinessCase() { return businessCase; } public void setBusinessCase(String b) { this.businessCase=b; }
    public String getStrategicAlignment() { return strategicAlignment; } public void setStrategicAlignment(String s) { this.strategicAlignment=s; }
    public String getInvestmentCategory() { return investmentCategory; } public void setInvestmentCategory(String i) { this.investmentCategory=i; }
    public String getPriority() { return priority; } public void setPriority(String p) { this.priority=p; }
    public double getEstimatedCost() { return estimatedCost; } public void setEstimatedCost(double e) { this.estimatedCost=e; }
    public double getActualCost() { return actualCost; } public void setActualCost(double a) { this.actualCost=a; }
    public double getRoi() { return roi; } public void setRoi(double r) { this.roi=r; }
    public int getValueScore() { return valueScore; } public void setValueScore(int v) { this.valueScore=v; }
}
