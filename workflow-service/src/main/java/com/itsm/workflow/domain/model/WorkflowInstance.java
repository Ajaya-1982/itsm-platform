package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "workflow_instance")
public class WorkflowInstance extends TenantAwareEntity {

    @Column(name = "workflow_name", length = 128, nullable = false)
    private String workflowName;

    @Column(name = "record_id", length = 32, nullable = false)
    private String recordId;

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "current_state", length = 128, nullable = false)
    private String currentState;

    @Column(name = "state_history", columnDefinition = "jsonb")
    private String stateHistory;

    @Column(name = "context", columnDefinition = "jsonb")
    private String context;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "suspended_at")
    private Instant suspendedAt;

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_SUSPENDED = "SUSPENDED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    protected WorkflowInstance() {}

    public WorkflowInstance(String workflowName, String recordId,
                             String tableName, String initialState,
                             String tenantId) {
        super(tenantId);
        this.workflowName = Objects.requireNonNull(workflowName);
        this.recordId = Objects.requireNonNull(recordId);
        this.tableName = Objects.requireNonNull(tableName);
        this.currentState = Objects.requireNonNull(initialState);
        this.status = STATUS_ACTIVE;
        this.startedAt = Instant.now();
    }

    public boolean isActive() { return STATUS_ACTIVE.equals(status); }

    public String getWorkflowName() { return workflowName; }
    public void setWorkflowName(String w) { this.workflowName = w; }
    public String getRecordId() { return recordId; }
    public void setRecordId(String r) { this.recordId = r; }
    public String getTableName() { return tableName; }
    public void setTableName(String t) { this.tableName = t; }
    public String getCurrentState() { return currentState; }
    public void setCurrentState(String s) { this.currentState = s; }
    public String getStateHistory() { return stateHistory; }
    public void setStateHistory(String h) { this.stateHistory = h; }
    public String getContext() { return context; }
    public void setContext(String c) { this.context = c; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant s) { this.startedAt = s; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant c) { this.completedAt = c; }
    public Instant getSuspendedAt() { return suspendedAt; }
    public void setSuspendedAt(Instant s) { this.suspendedAt = s; }
}
