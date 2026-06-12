package com.itsm.workflow.domain.engine;

import com.itsm.common.tenant.TenantContext;
import org.mvel2.MVEL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Evaluates guard expressions on transitions using MVEL.
 * <p>
 * Expression context includes: {@code record} (current record fields),
 * {@code context} (workflow context), {@code tenantId}, and
 * {@code currentUser} (from security context).
 * </p>
 */
public final class GuardEvaluator {

    private static final Logger log = LoggerFactory.getLogger(GuardEvaluator.class);
    private static final Map<String, Serializable> COMPILED = new ConcurrentHashMap<>();

    private GuardEvaluator() {}

    public static boolean evaluate(String expression, Map<String, Object> context) {
        if (expression == null || expression.isBlank()) return true;

        try {
            Serializable compiled = COMPILED.computeIfAbsent(expression, MVEL::compileExpression);
            Map<String, Object> vars = new HashMap<>(context);
            vars.put("tenantId", TenantContext.get());
            Object result = MVEL.executeExpression(compiled, vars);
            return result instanceof Boolean b && b;
        } catch (Exception e) {
            log.error("Guard evaluation failed for '{}': {}", expression, e.getMessage());
            return false;
        }
    }
}
