package com.itsm.financial.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="budget")
public class Budget extends TenantAwareEntity {
    @Column(name="name",length=255,nullable=false) private String name;
    @Column(name="fiscal_year") private int fiscalYear;
    @Column(name="category",length=128) private String category;
    @Column(name="allocated") private double allocated;
    @Column(name="spent") private double spent;
    @Column(name="currency",length=3) private String currency="USD";
    protected Budget() {}
    public Budget(String name, int fiscalYear, double allocated, String tenantId) {
        super(tenantId); this.name=Objects.requireNonNull(name); this.fiscalYear=fiscalYear; this.allocated=allocated;
    }
    public double getRemaining() { return allocated-spent; }
    public String getName() { return name; } public void setName(String n) { this.name=n; }
    public int getFiscalYear() { return fiscalYear; } public void setFiscalYear(int f) { this.fiscalYear=f; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public double getAllocated() { return allocated; } public void setAllocated(double a) { this.allocated=a; }
    public double getSpent() { return spent; } public void setSpent(double s) { this.spent=s; }
    public String getCurrency() { return currency; } public void setCurrency(String c) { this.currency=c; }
}
