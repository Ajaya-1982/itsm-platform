package com.itsm.metadata.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable snapshot of a complete table definition — the table itself
 * plus all its columns and an optional parent metadata reference.
 * <p>
 * This is the primary transfer object between the metadata service
 * and consumers such as the record service and the DDL executor.
 * </p>
 */
public final class TableMetadata implements ValueObject {

    private final SysTable table;
    private final List<SysColumn> columns;
    private final TableMetadata parent;

    public TableMetadata(SysTable table, List<SysColumn> columns) {
        this(table, columns, null);
    }

    public TableMetadata(SysTable table, List<SysColumn> columns, TableMetadata parent) {
        this.table = Objects.requireNonNull(table, "table must not be null");
        this.columns = Collections.unmodifiableList(
                columns != null ? List.copyOf(columns) : Collections.emptyList());
        this.parent = parent;
    }

    public SysTable table() { return table; }
    public List<SysColumn> columns() { return columns; }
    public TableMetadata parent() { return parent; }
    public String tableName() { return table.getName(); }

    /**
     * Returns all columns including those inherited from parent tables.
     */
    public List<SysColumn> allColumns() {
        if (parent == null) return columns;
        List<SysColumn> inherited = new java.util.ArrayList<>(parent.allColumns());
        inherited.addAll(columns);
        return Collections.unmodifiableList(inherited);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TableMetadata that)) return false;
        return Objects.equals(table.getSysId(), that.table.getSysId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(table.getSysId());
    }

    @Override
    public String toString() {
        return "TableMetadata{name=" + table.getName()
                + ", columns=" + columns.size()
                + ", parent=" + (parent != null ? parent.tableName() : "none") + "}";
    }
}
