package com.itsm.rule.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "business_rule")
public class Rule extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "execution_order", nullable = false)
    private int executionOrder;

    @Column(name = "trigger_type", length = 20, nullable = false)
    private String triggerType;

    @Column(name = "condition_expression", columnDefinition = "TEXT")
    private String conditionExpression;

    @Column(name = "actions", columnDefinition = "jsonb")
    private String actions;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    public static final String BEFORE_INSERT = "BEFORE_INSERT";
    public static final String AFTER_INSERT = "AFTER_INSERT";
    public static final String BEFORE_UPDATE = "BEFORE_UPDATE";
    public static final String AFTER_UPDATE = "AFTER_UPDATE";
    public static final String BEFORE_DELETE = "BEFORE_DELETE";
    public static final String AFTER_DELETE = "AFTER_DELETE";
    public static final String ON_QUERY = "ON_QUERY";

    protected Rule() {}

    public Rule(String name, String tableName, String triggerType, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.tableName = Objects.requireNonNull(tableName);
        this.triggerType = Objects.requireNonNull(triggerType);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getTableName() { return tableName; }
    public void setTableName(String t) { this.tableName = t; }
    public int getExecutionOrder() { return executionOrder; }
    public void setExecutionOrder(int o) { this.executionOrder = o; }
    public String getTriggerType() { return triggerType; }
    public void setTriggerType(String t) { this.triggerType = t; }
    public String getConditionExpression() { return conditionExpression; }
    public void setConditionExpression(String c) { this.conditionExpression = c; }
    public String getActions() { return actions; }
    public void setActions(String a) { this.actions = a; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String e) { this.errorMessage = e; }
}
