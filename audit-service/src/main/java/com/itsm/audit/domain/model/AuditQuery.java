package com.itsm.audit.domain.model;

import java.time.Instant;

/**
 * Query parameters for searching the audit trail — tenant-scoped.
 */
public record AuditQuery(
        String tableName,
        String recordId,
        String operation,
        String changedBy,
        Instant fromDate,
        Instant toDate,
        String fieldName,
        String searchText,
        String sortField,
        String sortDirection,
        int page,
        int size
) {
    public AuditQuery {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        if (sortField == null || sortField.isBlank()) sortField = "changedOn";
        if (sortDirection == null) sortDirection = "DESC";
    }

    public static AuditQuery forRecord(String tableName, String recordId) {
        return new AuditQuery(tableName, recordId, null, null,
                null, null, null, null, "changedOn", "DESC", 0, 50);
    }

    public static AuditQuery forUser(String changedBy) {
        return new AuditQuery(null, null, null, changedBy,
                null, null, null, null, "changedOn", "DESC", 0, 50);
    }
}
