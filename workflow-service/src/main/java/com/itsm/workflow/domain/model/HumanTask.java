package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "human_task")
public class HumanTask extends TenantAwareEntity {

    @Column(name = "workflow_instance_id", length = 32, nullable = false)
    private String workflowInstanceId;

    @Column(name = "title", length = 255, nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "assigned_to", length = 128)
    private String assignedTo;

    @Column(name = "assigned_group", length = 128)
    private String assignedGroup;

    @Column(name = "form_definition", columnDefinition = "jsonb")
    private String formDefinition;

    @Column(name = "status", length = 20, nullable = false)
    private String status;  // NEW, QUEUED, CLAIMED, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED, ESCALATED

    @Column(name = "priority", nullable = false)
    private int priority;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(name = "claimed_at")
    private Instant claimedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_QUEUED = "QUEUED";
    public static final String STATUS_CLAIMED = "CLAIMED";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_ESCALATED = "ESCALATED";

    protected HumanTask() {}

    public HumanTask(String workflowInstanceId, String title, String tenantId) {
        super(tenantId);
        this.workflowInstanceId = Objects.requireNonNull(workflowInstanceId);
        this.title = Objects.requireNonNull(title);
        this.status = STATUS_QUEUED;
        this.priority = 3;
    }

    public String getWorkflowInstanceId() { return workflowInstanceId; }
    public void setWorkflowInstanceId(String w) { this.workflowInstanceId = w; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String a) { this.assignedTo = a; }
    public String getAssignedGroup() { return assignedGroup; }
    public void setAssignedGroup(String g) { this.assignedGroup = g; }
    public String getFormDefinition() { return formDefinition; }
    public void setFormDefinition(String f) { this.formDefinition = f; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public int getPriority() { return priority; }
    public void setPriority(int p) { this.priority = p; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant d) { this.dueDate = d; }
    public Instant getClaimedAt() { return claimedAt; }
    public void setClaimedAt(Instant c) { this.claimedAt = c; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant c) { this.completedAt = c; }
}
