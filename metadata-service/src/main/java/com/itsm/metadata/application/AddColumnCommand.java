package com.itsm.metadata.application;

import com.itsm.metadata.domain.model.ColumnType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Command object for adding a column to an existing table.
 */
public record AddColumnCommand(
        @NotBlank String tableName,
        @NotBlank String columnName,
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
