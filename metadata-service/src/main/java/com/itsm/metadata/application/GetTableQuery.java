package com.itsm.metadata.application;

import jakarta.validation.constraints.NotBlank;

/**
 * Query object for fetching table metadata.
 */
public record GetTableQuery(
        @NotBlank String tableName,
        boolean includeColumns,
        boolean includeHierarchy,
        boolean includeChildren
) {
    public GetTableQuery(String tableName) {
        this(tableName, true, false, false);
    }
}
