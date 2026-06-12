package com.itsm.common.tenant;

import java.util.concurrent.Callable;

/**
 * ThreadLocal holder for the current tenant identifier.
 * <p>
 * Set once per request by {@link TenantResolutionFilter} and cleared
 * in a {@code finally} block.  Every downstream component — services,
 * repositories, event publishers — reads from here rather than trusting
 * client-supplied values.
 * </p>
 *
 * <p><b>Never</b> accept {@code tenantId} from HTTP request bodies or
 * query parameters for tenant-scoped operations.  The tenant is always
 * resolved server-side from the subdomain, JWT, or headers.</p>
 *
 * <pre>{@code
 *   String tenantId = TenantContext.getRequired(); // throws if unset
 * }</pre>
 */
public final class TenantContext {

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    private TenantContext() {
        // utility class — no instances
    }

    /**
     * Sets the tenant for the current thread.
     */
    public static void set(String tenantId) {
        CONTEXT.set(tenantId);
    }

    /**
     * Returns the current tenant, or {@code null} if not set.
     */
    public static String get() {
        return CONTEXT.get();
    }

    /**
     * Returns the current tenant, throwing {@link IllegalStateException}
     * if no tenant context is active.
     */
    public static String getRequired() {
        String tenantId = CONTEXT.get();
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalStateException(
                    "No tenant context active. Ensure TenantResolutionFilter is configured.");
        }
        return tenantId;
    }

    /**
     * Returns the current tenant, or {@code defaultTenant} if none is set.
     */
    public static String getOrDefault(String defaultTenant) {
        String tenantId = CONTEXT.get();
        return (tenantId != null && !tenantId.isBlank()) ? tenantId : defaultTenant;
    }

    /**
     * Clears the tenant context.  Must be called in a {@code finally}
     * block to prevent tenant leakage between requests.
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * Executes the given {@link Runnable} within a scoped tenant context,
     * restoring the previous context afterwards.
     */
    public static void withTenant(String tenantId, Runnable task) {
        String previous = CONTEXT.get();
        try {
            CONTEXT.set(tenantId);
            task.run();
        } finally {
            if (previous == null) {
                CONTEXT.remove();
            } else {
                CONTEXT.set(previous);
            }
        }
    }

    /**
     * Executes the given {@link Callable} within a scoped tenant context,
     * restoring the previous context afterwards.
     */
    public static <T> T withTenant(String tenantId, Callable<T> task) throws Exception {
        String previous = CONTEXT.get();
        try {
            CONTEXT.set(tenantId);
            return task.call();
        } finally {
            if (previous == null) {
                CONTEXT.remove();
            } else {
                CONTEXT.set(previous);
            }
        }
    }
}
