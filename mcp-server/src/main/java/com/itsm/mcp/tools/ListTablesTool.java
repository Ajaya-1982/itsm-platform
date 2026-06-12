package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;
import java.util.List;

public class ListTablesTool implements McpTool {
    @Override public String name() { return "list_tables"; }

    @Override public String description() {
        return "List all available dynamic tables in the current tenant. "
            + "Returns table name, label, and whether it extends another table.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of("tenant_id", Map.of("type","string")));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of("tables", List.of(
            Map.of("name","task","label","Task","superClass",null,"isAbstract",true),
            Map.of("name","incident","label","Incident","superClass","task","isAbstract",false),
            Map.of("name","problem","label","Problem","superClass","task","isAbstract",false),
            Map.of("name","change_request","label","Change Request","superClass","task","isAbstract",false),
            Map.of("name","service_request","label","Service Request","superClass","task","isAbstract",false),
            Map.of("name","leave_request","label","Leave Request","superClass",null,"isAbstract",false),
            Map.of("name","knowledge_article","label","Knowledge Article","superClass",null,"isAbstract",false),
            Map.of("name","employee","label","Employee","superClass",null,"isAbstract",false)
        ), "count", 8);
    }
}
