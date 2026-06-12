package com.itsm.metadata.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Custom index definition for a dynamic table.
 * <p>
 * Supports BTREE (default), GIN (for JSONB / full-text), and GIST
 * (for geometric / geographic data).  The columns field is stored as
 * a JSON array.
 * </p>
 */
@Entity
@Table(name = "sys_index")
public class SysIndex extends TenantAwareEntity {

    /** The dynamic table this index belongs to. */
    @Column(name = "table_name", length = 255, nullable = false)
    private String tableName;

    /** JSON array of column names. */
    @Column(name = "columns", columnDefinition = "jsonb", nullable = false)
    private String columns;

    /** Index type: BTREE, GIN, or GIST. */
    @Column(name = "index_type", length = 50, nullable = false)
    private String indexType;

    /** When true, the index enforces uniqueness. */
    @Column(name = "is_unique", nullable = false)
    private boolean isUnique;

    // ─── Well-known types ──────────────────────────────────────────

    public static final String BTREE = "BTREE";
    public static final String GIN = "GIN";
    public static final String GIST = "GIST";

    // ─── Constructors ──────────────────────────────────────────────

    protected SysIndex() {}

    public SysIndex(String tableName, String columns, String indexType,
                    boolean isUnique, String tenantId) {
        super(tenantId);
        this.tableName = Objects.requireNonNull(tableName);
        this.columns = Objects.requireNonNull(columns);
        this.indexType = Objects.requireNonNull(indexType);
        this.isUnique = isUnique;
    }

    // ─── Accessors ─────────────────────────────────────────────────

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getColumns() { return columns; }
    public void setColumns(String columns) { this.columns = columns; }

    public String getIndexType() { return indexType; }
    public void setIndexType(String indexType) { this.indexType = indexType; }

    public boolean isUnique() { return isUnique; }
    public void setUnique(boolean unique) { isUnique = unique; }
}
