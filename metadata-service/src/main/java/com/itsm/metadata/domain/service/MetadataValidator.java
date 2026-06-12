package com.itsm.metadata.domain.service;

import com.itsm.metadata.domain.model.SysColumn;

import java.util.List;

/**
 * Validates table and column definitions before they are persisted
 * and DDL is executed.
 * <p>
 * All validation is performed synchronously; if any rule fails,
 * an appropriate exception is thrown and no side effects occur.
 * </p>
 */
public interface MetadataValidator {

    void validateTableName(String name, String tenantId);

    void validateColumnName(String name);

    void validateInheritance(String childTable, String parentTable, String tenantId);

    void validateNoCircularInheritance(String tableName, String proposedParent, String tenantId);

    void validateColumnType(SysColumn column);

    void validateTableNameUniquePerTenant(String name, String tenantId);

    void validateColumnDefinitions(List<SysColumn> columns);
}
