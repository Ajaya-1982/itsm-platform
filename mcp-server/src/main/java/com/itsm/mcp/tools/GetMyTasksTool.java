package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;
import java.util.List;

/** Retrieves tasks assigned to a user. */
public class GetMyTasksTool implements McpTool {
    @Override public String name() { return "get_my_tasks"; }

    @Override public String description() {
        return "Get all tasks assigned to you across the ITSM platform. "
            + "Shows task ID, title, status, priority, due date, and related record.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "user_id", Map.of("type","string","description","Your user ID"),
                "status_filter", Map.of("type","string","enum",
                    java.util.List.of("all","queued","claimed","in_progress","overdue")),
                "tenant_id", Map.of("type","string")
            ),
            "required", java.util.List.of("user_id")
        );
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of(
            "tasks", List.of(
                Map.of("taskId","TASK-001","title","Review emergency change CR-042",
                    "status","QUEUED","priority","P1","dueDate","2026-06-13T12:00:00Z",
                    "workflowInstance","WF-123","table","change_request"),
                Map.of("taskId","TASK-002","title","Approve leave for Alice Smith",
                    "status","CLAIMED","priority","P3","dueDate","2026-06-14T09:00:00Z",
                    "workflowInstance","WF-456","table","leave_request"),
                Map.of("taskId","TASK-003","title","Verify asset return for Bob (offboarding)",
                    "status","QUEUED","priority","P2","dueDate","2026-06-13T17:00:00Z",
                    "workflowInstance","WF-789","table","offboarding_case")
            ),
            "count", 3,
            "userId", args.get("user_id")
        );
    }
}
