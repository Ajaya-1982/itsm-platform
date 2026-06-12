package com.itsm.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Explicitly allows cross-tenant access for platform administrators or
 * managed-service-provider (MSP) scenarios.
 * <p>
 * Controllers or methods annotated with {@code @CrossTenant} bypass the
 * automatic tenant-context injection and instead require the caller to
 * hold the {@code PLATFORM_ADMIN} role.  The target tenant is specified
 * via a path variable or request header.
 * </p>
 *
 * <pre>{@code
 *   @CrossTenant
 *   @GetMapping("/admin/tenants/{tenantId}/table/{tableName}")
 *   public PagedResult<DynamicRecord> queryAsTenant(
 *       @PathVariable String tenantId,
 *       @PathVariable String tableName) { ... }
 * }</pre>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface CrossTenant {
}
