package com.itsm.common.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents a generic record from a dynamic (schema-less) table.
 * <p>
 * Useful for custom-field extensions, data migration, or any scenario where
 * the full relational schema is not known at compile time.  Every record
 * still carries a {@code sysId} and a {@code tableName} for traceability.
 * </p>
 *
 * <pre>{@code
 *   DynamicRecord rec = DynamicRecord.builder()
 *           .tableName("custom_incident")
 *           .field("priority", "1")
 *           .nestedField("address.city", "London")
 *           .build();
 *
 *   Optional<Object> city = rec.getNested("address.city");
 * }</pre>
 */
public class DynamicRecord {

    private final String sysId;
    private final String tableName;
    private final String tenantId;
    private final Map<String, Object> fields;
    private final Map<String, Object> nestedFields;

    /**
     * Creates a record from a flat field map.  Any key containing a dot is
     * automatically moved to {@code nestedFields}.
     *
     * @param tableName the logical table name
     * @param tenantId  the owning tenant (set from TenantContext, never from user input)
     * @param fields    flat field values (may include dotted keys)
     */
    public DynamicRecord(String tableName, String tenantId, Map<String, Object> fields) {
        this.sysId = UUID.randomUUID().toString();
        this.tableName = Objects.requireNonNull(tableName, "tableName must not be null");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId must not be null");
        Objects.requireNonNull(fields, "fields must not be null");

        this.fields = new LinkedHashMap<>();
        this.nestedFields = new LinkedHashMap<>();

        fields.forEach((key, value) -> {
            if (key.contains(".")) {
                nestedFields.put(key, value);
            } else {
                this.fields.put(key, value);
            }
        });
    }

    /**
     * Backward-compatible constructor that derives tenantId from TenantContext.
     */
    public DynamicRecord(String tableName, Map<String, Object> fields) {
        this(tableName,
             com.itsm.common.tenant.TenantContext.getOrDefault("default"),
             fields);
    }

    private DynamicRecord(String tableName,
                          String tenantId,
                          Map<String, Object> fields,
                          Map<String, Object> nestedFields) {
        this.sysId = UUID.randomUUID().toString();
        this.tableName = Objects.requireNonNull(tableName);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.fields = new LinkedHashMap<>(fields);
        this.nestedFields = new LinkedHashMap<>(nestedFields);
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getSysId() { return sysId; }

    public String getTableName() { return tableName; }

    public String getTenantId() { return tenantId; }

    // -----------------------------------------------------------------------
    // Field manipulation
    // -----------------------------------------------------------------------

    /**
     * Returns the value of a top-level field, or {@link Optional#empty()}
     * if the field does not exist.
     */
    public Optional<Object> getField(String name) {
        return Optional.ofNullable(fields.get(name));
    }

    /**
     * Sets (or replaces) a top-level field value.
     */
    public void setField(String name, Object value) {
        fields.put(name, value);
    }

    /**
     * Navigates a dotted-path expression into the nested fields map
     * (e.g. {@code "address.city"} returns the value at key {@code "address.city"}).
     */
    public Optional<Object> getNested(String path) {
        return Optional.ofNullable(nestedFields.get(path));
    }

    /**
     * Sets a nested value addressed by a dotted path.
     */
    public void setNested(String path, Object value) {
        nestedFields.put(path, value);
    }

    /**
     * Returns a merged, read-only view of all fields (flat + nested).
     */
    public Map<String, Object> getAllFields() {
        Map<String, Object> merged = new LinkedHashMap<>(fields);
        merged.putAll(nestedFields);
        return Collections.unmodifiableMap(merged);
    }

    /**
     * Removes a top-level field by name.
     *
     * @return the previous value, or {@code null} if the field was absent
     */
    public Object removeField(String name) {
        return fields.remove(name);
    }

    // -----------------------------------------------------------------------
    // Builder
    // -----------------------------------------------------------------------

    public static DynamicRecordBuilder builder() {
        return new DynamicRecordBuilder();
    }

    // -----------------------------------------------------------------------
    // Object contract
    // -----------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DynamicRecord that)) return false;
        return Objects.equals(sysId, that.sysId)
                && Objects.equals(tableName, that.tableName)
                && Objects.equals(tenantId, that.tenantId)
                && Objects.equals(fields, that.fields)
                && Objects.equals(nestedFields, that.nestedFields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sysId, tableName, tenantId, fields, nestedFields);
    }

    @Override
    public String toString() {
        return "DynamicRecord{table=" + tableName
                + ", sysId=" + sysId
                + ", tenantId=" + tenantId
                + ", fieldCount=" + fields.size()
                + ", nestedCount=" + nestedFields.size() + "}";
    }
}
