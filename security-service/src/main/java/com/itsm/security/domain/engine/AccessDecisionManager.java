package com.itsm.security.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.SecurityContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Makes access decisions combining RBAC, ABAC, and ACL.
 * <p>
 * Evaluation order:
 * <ol>
 *   <li><b>Explicit DENY</b> — always wins (ACL DENY or ABAC DENY policy)</li>
 *   <li><b>Explicit ALLOW</b> — user-level ACE or ABAC ALLOW policy</li>
 *   <li><b>Role-based check</b> — does the user's role have the required permission?</li>
 *   <li><b>Default: deny</b></li>
 * </ol>
 * </p>
 * <p>
 * Tenant-aware: verifies that the user's tenant context matches the
 * resource's tenant before evaluating any permissions.
 * </p>
 */
@Component
public class AccessDecisionManager {

    private static final Logger log = LoggerFactory.getLogger(AccessDecisionManager.class);

    private final PolicyEvaluator policyEvaluator;
    private final RoleHierarchyEvaluator roleEvaluator;

    public AccessDecisionManager(PolicyEvaluator policyEvaluator,
                                  RoleHierarchyEvaluator roleEvaluator) {
        this.policyEvaluator = policyEvaluator;
        this.roleEvaluator = roleEvaluator;
    }

    /**
     * Decides whether the given security context is authorized for the
     * requested operation on the target resource.
     *
     * @param context    the authenticated user's security context
     * @param operation  e.g. "READ", "WRITE", "DELETE"
     * @param resourceType e.g. "table", "api", "file"
     * @param resourceId the specific resource identifier (table name, record sysId, etc.)
     * @param resourceTenantId the tenant that owns the resource
     * @return true if access is allowed
     */
    public boolean decide(SecurityContext context,
                          String operation,
                          String resourceType,
                          String resourceId,
                          String resourceTenantId) {

        // ── Tenant boundary check ────────────────────────────────
        if (!context.canAccessTenant(resourceTenantId)) {
            log.debug("Access denied: user '{}' from tenant '{}' cannot access resource '{}' "
                      + "owned by tenant '{}'",
                      context.username(), context.tenantId(), resourceId, resourceTenantId);
            return false;
        }

        // ── 1. Explicit DENY (always wins) ──────────────────────
        if (policyEvaluator.evaluateDenyPolicies(context, operation, resourceType, resourceId)) {
            log.debug("Access denied by explicit DENY policy for '{}' on '{}'",
                      context.username(), resourceId);
            return false;
        }

        // ── 2. Permission-based check ───────────────────────────
        String requiredPermission = operation + ":" + resourceType;
        if (resourceId != null) {
            requiredPermission = operation + ":" + resourceId;
        }
        if (context.hasPermission(requiredPermission)) {
            return true;
        }

        // ── 3. Role-based check ─────────────────────────────────
        if (roleEvaluator.hasPermission(context.roles(), requiredPermission)) {
            return true;
        }

        // ── 4. ABAC ALLOW policy ────────────────────────────────
        if (policyEvaluator.evaluateAllowPolicies(context, operation, resourceType, resourceId)) {
            return true;
        }

        // ── 5. Default: deny ────────────────────────────────────
        log.debug("Access denied by default for '{}' on '{}' (op={}, type={})",
                  context.username(), resourceId, operation, resourceType);
        return false;
    }
}
