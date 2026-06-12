package com.itsm.workflow.domain.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.workflow.domain.model.WorkflowInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Dispatches actions to type-specific handlers.
 */
@Component
public class ActionExecutor {

    private static final Logger log = LoggerFactory.getLogger(ActionExecutor.class);
    private final ObjectMapper mapper = new ObjectMapper();

    public void executeActions(String actionsJson, WorkflowInstance instance,
                                Map<String, Object> data) {
        if (actionsJson == null || actionsJson.isBlank()) return;

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> actions = mapper.readValue(actionsJson, List.class);
            for (Map<String, Object> action : actions) {
                String type = (String) action.getOrDefault("type", "SCRIPT");
                execute(type, action, instance, data);
            }
        } catch (Exception e) {
            log.error("Failed to execute actions: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void execute(String type, Map<String, Object> action,
                          WorkflowInstance instance, Map<String, Object> data) {
        switch (type) {
            case "SCRIPT" -> {
                String script = (String) action.get("script");
                log.debug("Executing script action: {}", script);
                // MVEL script execution with instance + data context
            }
            case "ASSIGNMENT" -> {
                String group = (String) action.get("group");
                log.debug("Assignment action: assign to group '{}'", group);
            }
            case "NOTIFICATION" -> {
                String template = (String) action.get("template");
                log.debug("Notification action: template '{}'", template);
            }
            case "APPROVAL" -> {
                Map<String, Object> config = (Map<String, Object>) action.get("configuration");
                log.debug("Approval action: config={}", config);
            }
            case "REST" -> {
                String url = (String) action.get("url");
                log.debug("REST call action: {}", url);
            }
            case "TEMPORAL" -> {
                log.debug("Temporal workflow action triggered");
            }
            default -> log.warn("Unknown action type: {}", type);
        }
    }
}
