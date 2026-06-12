package com.itsm.metadata.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Dynamic table definition — the "table of tables."
 * <p>
 * Every user-defined table in the platform has a row in {@code sys_table}.
 * Together with {@link SysColumn}, this is the foundation of the
 * metadata-driven architecture: tables are created at runtime via DDL
 * generation, not compile-time JPA entities.
 * </p>
 */
@Entity
@Table(name = "sys_table")
public class SysTable extends TenantAwareEntity {

    /** Logical table name (e.g. "incident", "change_request"). */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /** Human-readable display label (e.g. "Incident", "変更要求"). */
    @Column(name = "label", length = 255)
    private String label;

    /** Parent table for inheritance (e.g. "task"). Null for root tables. */
    @Column(name = "super_class", length = 255)
    private String superClass;

    /** When true, the table cannot have records directly — only children can. */
    @Column(name = "is_abstract", nullable = false)
    private boolean isAbstract;

    /** When true, other tables can extend this table. */
    @Column(name = "is_extendable", nullable = false)
    private boolean isExtendable = true;

    /** Column name used as the primary display value in lists and references. */
    @Column(name = "display_field", length = 255)
    private String displayField;

    /** Optional dedicated audit table name (defaults to tableName + "_audit"). */
    @Column(name = "audit_table", length = 255)
    private String auditTable;

    /** Columns belonging to this table. */
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SysColumn> columns = new ArrayList<>();

    // ─── Constructors ──────────────────────────────────────────────

    protected SysTable() {
        // JPA
    }

    public SysTable(String name, String label, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.label = label;
    }

    // ─── Domain methods ────────────────────────────────────────────

    public SysTable addColumn(SysColumn column) {
        column.setTable(this);
        this.columns.add(column);
        return this;
    }

    public SysTable removeColumn(SysColumn column) {
        this.columns.remove(column);
        column.setTable(null);
        return this;
    }

    public boolean isRoot() {
        return superClass == null || superClass.isBlank();
    }

    // ─── Accessors ─────────────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getSuperClass() { return superClass; }
    public void setSuperClass(String superClass) { this.superClass = superClass; }

    public boolean isAbstract() { return isAbstract; }
    public void setAbstract(boolean isAbstract) { this.isAbstract = isAbstract; }

    public boolean isExtendable() { return isExtendable; }
    public void setExtendable(boolean isExtendable) { this.isExtendable = isExtendable; }

    public String getDisplayField() { return displayField; }
    public void setDisplayField(String displayField) { this.displayField = displayField; }

    public String getAuditTable() { return auditTable; }
    public void setAuditTable(String auditTable) { this.auditTable = auditTable; }

    public List<SysColumn> getColumns() { return columns; }
    public void setColumns(List<SysColumn> columns) { this.columns = columns; }

    // ─── Object contract ───────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SysTable that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, that.name)
                && Objects.equals(getTenantId(), that.getTenantId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, getTenantId());
    }

    @Override
    public String toString() {
        return "SysTable{name=" + name + ", tenant=" + getTenantId()
                + ", columns=" + columns.size() + "}";
    }
}
