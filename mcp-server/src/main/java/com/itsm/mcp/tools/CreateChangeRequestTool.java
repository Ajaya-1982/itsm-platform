package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

/** Creates a change request for planned modifications. */
public class CreateChangeRequestTool implements McpTool {
    @Override public String name() { return "create_change_request"; }

    @Override public String description() {
        return "Create a Change Request for planned changes to IT services. "
            + "Collect: change type (Normal/Standard/Emergency), risk level, justification, "
            + "implementation plan, rollback plan, planned start/end times.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "short_description", Map.of("type","string","description","Summary of the change"),
                "change_type", Map.of("type","string","enum", java.util.List.of("Normal","Standard","Emergency")),
                "risk_level", Map.of("type","string","enum", java.util.List.of("High","Medium","Low")),
                "justification", Map.of("type","string","description","Business justification"),
                "implementation_plan", Map.of("type","string"),
                "rollback_plan", Map.of("type","string"),
                "planned_start", Map.of("type","string","description","ISO datetime"),
                "planned_end", Map.of("type","string","description","ISO datetime"),
                "tenant_id", Map.of("type","string")
            ),
            "required", java.util.List.of("short_description","change_type","risk_level")
        );
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        String number = "CR" + System.currentTimeMillis() % 100000;
        return Map.of(
            "sysId", java.util.UUID.randomUUID().toString().replace("-",""),
            "number", number,
            "tableName", "change_request",
            "short_description", args.get("short_description"),
            "change_type", args.get("change_type"),
            "risk_level", args.get("risk_level"),
            "state", "New",
            "status", "CREATED",
            "url", "/change_request/" + number
        );
    }
}
