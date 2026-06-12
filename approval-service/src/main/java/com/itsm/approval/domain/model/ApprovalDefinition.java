package com.itsm.approval.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "approval_definition")
public class ApprovalDefinition extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    @Column(name = "levels", columnDefinition = "jsonb", nullable = false)
    private String levels;  // JSON array of ApprovalLevel

    @Column(name = "strategy", length = 20, nullable = false)
    private String strategy;  // ANY, ALL, MAJORITY, FIRST_RESPONSE, WEIGHTED, CONSENSUS

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String ANY = "ANY";
    public static final String ALL = "ALL";
    public static final String MAJORITY = "MAJORITY";
    public static final String FIRST_RESPONSE = "FIRST_RESPONSE";
    public static final String WEIGHTED = "WEIGHTED";
    public static final String CONSENSUS = "CONSENSUS";

    protected ApprovalDefinition() {}

    public ApprovalDefinition(String name, String tableName, String strategy,
                               String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.tableName = Objects.requireNonNull(tableName);
        this.strategy = Objects.requireNonNull(strategy);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getTableName() { return tableName; }
    public void setTableName(String t) { this.tableName = t; }
    public String getLevels() { return levels; }
    public void setLevels(String l) { this.levels = l; }
    public String getStrategy() { return strategy; }
    public void setStrategy(String s) { this.strategy = s; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
