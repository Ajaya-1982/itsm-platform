package com.itsm.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Tenant-scoped configuration value object.
 * <p>
 * Holds all per-tenant settings: locale, timezone, branding, feature flags,
 * and resource quotas.  Serialised to JSON and stored in the {@code config}
 * column of the {@link Tenant} entity.
 * </p>
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public final class TenantConfig implements ValueObject, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String timezone;
    private String locale;
    private Map<String, Object> branding;
    private Map<String, Boolean> featureFlags;
    private int retentionDays;
    private int maxUsers;
    private long storageLimitMB;

    // ─── Constructors ────────────────────────────────────────────

    public TenantConfig() {
        this.timezone = "UTC";
        this.locale = "en";
        this.branding = new HashMap<>();
        this.featureFlags = new HashMap<>();
        this.retentionDays = 365;
        this.maxUsers = 100;
        this.storageLimitMB = 1024;
    }

    private TenantConfig(Builder builder) {
        this.timezone = builder.timezone;
        this.locale = builder.locale;
        this.branding = Collections.unmodifiableMap(new HashMap<>(builder.branding));
        this.featureFlags = Collections.unmodifiableMap(new HashMap<>(builder.featureFlags));
        this.retentionDays = builder.retentionDays;
        this.maxUsers = builder.maxUsers;
        this.storageLimitMB = builder.storageLimitMB;
    }

    // ─── Serialization ───────────────────────────────────────────

    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize TenantConfig", e);
        }
    }

    public static TenantConfig fromJson(String json) {
        if (json == null || json.isBlank()) {
            return new TenantConfig();
        }
        try {
            return MAPPER.readValue(json, TenantConfig.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize TenantConfig", e);
        }
    }

    // ─── Feature flag helpers ────────────────────────────────────

    public boolean isFeatureEnabled(String feature) {
        return featureFlags.getOrDefault(feature, false);
    }

    // ─── Accessors ───────────────────────────────────────────────

    public String getTimezone() { return timezone; }
    public void setTimezone(String tz) { this.timezone = tz; }

    public String getLocale() { return locale; }
    public void setLocale(String loc) { this.locale = loc; }

    public Map<String, Object> getBranding() { return branding; }
    public void setBranding(Map<String, Object> b) { this.branding = b; }

    public Map<String, Boolean> getFeatureFlags() { return featureFlags; }
    public void setFeatureFlags(Map<String, Boolean> ff) { this.featureFlags = ff; }

    public int getRetentionDays() { return retentionDays; }
    public void setRetentionDays(int days) { this.retentionDays = days; }

    public int getMaxUsers() { return maxUsers; }
    public void setMaxUsers(int max) { this.maxUsers = max; }

    public long getStorageLimitMB() { return storageLimitMB; }
    public void setStorageLimitMB(long mb) { this.storageLimitMB = mb; }

    // ─── Object contract ─────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TenantConfig that)) return false;
        return retentionDays == that.retentionDays
                && maxUsers == that.maxUsers
                && storageLimitMB == that.storageLimitMB
                && Objects.equals(timezone, that.timezone)
                && Objects.equals(locale, that.locale)
                && Objects.equals(branding, that.branding)
                && Objects.equals(featureFlags, that.featureFlags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timezone, locale, branding, featureFlags,
                            retentionDays, maxUsers, storageLimitMB);
    }

    @Override
    public String toString() {
        return "TenantConfig{locale=" + locale + ", tz=" + timezone
                + ", retentionDays=" + retentionDays + "}";
    }

    // ─── Builder ─────────────────────────────────────────────────

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String timezone = "UTC";
        private String locale = "en";
        private Map<String, Object> branding = new HashMap<>();
        private Map<String, Boolean> featureFlags = new HashMap<>();
        private int retentionDays = 365;
        private int maxUsers = 100;
        private long storageLimitMB = 1024;

        public Builder timezone(String tz) { this.timezone = tz; return this; }
        public Builder locale(String loc) { this.locale = loc; return this; }
        public Builder branding(Map<String, Object> b) { this.branding = b; return this; }
        public Builder featureFlags(Map<String, Boolean> ff) { this.featureFlags = ff; return this; }
        public Builder retentionDays(int days) { this.retentionDays = days; return this; }
        public Builder maxUsers(int max) { this.maxUsers = max; return this; }
        public Builder storageLimitMB(long mb) { this.storageLimitMB = mb; return this; }
        public Builder enableFeature(String feature) { this.featureFlags.put(feature, true); return this; }
        public Builder disableFeature(String feature) { this.featureFlags.put(feature, false); return this; }

        public TenantConfig build() {
            return new TenantConfig(this);
        }
    }
}
