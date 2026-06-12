package com.itsm.metadata.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Defines a relationship between two dynamic tables.
 * <p>
 * Relationships are used for referential integrity, UI navigation,
 * and query optimisation.  They are stored in {@code sys_relationship}
 * and consulted when displaying related lists or building join queries.
 * </p>
 */
@Entity
@Table(name = "sys_relationship")
public class SysRelationship extends TenantAwareEntity {

    /** Logical name for this relationship (e.g. "incident_tasks"). */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /** The parent (one) side of the relationship (e.g. "incident"). */
    @Column(name = "parent_table", length = 255, nullable = false)
    private String parentTable;

    /** The child (many) side of the relationship (e.g. "task"). */
    @Column(name = "child_table", length = 255, nullable = false)
    private String childTable;

    /** Relationship cardinality type. */
    @Column(name = "relationship_type", length = 50, nullable = false)
    private String relationshipType;

    // ─── Well-known types ──────────────────────────────────────────

    public static final String ONE_TO_ONE = "ONE_TO_ONE";
    public static final String ONE_TO_MANY = "ONE_TO_MANY";
    public static final String MANY_TO_MANY = "MANY_TO_MANY";

    // ─── Constructors ──────────────────────────────────────────────

    protected SysRelationship() {}

    public SysRelationship(String name, String parentTable, String childTable,
                           String relationshipType, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.parentTable = Objects.requireNonNull(parentTable);
        this.childTable = Objects.requireNonNull(childTable);
        this.relationshipType = Objects.requireNonNull(relationshipType);
    }

    // ─── Accessors ─────────────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getParentTable() { return parentTable; }
    public void setParentTable(String parentTable) { this.parentTable = parentTable; }

    public String getChildTable() { return childTable; }
    public void setChildTable(String childTable) { this.childTable = childTable; }

    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
}
