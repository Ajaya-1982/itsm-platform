package com.itsm.metadata.domain.service;

import com.itsm.common.model.PagedResult;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;

import java.util.List;
import java.util.Optional;

/**
 * Primary domain service for managing the dynamic table catalog.
 * <p>
 * Every operation is tenant-scoped — tables and columns are always
 * resolved within the context of the current tenant.  Platform
 * administrators can query across tenants via dedicated admin
 * endpoints.
 * </p>
 */
public interface MetadataService {

    // ── Table lifecycle ────────────────────────────────────────────

    /**
     * Creates a new dynamic table and persists its metadata.
     * DDL is executed synchronously so the table is immediately
     * available for CRUD operations.
     */
    SysTable createTable(SysTable definition, List<SysColumn> columns);

    /**
     * Alters an existing table's metadata and executes the
     * corresponding DDL (ADD COLUMN, ALTER COLUMN, etc.).
     */
    SysTable alterTable(String tableName, AlterTableCommand command);

    /**
     * Drops a table — removes metadata rows and executes DROP TABLE.
     * Fails if the table has child tables that are not also being dropped.
     */
    void deleteTable(String tableName);

    // ── Column management ──────────────────────────────────────────

    SysColumn addColumn(String tableName, SysColumn columnDef);

    void dropColumn(String tableName, String columnName);

    // ── Queries ────────────────────────────────────────────────────

    TableMetadata getTableMetadata(String tableName);

    List<SysTable> getAllTables();

    List<SysTable> getAllTablesForTenant(String tenantId);

    Optional<SysTable> findTableByName(String tableName);

    // ── Inheritance ────────────────────────────────────────────────

    /**
     * Returns the full inheritance chain from child to root ancestor.
     */
    List<String> getTableHierarchy(String tableName);

    boolean isChildOf(String childTable, String parentTable);

    // ── Tenant schema management ───────────────────────────────────

    List<SysTable> cloneSchema(String sourceTenant, String targetTenant,
                                List<String> tablesToClone);

    // ── Alter command (inner type) ──────────────────────────────────

    record AlterTableCommand(
            String newLabel,
            String newDisplayField,
            boolean setAbstract,
            boolean setExtendable
    ) {}
}
