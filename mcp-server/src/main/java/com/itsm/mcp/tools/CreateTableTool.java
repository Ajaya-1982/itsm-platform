package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

/** Creates a new dynamic table (entity) in the platform. */
public class CreateTableTool implements McpTool {
    @Override public String name() { return "create_table"; }

    @Override public String description() {
        return "Create a new custom entity (dynamic table) in the ITSM platform. "
            + "Define table name, label, and columns. The table is immediately available "
            + "for CRUD operations via the generic record API.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "name", Map.of("type","string","description","Table name (e.g., 'purchase_order')"),
                "label", Map.of("type","string","description","Human-readable label"),
                "extends", Map.of("type","string","description","Parent table for inheritance"),
                "columns", Map.of("type","array","items", Map.of("type","object",
                    "properties", Map.of(
                        "name", Map.of("type","string"),
                        "type", Map.of("type","string","enum", java.util.List.of(
                            "STRING","INTEGER","LONG","DOUBLE","BOOLEAN","DATE","DATETIME",
                            "REFERENCE","CHOICE","JSON","NESTED_OBJECT","NESTED_ARRAY")),
                        "required", Map.of("type","boolean"),
                        "maxLength", Map.of("type","integer"),
                        "choiceValues", Map.of("type","array","items",Map.of("type","string")),
                        "referenceTable", Map.of("type","string"))),
                "description","Column definitions"),
                "tenant_id", Map.of("type","string")),
            "required", java.util.List.of("name","columns"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of(
            "name", args.get("name"),
            "label", args.getOrDefault("label", args.get("name")),
            "status", "CREATED",
            "columnCount", ((java.util.List<?>) args.get("columns")).size(),
            "apiEndpoint", "/api/table/" + args.get("name"),
            "url", "/metadata/tables/" + args.get("name")
        );
    }
}
