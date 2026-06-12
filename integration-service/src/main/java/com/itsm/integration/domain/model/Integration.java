package com.itsm.integration.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "integration_def")
public class Integration extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "type", length = 20, nullable = false)
    private String type;  // REST, gRPC, SOAP, AWS_LAMBDA, WEBHOOK

    @Column(name = "config", columnDefinition = "jsonb")
    private String config;  // Endpoint, method, headers, timeout

    @Column(name = "auth_config", columnDefinition = "jsonb")
    private String authConfig;  // OAuth2, API key, mTLS, basic auth (encrypted)

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String REST = "REST";
    public static final String GRPC = "gRPC";
    public static final String SOAP = "SOAP";
    public static final String AWS_LAMBDA = "AWS_LAMBDA";
    public static final String WEBHOOK = "WEBHOOK";

    protected Integration() {}

    public Integration(String name, String type, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getType() { return type; }
    public void setType(String t) { this.type = t; }
    public String getConfig() { return config; }
    public void setConfig(String c) { this.config = c; }
    public String getAuthConfig() { return authConfig; }
    public void setAuthConfig(String a) { this.authConfig = a; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
