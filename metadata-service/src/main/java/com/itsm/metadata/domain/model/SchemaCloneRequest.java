package com.itsm.metadata.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Request to clone schema definitions from one tenant to another.
 */
public final class SchemaCloneRequest implements ValueObject {

    private final String sourceTenant;
    private final String targetTenant;
    private final List<String> tablesToClone;  // empty = all tables
    private final boolean cloneData;

    public SchemaCloneRequest(String sourceTenant, String targetTenant,
                               List<String> tablesToClone, boolean cloneData) {
        this.sourceTenant = Objects.requireNonNull(sourceTenant);
        this.targetTenant = Objects.requireNonNull(targetTenant);
        this.tablesToClone = tablesToClone != null
                ? List.copyOf(tablesToClone)
                : Collections.emptyList();
        this.cloneData = cloneData;
    }

    public String sourceTenant() { return sourceTenant; }
    public String targetTenant() { return targetTenant; }
    public List<String> tablesToClone() { return tablesToClone; }
    public boolean cloneData() { return cloneData; }

    public boolean cloneAllTables() {
        return tablesToClone.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SchemaCloneRequest that)) return false;
        return cloneData == that.cloneData
                && Objects.equals(sourceTenant, that.sourceTenant)
                && Objects.equals(targetTenant, that.targetTenant)
                && Objects.equals(tablesToClone, that.tablesToClone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceTenant, targetTenant, tablesToClone, cloneData);
    }
}
