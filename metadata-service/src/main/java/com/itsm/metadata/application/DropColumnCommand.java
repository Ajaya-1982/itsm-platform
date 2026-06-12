package com.itsm.metadata.application;

import jakarta.validation.constraints.NotBlank;

/**
 * Command object for dropping a column from a table.
 */
public record DropColumnCommand(
        @NotBlank String tableName,
        @NotBlank String columnName
) {}
