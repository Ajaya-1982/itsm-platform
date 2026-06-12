package com.itsm.scheduler.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "job_execution")
public class JobExecution extends TenantAwareEntity {

    @Column(name = "job_name", length = 128, nullable = false)
    private String jobName;

    @Column(name = "trigger_type", length = 20, nullable = false)
    private String triggerType;  // CRON, ADHOC, EVENT

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "output_summary", columnDefinition = "jsonb")
    private String outputSummary;

    public static final String PENDING = "PENDING";
    public static final String RUNNING = "RUNNING";
    public static final String COMPLETED = "COMPLETED";
    public static final String FAILED = "FAILED";
    public static final String TIMED_OUT = "TIMED_OUT";

    protected JobExecution() {}

    public JobExecution(String jobName, String triggerType, String tenantId) {
        super(tenantId);
        this.jobName = Objects.requireNonNull(jobName);
        this.triggerType = Objects.requireNonNull(triggerType);
        this.status = PENDING;
    }

    public String getJobName() { return jobName; }
    public void setJobName(String j) { this.jobName = j; }
    public String getTriggerType() { return triggerType; }
    public void setTriggerType(String t) { this.triggerType = t; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant s) { this.startedAt = s; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant c) { this.completedAt = c; }
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long d) { this.durationMs = d; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String e) { this.errorMessage = e; }
    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int r) { this.retryCount = r; }
    public String getOutputSummary() { return outputSummary; }
    public void setOutputSummary(String o) { this.outputSummary = o; }
}
