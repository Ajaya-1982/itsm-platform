package com.itsm.ai.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "ai_agent")
public class AiAgent extends TenantAwareEntity {

    @Column(name = "agent_id", length = 64, nullable = false)
    private String agentId;

    @Column(name = "provider_id", length = 64)
    private String providerId;

    @Column(name = "model", length = 128, nullable = false)
    private String model;

    @Column(name = "system_prompt", columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "temperature")
    private double temperature = 0.7;

    @Column(name = "tools", columnDefinition = "jsonb")
    private String tools;

    @Column(name = "output_schema", columnDefinition = "jsonb")
    private String outputSchema;

    protected AiAgent() {}

    public AiAgent(String agentId, String model, String systemPrompt, String tenantId) {
        super(tenantId);
        this.agentId = Objects.requireNonNull(agentId);
        this.model = Objects.requireNonNull(model);
        this.systemPrompt = systemPrompt;
    }

    public String getAgentId() { return agentId; }
    public void setAgentId(String a) { this.agentId = a; }
    public String getProviderId() { return providerId; }
    public void setProviderId(String p) { this.providerId = p; }
    public String getModel() { return model; }
    public void setModel(String m) { this.model = m; }
    public String getSystemPrompt() { return systemPrompt; }
    public void setSystemPrompt(String s) { this.systemPrompt = s; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double t) { this.temperature = t; }
    public String getTools() { return tools; }
    public void setTools(String t) { this.tools = t; }
    public String getOutputSchema() { return outputSchema; }
    public void setOutputSchema(String o) { this.outputSchema = o; }
}
