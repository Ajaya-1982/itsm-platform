package com.itsm.metadata.application;

import com.itsm.metadata.domain.model.ColumnType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Command object for creating a new dynamic table.
 */
public record CreateTableCommand(
        @NotBlank String name,
        String label,
        String superClass,
        boolean isAbstract,
        boolean isExtendable,
        String displayField,
        @NotNull List<ColumnDef> columns
) {
    public record ColumnDef(
            @NotBlank String name,
            String label,
            @NotNull ColumnType columnType,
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
    ) {}
}
