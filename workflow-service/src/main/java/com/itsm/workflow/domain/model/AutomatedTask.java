package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * An automated (script-driven) task within a workflow.
 * <p>
 * Unlike human tasks, automated tasks execute immediately or on a
 * schedule without user interaction.
 * </p>
 */
@Entity
@Table(name = "automated_task")
public class AutomatedTask extends TenantAwareEntity {

    @Column(name = "workflow_instance_id", length = 32, nullable = false)
    private String workflowInstanceId;

    @Column(name = "execution_mode", length = 20, nullable = false)
    private String executionMode;  // SYNC, ASYNC, SCHEDULED

    @Column(name = "script", columnDefinition = "TEXT")
    private String script;

    @Column(name = "timeout_seconds")
    private int timeoutSeconds = 300;

    @Column(name = "retry_policy", columnDefinition = "jsonb")
    private String retryPolicy;  // {"maxRetries":3,"backoffMultiplier":2,"initialDelaySeconds":5}

    @Column(name = "status", length = 20, nullable = false)
    private String status;  // PENDING, RUNNING, COMPLETED, FAILED, TIMED_OUT

    public static final String MODE_SYNC = "SYNC";
    public static final String MODE_ASYNC = "ASYNC";
    public static final String MODE_SCHEDULED = "SCHEDULED";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    protected AutomatedTask() {}

    public AutomatedTask(String workflowInstanceId, String executionMode,
                          String script, String tenantId) {
        super(tenantId);
        this.workflowInstanceId = Objects.requireNonNull(workflowInstanceId);
        this.executionMode = Objects.requireNonNull(executionMode);
        this.script = script;
        this.status = STATUS_PENDING;
    }

    public String getWorkflowInstanceId() { return workflowInstanceId; }
    public void setWorkflowInstanceId(String w) { this.workflowInstanceId = w; }
    public String getExecutionMode() { return executionMode; }
    public void setExecutionMode(String e) { this.executionMode = e; }
    public String getScript() { return script; }
    public void setScript(String s) { this.script = s; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int t) { this.timeoutSeconds = t; }
    public String getRetryPolicy() { return retryPolicy; }
    public void setRetryPolicy(String r) { this.retryPolicy = r; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
}
