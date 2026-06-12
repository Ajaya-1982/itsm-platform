package com.itsm.rule.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.model.RuleContext;
import org.mvel2.MVEL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compiles and evaluates MVEL condition expressions against a RuleContext.
 * <p>
 * Expression variables: {@code current} (record fields), {@code previous}
 * (old values), {@code tenantId}, {@code triggerType}, {@code session}.
 * </p>
 */
@Component
public class ConditionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(ConditionEvaluator.class);
    private final Map<String, Serializable> compiledCache = new ConcurrentHashMap<>();

    public boolean evaluate(String expression, RuleContext context) {
        if (expression == null || expression.isBlank()) return true;

        try {
            Serializable compiled = compiledCache.computeIfAbsent(expression,
                    MVEL::compileExpression);

            Map<String, Object> vars = new HashMap<>();
            vars.put("current", context.current());
            vars.put("previous", context.previous());
            vars.put("tenantId", context.tenantId());
            vars.put("triggerType", context.triggerType());
            vars.put("session", context.session());

            Object result = MVEL.executeExpression(compiled, vars);
            return result instanceof Boolean b && b;
        } catch (Exception e) {
            log.error("Condition evaluation failed: '{}' — {}", expression, e.getMessage());
            return false;
        }
    }
}
