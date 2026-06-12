package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;
import java.util.List;

public class SearchKnowledgeTool implements McpTool {
    @Override public String name() { return "search_knowledge"; }

    @Override public String description() {
        return "Search the knowledge base for articles related to a query. "
            + "Useful for finding solutions to incidents, known errors, or how-to guides.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "query", Map.of("type","string","description","Search terms"),
                "category", Map.of("type","string"),
                "max_results", Map.of("type","integer"),
                "tenant_id", Map.of("type","string")),
            "required", List.of("query"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of("articles", List.of(
            Map.of("id","KB-001","title","Resolving Payment Gateway 504 Errors",
                "category","Known Error","helpfulCount",42,"status","Published",
                "snippet","...increase the database connection pool size from 20 to 100..."),
            Map.of("id","KB-002","title","How to Reset VPN Access",
                "category","How-To","helpfulCount",28,"status","Published",
                "snippet","...go to the self-service portal and select VPN Reset...")
        ), "totalHits", 2, "query", args.get("query"));
    }
}
