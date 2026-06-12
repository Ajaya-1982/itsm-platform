package com.itsm.metadata.domain.service;

import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.infrastructure.MetadataRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class MetadataValidatorImpl implements MetadataValidator {

    private static final Set<String> RESERVED_NAMES = Set.of(
            "sys_id", "tenant_id", "sys_created_on", "sys_created_by",
            "sys_updated_on", "sys_updated_by", "sys_version", "table_name");

    private final MetadataRepository.SysTableRepo tableRepo;

    public MetadataValidatorImpl(MetadataRepository.SysTableRepo tableRepo) {
        this.tableRepo = tableRepo;
    }

    @Override
    public void validateTableName(String name, String tenantId) {
        if (name == null || name.isBlank()) {
            throw new com.itsm.common.exception.ValidationException("Table name is required");
        }
        if (!name.matches("^[a-zA-Z][a-zA-Z0-9_]{1,63}$")) {
            throw new com.itsm.common.exception.ValidationException(
                    "Invalid table name: '" + name + "'. Must match [a-zA-Z][a-zA-Z0-9_]{1,63}");
        }
    }

    @Override
    public void validateColumnName(String name) {
        if (name == null || name.isBlank()) {
            throw new com.itsm.common.exception.ValidationException("Column name is required");
        }
        if (RESERVED_NAMES.contains(name.toLowerCase())) {
            throw new com.itsm.common.exception.ValidationException(
                    "Column name '" + name + "' is reserved");
        }
        if (!name.matches("^[a-zA-Z][a-zA-Z0-9_]{0,63}$")) {
            throw new com.itsm.common.exception.ValidationException(
                    "Invalid column name: '" + name + "'");
        }
    }

    @Override
    public void validateInheritance(String childTable, String parentTable, String tenantId) {
        validateTableName(childTable, tenantId);
        validateTableName(parentTable, tenantId);
        validateNoCircularInheritance(childTable, parentTable, tenantId);
    }

    @Override
    public void validateNoCircularInheritance(String tableName, String proposedParent,
                                               String tenantId) {
        // Walk up from proposedParent — if we encounter tableName, it's circular
        String current = proposedParent;
        Set<String> visited = new HashSet<>();
        while (current != null && !current.isBlank()) {
            if (current.equals(tableName)) {
                throw new com.itsm.common.exception.ValidationException(
                        "Circular inheritance: '" + tableName + "' cannot extend '"
                        + proposedParent + "'");
            }
            if (!visited.add(current)) break; // safety valve
            String finalCurrent = current;
            current = tableRepo.findByNameAndTenantId(current, tenantId)
                    .map(SysTable::getSuperClass).orElse(null);
        }
    }

    @Override
    public void validateColumnType(SysColumn column) {
        ColumnType type = column.getColumnType();
        if (type == ColumnType.REFERENCE && (column.getReferenceTable() == null
                || column.getReferenceTable().isBlank())) {
            throw new com.itsm.common.exception.ValidationException(
                    "REFERENCE column '" + column.getName()
                    + "' requires referenceTable to be set");
        }
        if (type == ColumnType.CHOICE && (column.getChoiceValues() == null
                || column.getChoiceValues().isBlank())) {
            throw new com.itsm.common.exception.ValidationException(
                    "CHOICE column '" + column.getName()
                    + "' requires choiceValues to be set");
        }
    }

    @Override
    public void validateTableNameUniquePerTenant(String name, String tenantId) {
        if (tableRepo.existsByNameAndTenantId(name, tenantId)) {
            throw new com.itsm.common.exception.ValidationException(
                    "Table '" + name + "' already exists in tenant '" + tenantId + "'");
        }
    }

    @Override
    public void validateColumnDefinitions(List<SysColumn> columns) {
        if (columns == null || columns.isEmpty()) {
            throw new com.itsm.common.exception.ValidationException(
                    "At least one column is required");
        }
        Set<String> names = new HashSet<>();
        for (SysColumn col : columns) {
            validateColumnName(col.getName());
            validateColumnType(col);
            if (!names.add(col.getName().toLowerCase())) {
                throw new com.itsm.common.exception.ValidationException(
                        "Duplicate column name: '" + col.getName() + "'");
            }
        }
    }
}
