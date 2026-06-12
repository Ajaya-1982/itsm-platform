package com.itsm.workflow.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "workflow_transition")
public class TransitionDef extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private WorkflowDefinition workflow;

    @Column(name = "from_state", length = 128, nullable = false)
    private String fromState;

    @Column(name = "to_state", length = 128, nullable = false)
    private String toState;

    @Column(name = "event", length = 128)
    private String event;

    @Column(name = "guard_expression", columnDefinition = "TEXT")
    private String guardExpression;

    @Column(name = "guard_type", length = 20)
    private String guardType = "MVEL";  // MVEL, SPEL, GROOVY

    @Column(name = "actions", columnDefinition = "jsonb")
    private String actions;

    @Column(name = "label", length = 255)
    private String label;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected TransitionDef() {}

    public TransitionDef(String fromState, String toState,
                          WorkflowDefinition workflow, String tenantId) {
        super(tenantId);
        this.fromState = Objects.requireNonNull(fromState);
        this.toState = Objects.requireNonNull(toState);
        this.workflow = Objects.requireNonNull(workflow);
    }

    public WorkflowDefinition getWorkflow() { return workflow; }
    public void setWorkflow(WorkflowDefinition w) { this.workflow = w; }
    public String getFromState() { return fromState; }
    public void setFromState(String f) { this.fromState = f; }
    public String getToState() { return toState; }
    public void setToState(String t) { this.toState = t; }
    public String getEvent() { return event; }
    public void setEvent(String e) { this.event = e; }
    public String getGuardExpression() { return guardExpression; }
    public void setGuardExpression(String g) { this.guardExpression = g; }
    public String getGuardType() { return guardType; }
    public void setGuardType(String g) { this.guardType = g; }
    public String getActions() { return actions; }
    public void setActions(String a) { this.actions = a; }
    public String getLabel() { return label; }
    public void setLabel(String l) { this.label = l; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int o) { this.sortOrder = o; }
}
