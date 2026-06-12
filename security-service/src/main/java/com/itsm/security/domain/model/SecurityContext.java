package com.itsm.security.domain.model;

import java.util.Set;

/**
 * Value object capturing the security context of the current request.
 * <p>
 * Populated from the JWT by {@code JwtTokenProvider} and consumed by
 * the {@code AccessDecisionManager} and row-level security infrastructure.
 * </p>
 */
public record SecurityContext(
        String userId,
        String username,
        String tenantId,
        Set<String> accessibleTenants,
        Set<String> roles,
        Set<String> groups,
        Set<String> permissions,
        boolean isPlatformAdmin,
        String locale
) {
    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }

    public boolean canAccessTenant(String tenantId) {
        return this.tenantId.equals(tenantId)
                || accessibleTenants.contains(tenantId)
                || isPlatformAdmin;
    }
}
