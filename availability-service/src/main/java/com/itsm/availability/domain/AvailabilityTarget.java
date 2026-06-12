package com.itsm.availability.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="availability_target")
public class AvailabilityTarget extends TenantAwareEntity {
    @Column(name="service_name",length=255,nullable=false) private String serviceName;
    @Column(name="target_percentage") private double targetPercentage=99.9;
    @Column(name="measurement_period",length=20) private String measurementPeriod="MONTHLY";
    @Column(name="mttf_hours") private double mttfHours;
    @Column(name="mttr_hours") private double mttrHours;
    @Column(name="uptime_percentage") private double uptimePercentage;
    protected AvailabilityTarget() {}
    public AvailabilityTarget(String service, String tenantId) { super(tenantId); this.serviceName=Objects.requireNonNull(service); }
    public String getServiceName() { return serviceName; } public void setServiceName(String s) { this.serviceName=s; }
    public double getTargetPercentage() { return targetPercentage; } public void setTargetPercentage(double t) { this.targetPercentage=t; }
    public String getMeasurementPeriod() { return measurementPeriod; } public void setMeasurementPeriod(String m) { this.measurementPeriod=m; }
    public double getMttfHours() { return mttfHours; } public void setMttfHours(double m) { this.mttfHours=m; }
    public double getMttrHours() { return mttrHours; } public void setMttrHours(double m) { this.mttrHours=m; }
    public double getUptimePercentage() { return uptimePercentage; } public void setUptimePercentage(double u) { this.uptimePercentage=u; }
}
