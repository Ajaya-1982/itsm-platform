package com.itsm.supplier.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="supplier")
public class Supplier extends TenantAwareEntity {
    @Column(name="name",length=255,nullable=false) private String name;
    @Column(name="category",length=64) private String category;
    @Column(name="status",length=20) private String status="Active";
    @Column(name="contacts",columnDefinition="jsonb") private String contacts;
    @Column(name="performance_score") private double performanceScore;
    protected Supplier() {}
    public Supplier(String name, String category, String tenantId) {
        super(tenantId); this.name=Objects.requireNonNull(name); this.category=category;
    }
    public String getName() { return name; } public void setName(String n) { this.name=n; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public String getContacts() { return contacts; } public void setContacts(String c) { this.contacts=c; }
    public double getPerformanceScore() { return performanceScore; } public void setPerformanceScore(double p) { this.performanceScore=p; }
}
