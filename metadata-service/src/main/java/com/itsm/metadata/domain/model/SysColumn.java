package com.itsm.metadata.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Column definition within a dynamic table.
 * <p>
 * Describes a single field: its name, data type, constraints, and
 * type-specific configuration (choice values, reference target,
 * nested type definition).
 * </p>
 */
@Entity
@Table(name = "sys_column")
public class SysColumn extends TenantAwareEntity {

    /** Owning table. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private SysTable table;

    /** Column name (e.g. "priority", "assigned_to"). */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /** Human-readable label. */
    @Column(name = "label", length = 255)
    private String label;

    /** Data type. */
    @Enumerated(EnumType.STRING)
    @Column(name = "col_type", length = 50, nullable = false)
    private ColumnType columnType;

    /** Maximum length (for STRING type). */
    @Column(name = "max_length")
    private Integer maxLength;

    /** When true, the column cannot be null. */
    @Column(name = "is_required", nullable = false)
    private boolean isRequired;

    /** When true, values must be unique across the table. */
    @Column(name = "is_unique", nullable = false)
    private boolean isUnique;

    /** Default value expression (e.g. "CURRENT_TIMESTAMP", "42"). */
    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    /** When true, a BTREE index is automatically created. */
    @Column(name = "is_indexed", nullable = false)
    private boolean isIndexed;

    /** JSON array of allowed values for CHOICE type. */
    @Column(name = "choice_values", columnDefinition = "jsonb")
    private String choiceValues;

    /** Target table name for REFERENCE type. */
    @Column(name = "reference_table", length = 255)
    private String referenceTable;

    /** Type definition identifier for NESTED_OBJECT / NESTED_ARRAY. */
    @Column(name = "nested_type_def", length = 255)
    private String nestedTypeDef;

    /** Display ordering (lower = earlier). */
    @Column(name = "col_order", nullable = false)
    private int colOrder;

    /** When true, values are encrypted at rest. */
    @Column(name = "is_encrypted", nullable = false)
    private boolean isEncrypted;

    // ─── Constructors ──────────────────────────────────────────────

    protected SysColumn() {
        // JPA
    }

    public SysColumn(String name, ColumnType columnType, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.columnType = Objects.requireNonNull(columnType, "columnType must not be null");
    }

    // ─── Domain methods ────────────────────────────────────────────

    public String toDdlFragment() {
        StringBuilder sb = new StringBuilder();
        sb.append("\"").append(name).append("\" ");
        sb.append(columnType.toSqlType(maxLength));

        if (isRequired) sb.append(" NOT NULL");
        if (defaultValue != null && !defaultValue.isBlank()) {
            sb.append(" DEFAULT ").append(defaultValue);
        }
        return sb.toString();
    }

    // ─── Accessors ─────────────────────────────────────────────────

    public SysTable getTable() { return table; }
    public void setTable(SysTable table) { this.table = table; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public ColumnType getColumnType() { return columnType; }
    public void setColumnType(ColumnType columnType) { this.columnType = columnType; }

    public Integer getMaxLength() { return maxLength; }
    public void setMaxLength(Integer maxLength) { this.maxLength = maxLength; }

    public boolean isRequired() { return isRequired; }
    public void setRequired(boolean required) { isRequired = required; }

    public boolean isUnique() { return isUnique; }
    public void setUnique(boolean unique) { isUnique = unique; }

    public String getDefaultValue() { return defaultValue; }
    public void setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; }

    public boolean isIndexed() { return isIndexed; }
    public void setIndexed(boolean indexed) { isIndexed = indexed; }

    public String getChoiceValues() { return choiceValues; }
    public void setChoiceValues(String choiceValues) { this.choiceValues = choiceValues; }

    public String getReferenceTable() { return referenceTable; }
    public void setReferenceTable(String referenceTable) { this.referenceTable = referenceTable; }

    public String getNestedTypeDef() { return nestedTypeDef; }
    public void setNestedTypeDef(String nestedTypeDef) { this.nestedTypeDef = nestedTypeDef; }

    public int getColOrder() { return colOrder; }
    public void setColOrder(int colOrder) { this.colOrder = colOrder; }

    public boolean isEncrypted() { return isEncrypted; }
    public void setEncrypted(boolean encrypted) { isEncrypted = encrypted; }

    // ─── Object contract ───────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SysColumn that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, that.name)
                && Objects.equals(table != null ? table.getSysId() : null,
                                  that.table != null ? that.table.getSysId() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name,
                            table != null ? table.getSysId() : null);
    }

    @Override
    public String toString() {
        return "SysColumn{name=" + name + ", type=" + columnType
                + ", tenant=" + getTenantId() + "}";
    }
}
