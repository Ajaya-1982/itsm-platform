package com.itsm.rule.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class RuleEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RuleEventPublisher.class);
    private final ApplicationEventPublisher eventPublisher;

    public RuleEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void ruleTriggered(String ruleName, String tableName, String triggerType) {
        publish("rule.triggered", Map.of(
                "ruleName", ruleName,
                "tableName", tableName,
                "triggerType", triggerType,
                "tenantId", TenantContext.getRequired(),
                "eventId", UUID.randomUUID().toString(),
                "occurredOn", Instant.now().toString()
        ));
    }

    public void ruleActionExecuted(String ruleName, String actionType,
                                    String target, String tenantId) {
        publish("rule.action.executed", Map.of(
                "ruleName", ruleName,
                "actionType", actionType,
                "target", target,
                "tenantId", tenantId
        ));
    }

    private void publish(String eventType, Map<String, String> payload) {
        log.debug("Publishing rule event: type={}, tenant={}, rule={}",
                eventType, payload.get("tenantId"), payload.get("ruleName"));
        eventPublisher.publishEvent(new RuleEvent(eventType, payload));
    }

    public record RuleEvent(String type, Map<String, String> payload) {}
}
