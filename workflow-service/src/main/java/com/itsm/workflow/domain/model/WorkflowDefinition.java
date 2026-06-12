package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.*;

/**
 * A workflow definition — the blueprint for a state machine.
 * <p>
 * Defines the states, transitions, and initial state for a process
 * attached to a dynamic table.  Every record in that table can have
 * an associated workflow instance.
 * </p>
 */
@Entity
@Table(name = "workflow_definition")
public class WorkflowDefinition extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "description", length = 1000)
    private String description;

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    private List<StateDef> states = new ArrayList<>();

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    private List<TransitionDef> transitions = new ArrayList<>();

    @Column(name = "initial_state", length = 128, nullable = false)
    private String initialState;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "version", nullable = false)
    private int version = 1;

    protected WorkflowDefinition() {}

    public WorkflowDefinition(String name, String tableName,
                               String initialState, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.tableName = Objects.requireNonNull(tableName);
        this.initialState = Objects.requireNonNull(initialState);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getTableName() { return tableName; }
    public void setTableName(String t) { this.tableName = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public List<StateDef> getStates() { return states; }
    public void setStates(List<StateDef> s) { this.states = s; }
    public List<TransitionDef> getTransitions() { return transitions; }
    public void setTransitions(List<TransitionDef> t) { this.transitions = t; }
    public String getInitialState() { return initialState; }
    public void setInitialState(String s) { this.initialState = s; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
    public int getVersion() { return version; }
    public void setVersion(int v) { this.version = v; }
}
