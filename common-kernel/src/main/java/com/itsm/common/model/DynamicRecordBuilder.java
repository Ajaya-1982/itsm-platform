package com.itsm.common.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Fluent builder for {@link DynamicRecord}.
 *
 * <pre>{@code
 *   DynamicRecord rec = DynamicRecord.builder()
 *           .tableName("incident_extension")
 *           .field("impact", "high")
 *           .field("urgency", "2")
 *           .nestedField("location.building", "HQ")
 *           .build();
 * }</pre>
 */
public class DynamicRecordBuilder {

    private String tableName;
    private String tenantId;
    private final Map<String, Object> fields = new LinkedHashMap<>();
    private final Map<String, Object> nestedFields = new LinkedHashMap<>();

    DynamicRecordBuilder() {
        // Package-private; use DynamicRecord.builder()
    }

    /**
     * Sets the logical table name (mandatory).
     */
    public DynamicRecordBuilder tableName(String tableName) {
        this.tableName = Objects.requireNonNull(tableName, "tableName must not be null");
        return this;
    }

    /**
     * Sets the owning tenant. If not set, resolved from TenantContext at build time.
     */
    public DynamicRecordBuilder tenantId(String tenantId) {
        this.tenantId = tenantId;
        return this;
    }

    /**
     * Adds a top-level field.
     */
    public DynamicRecordBuilder field(String name, Object value) {
        fields.put(name, value);
        return this;
    }

    /**
     * Adds a nested field identified by a dotted path (e.g. {@code "address.city"}).
     */
    public DynamicRecordBuilder nestedField(String path, Object value) {
        nestedFields.put(path, value);
        return this;
    }

    /**
     * Builds the immutable {@link DynamicRecord}.
     *
     * @throws IllegalStateException if {@code tableName} has not been set
     */
    public DynamicRecord build() {
        if (tableName == null || tableName.isBlank()) {
            throw new IllegalStateException("tableName is required");
        }
        if (tenantId == null) {
            tenantId = com.itsm.common.tenant.TenantContext.getOrDefault("default");
        }
        Map<String, Object> merged = new LinkedHashMap<>(fields);
        merged.putAll(nestedFields);
        return new DynamicRecord(tableName, tenantId, merged);
    }
}
