package com.itsm.integration.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "integration_execution")
public class IntegrationExecution extends TenantAwareEntity {

    @Column(name = "integration_id", length = 32, nullable = false)
    private String integrationId;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "result", columnDefinition = "jsonb")
    private String result;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    public static final String RUNNING = "RUNNING";
    public static final String COMPLETED = "COMPLETED";
    public static final String FAILED = "FAILED";

    protected IntegrationExecution() {}

    public IntegrationExecution(String integrationId, String tenantId) {
        super(tenantId);
        this.integrationId = Objects.requireNonNull(integrationId);
        this.status = RUNNING;
        this.startedAt = Instant.now();
    }

    public String getIntegrationId() { return integrationId; }
    public void setIntegrationId(String i) { this.integrationId = i; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant s) { this.startedAt = s; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant c) { this.completedAt = c; }
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long d) { this.durationMs = d; }
    public String getResult() { return result; }
    public void setResult(String r) { this.result = r; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String e) { this.errorMessage = e; }
}
