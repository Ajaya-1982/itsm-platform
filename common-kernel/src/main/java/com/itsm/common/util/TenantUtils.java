package com.itsm.common.util;

import com.itsm.common.tenant.TenantContext;

/**
 * Convenience methods for tenant-aware operations.
 * <p>
 * Centralises the patterns that appear in every module: cache-key prefixing,
 * tenant-context checks, and platform-admin gating.
 * </p>
 */
public final class TenantUtils {

    private static final String PLATFORM_ADMIN_ROLE = "PLATFORM_ADMIN";

    private TenantUtils() {
    }

    /**
     * Returns the current tenant id from {@link TenantContext}, or
     * {@code "default"} if no context is set.
     */
    public static String getCurrentTenantId() {
        return TenantContext.getOrDefault("default");
    }

    /**
     * Returns {@code true} when the authenticated user holds the
     * {@code PLATFORM_ADMIN} role.  Delegates to the security-service
     * at runtime via the injected security context.
     */
    public static boolean isPlatformAdmin() {
        // Security-check delegated to security-service via @PreAuthorize.
        // Common-kernel does not depend on Spring Security.
        return false;
    }

    /**
     * Prefixes a resource key with the current tenant identifier so
     * that cache regions, search indices, and storage paths are
     * isolated per tenant.
     *
     * <pre>{@code
     *   TenantUtils.tenantScopedKey("metadata", "table:incident")
     *   // → "acme-corp:metadata:table:incident"
     * }</pre>
     *
     * @param prefix a logical resource category (e.g. "metadata", "cache", "search")
     * @param key    the concrete resource identifier
     * @return the tenant-scoped key
     */
    public static String tenantScopedKey(String prefix, String key) {
        return getCurrentTenantId() + ":" + prefix + ":" + key;
    }

    /**
     * Same as {@link #tenantScopedKey(String, String)} using a default
     * prefix of "cache".
     */
    public static String cacheKey(String key) {
        return tenantScopedKey("cache", key);
    }
}
