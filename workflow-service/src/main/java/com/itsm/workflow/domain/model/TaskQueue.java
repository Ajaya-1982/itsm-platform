package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * A logical queue for grouping and distributing human tasks.
 * <p>
 * Each queue belongs to a tenant group.  Task distribution strategies
 * control how unclaimed tasks are offered to group members.
 * </p>
 */
@Entity
@Table(name = "task_queue")
public class TaskQueue extends TenantAwareEntity {

    @Column(name = "group_id", length = 32, nullable = false)
    private String groupId;

    @Column(name = "group_name", length = 128, nullable = false)
    private String groupName;

    @Column(name = "assignment_strategy", length = 30, nullable = false)
    private String assignmentStrategy;

    @Column(name = "max_tasks_per_user", nullable = false)
    private int maxTasksPerUser = 10;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String STRATEGY_FIRST_AVAILABLE = "FIRST_AVAILABLE";
    public static final String STRATEGY_ROUND_ROBIN = "ROUND_ROBIN";
    public static final String STRATEGY_LOAD_BALANCED = "LOAD_BALANCED";
    public static final String STRATEGY_SKILL_BASED = "SKILL_BASED";

    protected TaskQueue() {}

    public TaskQueue(String groupId, String groupName, String assignmentStrategy,
                      String tenantId) {
        super(tenantId);
        this.groupId = Objects.requireNonNull(groupId);
        this.groupName = Objects.requireNonNull(groupName);
        this.assignmentStrategy = Objects.requireNonNull(assignmentStrategy);
    }

    public String getGroupId() { return groupId; }
    public void setGroupId(String g) { this.groupId = g; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String g) { this.groupName = g; }
    public String getAssignmentStrategy() { return assignmentStrategy; }
    public void setAssignmentStrategy(String s) { this.assignmentStrategy = s; }
    public int getMaxTasksPerUser() { return maxTasksPerUser; }
    public void setMaxTasksPerUser(int m) { this.maxTasksPerUser = m; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
