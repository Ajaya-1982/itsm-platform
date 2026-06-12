package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * ABAC (Attribute-Based Access Control) policy.
 * <p>
 * Policies evaluate attributes of the user, resource, and environment
 * to make access decisions.  The condition is an MVEL expression that
 * returns true when access should be granted.
 * </p>
 */
@Entity
@Table(name = "itsm_policy")
public class Policy extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "priority", nullable = false)
    private int priority;

    @Column(name = "effect", length = 10, nullable = false)
    private String effect;  // ALLOW or DENY

    @Column(name = "condition_expression", columnDefinition = "TEXT", nullable = false)
    private String conditionExpression;

    @Column(name = "target_table", length = 255)
    private String targetTable;

    @Column(name = "target_operation", length = 32)
    private String targetOperation;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String ALLOW = "ALLOW";
    public static final String DENY = "DENY";

    protected Policy() {}

    public Policy(String name, String effect, String condition, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.effect = Objects.requireNonNull(effect);
        this.conditionExpression = Objects.requireNonNull(condition);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public int getPriority() { return priority; }
    public void setPriority(int p) { this.priority = p; }

    public String getEffect() { return effect; }
    public void setEffect(String e) { this.effect = e; }

    public String getConditionExpression() { return conditionExpression; }
    public void setConditionExpression(String ce) { this.conditionExpression = ce; }

    public String getTargetTable() { return targetTable; }
    public void setTargetTable(String tt) { this.targetTable = tt; }

    public String getTargetOperation() { return targetOperation; }
    public void setTargetOperation(String to) { this.targetOperation = to; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }

    public boolean isAllow() { return ALLOW.equals(effect); }
    public boolean isDeny() { return DENY.equals(effect); }
}
