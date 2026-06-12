package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

public class CompleteTaskTool implements McpTool {
    @Override public String name() { return "complete_task"; }

    @Override public String description() {
        return "Complete a task you've claimed. Provide form data like decision, "
            + "comments, or other fields required by the task's form definition.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "task_id", Map.of("type","string"),
                "user_id", Map.of("type","string"),
                "form_data", Map.of("type","object","description","Task-specific form fields"),
                "tenant_id", Map.of("type","string")),
            "required", java.util.List.of("task_id","user_id"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of("task_id", args.get("task_id"), "status", "COMPLETED",
            "completed_by", args.get("user_id"),
            "completed_at", java.time.Instant.now().toString(),
            "form_data", args.getOrDefault("form_data", Map.of()));
    }
}
