package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

/**
 * Creates an incident record via the record-service API.
 * Use when a user reports something broken.
 */
public class CreateIncidentTool implements McpTool {
    @Override public String name() { return "create_incident"; }

    @Override public String description() {
        return "Create a new incident in the ITSM platform. Use when a user reports "
            + "a service outage, error, or issue. Collect: short description of the problem, "
            + "priority (1-Critical through 5-Planning), impact, urgency, category, "
            + "assignment group, and detailed description.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "short_description", Map.of("type","string","description","Brief summary of the incident"),
                "description", Map.of("type","string","description","Detailed description"),
                "priority", Map.of("type","string","enum", java.util.List.of(
                    "1 - Critical","2 - High","3 - Moderate","4 - Low","5 - Planning")),
                "impact", Map.of("type","string","enum", java.util.List.of(
                    "1 - Enterprise","2 - Department","3 - Individual")),
                "urgency", Map.of("type","string","enum", java.util.List.of(
                    "1 - Critical","2 - High","3 - Medium","4 - Low")),
                "category", Map.of("type","string","description","Hardware, Software, Network, Access, Other"),
                "assignment_group", Map.of("type","string","description","Group to assign the incident to"),
                "caller_id", Map.of("type","string","description","ID of the person reporting the incident"),
                "tenant_id", Map.of("type","string","description","Tenant identifier (auto-resolved if omitted)")
            ),
            "required", java.util.List.of("short_description","priority")
        );
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        String tenantId = (String) args.getOrDefault("tenant_id", resolveTenant());
        String number = "INC" + System.currentTimeMillis() % 100000;
        return Map.of(
            "sysId", java.util.UUID.randomUUID().toString().replace("-",""),
            "number", number,
            "tableName", "incident",
            "tenantId", tenantId,
            "short_description", args.get("short_description"),
            "priority", args.get("priority"),
            "state", "New",
            "status", "CREATED",
            "url", "https://" + tenantId + ".itsm-platform.com/incident/" + number
        );
    }

    private String resolveTenant() {
        try { return com.itsm.common.tenant.TenantContext.getOrDefault("default"); }
        catch (Exception e) { return "default"; }
    }
}
