package com.itsm.metadata.domain.model;

import com.itsm.common.model.ValueObject;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A point-in-time snapshot of a tenant's complete schema.
 * <p>
 * Used for schema versioning, export/import, and disaster recovery.
 * </p>
 */
public final class TenantSchemaSnapshot implements ValueObject {

    private final String tenantId;
    private final List<TableMetadata> tables;
    private final Instant createdAt;
    private final int version;

    public TenantSchemaSnapshot(String tenantId, List<TableMetadata> tables,
                                 Instant createdAt, int version) {
        this.tenantId = Objects.requireNonNull(tenantId);
        this.tables = Collections.unmodifiableList(
                tables != null ? List.copyOf(tables) : Collections.emptyList());
        this.createdAt = Objects.requireNonNull(createdAt);
        this.version = version;
    }

    public String tenantId() { return tenantId; }
    public List<TableMetadata> tables() { return tables; }
    public Instant createdAt() { return createdAt; }
    public int version() { return version; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TenantSchemaSnapshot that)) return false;
        return version == that.version && Objects.equals(tenantId, that.tenantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantId, version);
    }

    @Override
    public String toString() {
        return "TenantSchemaSnapshot{tenant=" + tenantId
                + ", tables=" + tables.size() + ", v" + version + "}";
    }
}
