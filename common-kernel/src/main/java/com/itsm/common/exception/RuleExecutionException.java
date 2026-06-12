package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when a business rule fails during evaluation or action execution.
 */
public class RuleExecutionException extends ItmsException {

    public RuleExecutionException(String ruleName, String message) {
        super("RULE_EXECUTION_ERROR",
              "Rule '" + ruleName + "' failed: " + message,
              422,
              Map.of("ruleName", ruleName));
    }

    public RuleExecutionException(String ruleName, String message, Throwable cause) {
        super("RULE_EXECUTION_ERROR",
              "Rule '" + ruleName + "' failed: " + message,
              422,
              Map.of("ruleName", ruleName, "cause", cause.getMessage()));
        initCause(cause);
    }
}
