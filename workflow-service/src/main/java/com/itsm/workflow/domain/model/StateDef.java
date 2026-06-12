package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "workflow_state")
public class StateDef extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private WorkflowDefinition workflow;

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "state_type", length = 20, nullable = false)
    private String stateType;  // NORMAL, INITIAL, FINAL, CHOICE, PARALLEL, HISTORY, TASK

    @Column(name = "on_entry", columnDefinition = "jsonb")
    private String onEntry;

    @Column(name = "on_exit", columnDefinition = "jsonb")
    private String onExit;

    @Column(name = "sla_ref", length = 128)
    private String slaRef;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public static final String TYPE_NORMAL = "NORMAL";
    public static final String TYPE_INITIAL = "INITIAL";
    public static final String TYPE_FINAL = "FINAL";
    public static final String TYPE_CHOICE = "CHOICE";
    public static final String TYPE_PARALLEL = "PARALLEL";
    public static final String TYPE_HISTORY = "HISTORY";
    public static final String TYPE_TASK = "TASK";

    protected StateDef() {}

    public StateDef(String name, String stateType, WorkflowDefinition workflow,
                     String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.stateType = Objects.requireNonNull(stateType);
        this.workflow = Objects.requireNonNull(workflow);
    }

    public boolean isFinal() { return TYPE_FINAL.equals(stateType); }
    public boolean isChoice() { return TYPE_CHOICE.equals(stateType); }
    public boolean isParallel() { return TYPE_PARALLEL.equals(stateType); }

    public WorkflowDefinition getWorkflow() { return workflow; }
    public void setWorkflow(WorkflowDefinition w) { this.workflow = w; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getStateType() { return stateType; }
    public void setStateType(String t) { this.stateType = t; }
    public String getOnEntry() { return onEntry; }
    public void setOnEntry(String e) { this.onEntry = e; }
    public String getOnExit() { return onExit; }
    public void setOnExit(String e) { this.onExit = e; }
    public String getSlaRef() { return slaRef; }
    public void setSlaRef(String s) { this.slaRef = s; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int o) { this.sortOrder = o; }
}
