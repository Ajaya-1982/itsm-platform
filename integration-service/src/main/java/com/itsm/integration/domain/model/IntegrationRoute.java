package com.itsm.integration.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "integration_route")
public class IntegrationRoute extends TenantAwareEntity {

    @Column(name = "integration_id", length = 32, nullable = false)
    private String integrationId;

    @Column(name = "from_endpoint", length = 500, nullable = false)
    private String fromEndpoint;

    @Column(name = "to_endpoint", length = 500, nullable = false)
    private String toEndpoint;

    @Column(name = "transformation", columnDefinition = "TEXT")
    private String transformation;

    @Column(name = "error_handling", columnDefinition = "jsonb")
    private String errorHandling;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    protected IntegrationRoute() {}

    public IntegrationRoute(String integrationId, String from, String to, String tenantId) {
        super(tenantId);
        this.integrationId = Objects.requireNonNull(integrationId);
        this.fromEndpoint = Objects.requireNonNull(from);
        this.toEndpoint = Objects.requireNonNull(to);
    }

    public String getIntegrationId() { return integrationId; }
    public void setIntegrationId(String i) { this.integrationId = i; }
    public String getFromEndpoint() { return fromEndpoint; }
    public void setFromEndpoint(String f) { this.fromEndpoint = f; }
    public String getToEndpoint() { return toEndpoint; }
    public void setToEndpoint(String t) { this.toEndpoint = t; }
    public String getTransformation() { return transformation; }
    public void setTransformation(String t) { this.transformation = t; }
    public String getErrorHandling() { return errorHandling; }
    public void setErrorHandling(String e) { this.errorHandling = e; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
