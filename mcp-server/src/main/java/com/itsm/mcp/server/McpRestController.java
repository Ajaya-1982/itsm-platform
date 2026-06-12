package com.itsm.mcp.server;

import com.itsm.mcp.protocol.McpMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

/**
 * REST endpoint for MCP protocol over HTTP.
 * Compatible with ChatGPT plugins, Copilot extensions, and generic MCP clients.
 */
@RestController
@RequestMapping("/mcp")
public class McpRestController {

    private final McpServer mcpServer;

    public McpRestController(McpServer mcpServer) { this.mcpServer = mcpServer; }

    /** Main MCP endpoint — JSON-RPC over HTTP POST. */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> handlePost(@RequestBody String body) {
        McpMessage request = McpMessage.fromJson(body);
        McpMessage response = mcpServer.handleRequest(request);
        return ResponseEntity.ok(response.toJson());
    }

    /** SSE streaming endpoint for server-initiated notifications. */
    @GetMapping("/sse")
    public SseEmitter stream() {
        return mcpServer.createSseConnection();
    }

    /** Health check for MCP server. */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "protocol", "mcp-2024-11-05",
            "tools", mcpServer.getTools().size(),
            "transport", "http-sse"
        ));
    }

    /** List available tools — for ChatGPT plugin manifest. */
    @GetMapping("/.well-known/tools.json")
    public ResponseEntity<Map<String, Object>> toolsManifest() {
        return ResponseEntity.ok(Map.of(
            "name", "ITSM Platform",
            "description", "Enterprise IT Service Management — create incidents, approve changes, manage workflows",
            "url", "https://itsm-platform.com/mcp",
            "tools", mcpServer.getTools().values().stream()
                .map(t -> Map.of("name", t.name(), "description", t.description()))
                .toList()
        ));
    }
}
