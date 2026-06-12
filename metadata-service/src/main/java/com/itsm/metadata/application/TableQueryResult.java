package com.itsm.metadata.application;

import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import java.util.List;

/**
 * Read-model DTO returned by table queries.
 */
public record TableQueryResult(
        String sysId,
        String name,
        String label,
        String tenantId,
        String superClass,
        boolean isAbstract,
        boolean isExtendable,
        String displayField,
        List<ColumnResult> columns,
        List<String> hierarchy,
        List<String> children
) {
    public static TableQueryResult from(SysTable table, List<SysColumn> columns) {
        return new TableQueryResult(
                table.getSysId(),
                table.getName(),
                table.getLabel(),
                table.getTenantId(),
                table.getSuperClass(),
                table.isAbstract(),
                table.isExtendable(),
                table.getDisplayField(),
                columns != null
                        ? columns.stream().map(ColumnResult::from).toList()
                        : List.of(),
                List.of(),  // hierarchy — filled by caller
                List.of()   // children — filled by caller
        );
    }

    public TableQueryResult withHierarchy(List<String> hierarchy) {
        return new TableQueryResult(sysId, name, label, tenantId, superClass,
                isAbstract, isExtendable, displayField, columns, hierarchy, children);
    }

    public TableQueryResult withChildren(List<String> children) {
        return new TableQueryResult(sysId, name, label, tenantId, superClass,
                isAbstract, isExtendable, displayField, columns, hierarchy, children);
    }

    public record ColumnResult(
            String name,
            String label,
            String columnType,
            Integer maxLength,
            boolean isRequired,
            boolean isUnique,
            String defaultValue,
            boolean isIndexed,
            String choiceValues,
            String referenceTable,
            String nestedTypeDef,
            int colOrder,
            boolean isEncrypted
    ) {
        public static ColumnResult from(SysColumn col) {
            return new ColumnResult(
                    col.getName(), col.getLabel(),
                    col.getColumnType().name(), col.getMaxLength(),
                    col.isRequired(), col.isUnique(), col.getDefaultValue(),
                    col.isIndexed(), col.getChoiceValues(), col.getReferenceTable(),
                    col.getNestedTypeDef(), col.getColOrder(), col.isEncrypted());
        }
    }
}
