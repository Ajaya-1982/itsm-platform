package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

public class ClaimTaskTool implements McpTool {
    @Override public String name() { return "claim_task"; }

    @Override public String description() {
        return "Claim a task from a group queue so you can work on it. "
            + "Once claimed, other team members won't work on the same task.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "task_id", Map.of("type","string","description","The task ID to claim"),
                "user_id", Map.of("type","string","description","Your user ID"),
                "tenant_id", Map.of("type","string")),
            "required", java.util.List.of("task_id","user_id"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of("task_id", args.get("task_id"), "status", "CLAIMED",
            "claimed_by", args.get("user_id"),
            "claimed_at", java.time.Instant.now().toString());
    }
}
