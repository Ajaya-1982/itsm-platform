package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Row-level security filter that translates a DSL expression into
 * a SQL WHERE clause fragment injected into dynamic-table queries.
 * <p>
 * Example DSL: {@code "assignmentGroup in user.groups"}<br>
 * SQL: {@code assignment_group = ANY(?)} with the user's groups as parameter.
 * </p>
 */
@Entity
@Table(name = "itsm_row_level_filter")
public class RowLevelFilter extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "target_table", length = 255, nullable = false)
    private String targetTable;

    @Column(name = "operation", length = 32, nullable = false)
    private String operation;  // READ, WRITE, DELETE

    @Column(name = "dsl_expression", columnDefinition = "TEXT", nullable = false)
    private String dslExpression;

    @Column(name = "sql_fragment", columnDefinition = "TEXT")
    private String sqlFragment;  // Pre-compiled SQL WHERE clause fragment

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "priority", nullable = false)
    private int priority;

    protected RowLevelFilter() {}

    public RowLevelFilter(String name, String targetTable, String operation,
                           String dslExpression, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.targetTable = Objects.requireNonNull(targetTable);
        this.operation = Objects.requireNonNull(operation);
        this.dslExpression = Objects.requireNonNull(dslExpression);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public String getTargetTable() { return targetTable; }
    public void setTargetTable(String tt) { this.targetTable = tt; }

    public String getOperation() { return operation; }
    public void setOperation(String op) { this.operation = op; }

    public String getDslExpression() { return dslExpression; }
    public void setDslExpression(String de) { this.dslExpression = de; }

    public String getSqlFragment() { return sqlFragment; }
    public void setSqlFragment(String sf) { this.sqlFragment = sf; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }

    public int getPriority() { return priority; }
    public void setPriority(int p) { this.priority = p; }
}
