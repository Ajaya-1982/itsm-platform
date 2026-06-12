package com.itsm.metadata.application;

import jakarta.validation.constraints.NotBlank;

/**
 * Command object for altering an existing dynamic table.
 */
public record AlterTableCommand(
        @NotBlank String tableName,
        String newLabel,
        String newDisplayField,
        boolean setAbstract,
        boolean setExtendable
) {}
