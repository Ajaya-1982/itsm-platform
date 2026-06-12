package com.itsm.security.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.Policy;
import com.itsm.security.domain.model.SecurityContext;
import com.itsm.security.infrastructure.SecurityRepository;
import org.mvel2.MVEL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Evaluates ABAC policies by compiling MVEL expressions and executing
 * them against the current security context.
 * <p>
 * Expressions have access to these variables:
 * <ul>
 *   <li>{@code user} — the {@link SecurityContext} record</li>
 *   <li>{@code tenantId} — current tenant from {@link TenantContext}</li>
 *   <li>{@code operation} — the requested operation</li>
 *   <li>{@code resourceType} — the resource type</li>
 *   <li>{@code resourceId} — the resource identifier</li>
 *   <li>{@code env} — environment variables (time, day of week, IP, etc.)</li>
 * </ul>
 * </p>
 */
@Component
public class PolicyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(PolicyEvaluator.class);

    private final SecurityRepository.PolicyRepo policyRepo;
    private final Map<String, Serializable> compiledCache = new java.util.concurrent.ConcurrentHashMap<>();

    public PolicyEvaluator(SecurityRepository.PolicyRepo policyRepo) {
        this.policyRepo = policyRepo;
    }

    /**
     * Evaluates ALLOW policies for the given context. Returns true if
     * any active ALLOW policy matches.
     */
    public boolean evaluateAllowPolicies(SecurityContext context,
                                          String operation,
                                          String resourceType,
                                          String resourceId) {
        return evaluatePolicies(context, operation, resourceType, resourceId, Policy.ALLOW);
    }

    /**
     * Evaluates DENY policies. Returns true if any active DENY policy
     * matches — denying access.
     */
    public boolean evaluateDenyPolicies(SecurityContext context,
                                         String operation,
                                         String resourceType,
                                         String resourceId) {
        return evaluatePolicies(context, operation, resourceType, resourceId, Policy.DENY);
    }

    private boolean evaluatePolicies(SecurityContext context,
                                      String operation,
                                      String resourceType,
                                      String resourceId,
                                      String effect) {
        String tenantId = TenantContext.getOrDefault(context.tenantId());
        List<Policy> policies = policyRepo
                .findByEffectAndIsActiveTrueOrderByPriority(effect);

        Map<String, Object> vars = buildVariableMap(context, operation, resourceType, resourceId);

        for (Policy policy : policies) {
            // Tenant scope: policy applies if its tenant matches or it's platform-level
            if (policy.getTenantId() != null && !policy.getTenantId().equals(tenantId)) {
                continue;
            }

            // Filter by target if specified
            if (policy.getTargetTable() != null
                    && !policy.getTargetTable().equals(resourceType)) {
                continue;
            }
            if (policy.getTargetOperation() != null
                    && !policy.getTargetOperation().equals(operation)) {
                continue;
            }

            try {
                Serializable compiled = compiledCache.computeIfAbsent(
                        policy.getSysId(),
                        k -> MVEL.compileExpression(policy.getConditionExpression()));

                Object result = MVEL.executeExpression(compiled, vars);
                if (result instanceof Boolean b && b) {
                    log.debug("Policy '{}' matched (effect={})", policy.getName(), effect);
                    return true;
                }
            } catch (Exception e) {
                log.error("Error evaluating policy '{}': {}", policy.getName(), e.getMessage());
            }
        }
        return false;
    }

    private Map<String, Object> buildVariableMap(SecurityContext context,
                                                  String operation,
                                                  String resourceType,
                                                  String resourceId) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("user", context);
        vars.put("tenantId", TenantContext.get());
        vars.put("operation", operation);
        vars.put("resourceType", resourceType);
        vars.put("resourceId", resourceId);
        vars.put("env", Map.of(
                "timestamp", System.currentTimeMillis(),
                "dayOfWeek", java.time.DayOfWeek.from(java.time.LocalDate.now()).name()
        ));
        return vars;
    }
}
