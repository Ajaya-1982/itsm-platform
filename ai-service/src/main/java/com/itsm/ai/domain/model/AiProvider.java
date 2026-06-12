package com.itsm.ai.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "ai_provider")
public class AiProvider extends TenantAwareEntity {

    @Column(name = "provider_id", length = 64, nullable = false)
    private String providerId;

    @Column(name = "type", length = 20, nullable = false)
    private String type;  // DEEPSEEK, GEMMA, QWEN, ANTHROPIC, OPENAI

    @Column(name = "endpoint", length = 500)
    private String endpoint;

    @Column(name = "config", columnDefinition = "jsonb")
    private String config;  // API key (encrypted), model list, parameters

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "priority", nullable = false)
    private int priority;  // Lower = higher priority in fallback chain

    public static final String DEEPSEEK = "DEEPSEEK";
    public static final String GEMMA = "GEMMA";
    public static final String QWEN = "QWEN";
    public static final String ANTHROPIC = "ANTHROPIC";
    public static final String OPENAI = "OPENAI";

    protected AiProvider() {}

    public AiProvider(String providerId, String type, String tenantId) {
        super(tenantId);
        this.providerId = Objects.requireNonNull(providerId);
        this.type = Objects.requireNonNull(type);
    }

    public String getProviderId() { return providerId; }
    public void setProviderId(String p) { this.providerId = p; }
    public String getType() { return type; }
    public void setType(String t) { this.type = t; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String e) { this.endpoint = e; }
    public String getConfig() { return config; }
    public void setConfig(String c) { this.config = c; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
    public int getPriority() { return priority; }
    public void setPriority(int p) { this.priority = p; }
}
