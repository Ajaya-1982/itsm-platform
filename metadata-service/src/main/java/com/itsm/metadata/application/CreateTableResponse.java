package com.itsm.metadata.application;

import java.time.Instant;

/**
 * Response DTO returned after successful table creation.
 */
public record CreateTableResponse(
        String sysId,
        String name,
        String label,
        String tenantId,
        int columnCount,
        Instant createdAt,
        String ddlStatement,
        String status
) {
    public static CreateTableResponse success(
            String sysId, String name, String label, String tenantId,
            int columnCount, String ddl) {
        return new CreateTableResponse(
                sysId, name, label, tenantId, columnCount,
                Instant.now(), ddl, "CREATED");
    }
}
