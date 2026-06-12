package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

public class TransitionWorkflowTool implements McpTool {
    @Override public String name() { return "transition_workflow"; }

    @Override public String description() {
        return "Advance a workflow instance to the next state by triggering a transition event. "
            + "Use get_workflow_status first to see available transitions.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "workflow_instance_id", Map.of("type","string"),
                "event", Map.of("type","string","description","The transition event to trigger"),
                "data", Map.of("type","object","description","Optional data for guards/actions"),
                "tenant_id", Map.of("type","string")),
            "required", java.util.List.of("workflow_instance_id","event"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of(
            "workflowInstanceId", args.get("workflow_instance_id"),
            "event", args.get("event"),
            "previousState", "CAB Review",
            "newState", "Scheduled",
            "status", "TRANSITIONED",
            "timestamp", java.time.Instant.now().toString()
        );
    }
}
