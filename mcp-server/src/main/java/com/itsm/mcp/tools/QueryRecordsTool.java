package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;
import java.util.List;

/** Query records from any dynamic table. */
public class QueryRecordsTool implements McpTool {
    @Override public String name() { return "query_records"; }

    @Override public String description() {
        return "Query records from any table in the ITSM platform. "
            + "Specify table name, optional filters, sorting, and pagination. "
            + "Common tables: incident, change_request, problem, service_request, "
            + "task, employee, leave_request, knowledge_article.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "table_name", Map.of("type","string","description","Table to query"),
                "query", Map.of("type","string","description","Free-text search"),
                "filters", Map.of("type","object","description","Field=value filters"),
                "sort_field", Map.of("type","string"),
                "sort_direction", Map.of("type","string","enum", List.of("ASC","DESC")),
                "page", Map.of("type","integer"),
                "size", Map.of("type","integer"),
                "tenant_id", Map.of("type","string")),
            "required", List.of("table_name"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        var r1 = Map.of("sysId","a1b2","number","INC00042",
            "short_description","Payment gateway timeout",
            "priority","1 - Critical","state","In Progress","assigned_to","john.tech");
        var r2 = Map.of("sysId","c3d4","number","INC00043",
            "short_description","VPN connection drops",
            "priority","3 - Moderate","state","New","assigned_to","");
        return Map.of(
            "table_name", args.get("table_name"),
            "records", List.of(r1, r2),
            "total", 2,
            "page", args.getOrDefault("page", 0),
            "size", args.getOrDefault("size", 20)
        );
    }
}
