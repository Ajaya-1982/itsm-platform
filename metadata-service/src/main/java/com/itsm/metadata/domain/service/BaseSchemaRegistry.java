package com.itsm.metadata.domain.service;

import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import java.util.List;
import java.util.Map;

/**
 * Registry of platform-standard table definitions that every tenant
 * receives during provisioning.
 * <p>
 * The base schema is versioned so that as the platform evolves,
 * new tenants get the latest definitions and existing tenants can
 * opt into schema upgrades.
 * </p>
 */
public interface BaseSchemaRegistry {

    /**
     * Returns the current base schema version.
     */
    int getCurrentVersion();

    /**
     * Returns the standard table definitions for a new tenant.
     * Keyed by table name (e.g. "task" → SysTable + columns).
     */
    Map<String, List<SysColumn>> getBaseSchema();

    /**
     * Returns a single standard table definition, or empty if not
     * part of the base schema.
     */
    List<SysColumn> getBaseTableDefinition(String tableName);

    /**
     * Returns the difference between two schema versions — what
     * tables and columns were added, changed, or removed.
     */
    SchemaDiff diff(int fromVersion, int toVersion);

    record SchemaDiff(
            List<String> addedTables,
            List<String> removedTables,
            Map<String, List<String>> addedColumns,    // table → column names
            Map<String, List<String>> changedColumns   // table → column names
    ) {}
}
