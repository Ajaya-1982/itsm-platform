package com.itsm.scheduler.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "scheduled_job")
public class ScheduledJob extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "schedule", length = 100, nullable = false)
    private String schedule;  // cron expression, @once, @onEvent

    @Column(name = "execution_mode", length = 20, nullable = false)
    private String executionMode;

    @Column(name = "script", columnDefinition = "TEXT")
    private String script;

    @Column(name = "timeout_seconds", nullable = false)
    private int timeoutSeconds = 300;

    @Column(name = "retry_policy", columnDefinition = "jsonb")
    private String retryPolicy;

    @Column(name = "condition_expression", columnDefinition = "TEXT")
    private String conditionExpression;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "tenant_scope", length = 10, nullable = false)
    private String tenantScope = "ISOLATED";  // ISOLATED or SHARED

    public static final String SYNC = "SYNC";
    public static final String ASYNC = "ASYNC";
    public static final String BATCH = "BATCH";
    public static final String SINGLETON = "SINGLETON";
    public static final String FANOUT = "FANOUT";
    public static final String WORKFLOW = "WORKFLOW";
    public static final String PIPELINE = "PIPELINE";

    public static final String SCOPE_ISOLATED = "ISOLATED";
    public static final String SCOPE_SHARED = "SHARED";

    protected ScheduledJob() {}

    public ScheduledJob(String name, String schedule, String executionMode, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.schedule = Objects.requireNonNull(schedule);
        this.executionMode = Objects.requireNonNull(executionMode);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String s) { this.schedule = s; }
    public String getExecutionMode() { return executionMode; }
    public void setExecutionMode(String e) { this.executionMode = e; }
    public String getScript() { return script; }
    public void setScript(String s) { this.script = s; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int t) { this.timeoutSeconds = t; }
    public String getRetryPolicy() { return retryPolicy; }
    public void setRetryPolicy(String r) { this.retryPolicy = r; }
    public String getConditionExpression() { return conditionExpression; }
    public void setConditionExpression(String c) { this.conditionExpression = c; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
    public String getTenantScope() { return tenantScope; }
    public void setTenantScope(String s) { this.tenantScope = s; }
}
