package com.itsm.mcp.server;

import com.itsm.common.tenant.TenantContext;
import com.itsm.mcp.protocol.McpError;
import com.itsm.mcp.protocol.McpMessage;
import com.itsm.mcp.protocol.McpTool;
import com.itsm.mcp.protocol.McpResource;
import com.itsm.mcp.security.McpAuthFilter;
import com.itsm.mcp.tools.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.*;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;

@Component
public class McpServer {

    private static final Logger log = LoggerFactory.getLogger(McpServer.class);
    private final Map<String, McpTool> tools = new ConcurrentHashMap<>();
    private final Map<String, McpResource> resources = new ConcurrentHashMap<>();
    private final List<SseEmitter> sseClients = new CopyOnWriteArrayList<>();
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    @Value("${mcp.transport:http-sse}")
    private String transportMode;

    public McpServer() {}

    @PostConstruct
    void registerTools() {
        registerTool(new CreateIncidentTool());
        registerTool(new CreateChangeRequestTool());
        registerTool(new ApproveRejectTool());
        registerTool(new GetMyTasksTool());
        registerTool(new ClaimTaskTool());
        registerTool(new CompleteTaskTool());
        registerTool(new QueryRecordsTool());
        registerTool(new ListTablesTool());
        registerTool(new SearchKnowledgeTool());
        registerTool(new GetWorkflowStatusTool());
        registerTool(new TransitionWorkflowTool());
        registerTool(new UploadFileTool());
        registerTool(new CreateTableTool());
        log.info("MCP Server ready — {} tools, {} resources", tools.size(), resources.size());
    }

    public void registerTool(McpTool tool) { tools.put(tool.name(), tool); }
    public void registerResource(McpResource resource) { resources.put(resource.uri(), resource); }

    /** Handles an MCP request and returns the response message. */
    public McpMessage handleRequest(McpMessage request) {
        String method = request.method();
        if (method == null) {
            return McpMessage.error(request.id(), McpError.INVALID_REQUEST, "Missing method");
        }

        return switch (method) {
            case "initialize" -> handleInitialize(request);
            case "tools/list" -> handleToolsList(request);
            case "tools/call" -> handleToolCall(request);
            case "resources/list" -> handleResourcesList(request);
            case "resources/read" -> handleResourceRead(request);
            case "notifications/initialized" -> McpMessage.success(request.id(), Map.of());
            case "ping" -> McpMessage.success(request.id(), Map.of());
            default -> McpMessage.error(request.id(), McpError.METHOD_NOT_FOUND,
                    "Unknown method: " + method);
        };
    }

    @SuppressWarnings("unchecked")
    private McpMessage handleInitialize(McpMessage req) {
        return McpMessage.success(req.id(), Map.of(
            "protocolVersion", "2024-11-05",
            "serverInfo", Map.of("name", "ITSM Platform MCP", "version", "1.0.0"),
            "capabilities", Map.of(
                "tools", Map.of("listChanged", true),
                "resources", Map.of("subscribe", false, "listChanged", true)
            )
        ));
    }

    private McpMessage handleToolsList(McpMessage req) {
        List<Map<String, Object>> toolList = tools.values().stream()
            .map(t -> Map.<String, Object>of(
                "name", t.name(),
                "description", t.description(),
                "inputSchema", t.inputSchema()))
            .toList();
        return McpMessage.success(req.id(), Map.of("tools", toolList));
    }

    @SuppressWarnings("unchecked")
    private McpMessage handleToolCall(McpMessage req) {
        Map<String, Object> params = req.params();
        if (params == null) return McpMessage.error(req.id(), McpError.INVALID_PARAMS, "Missing params");
        String toolName = (String) params.get("name");
        Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", Map.of());

        McpTool tool = tools.get(toolName);
        if (tool == null) return McpMessage.error(req.id(), McpError.METHOD_NOT_FOUND,
                "Tool not found: " + toolName);

        try {
            Map<String, Object> result = tool.execute(arguments);
            return McpMessage.success(req.id(), Map.of("content", List.of(Map.of(
                "type", "text",
                "text", toJson(result)
            ))));
        } catch (Exception e) {
            return McpMessage.error(req.id(), McpError.INTERNAL_ERROR,
                    toolName + " failed: " + e.getMessage());
        }
    }

    private McpMessage handleResourcesList(McpMessage req) {
        List<Map<String, Object>> resourceList = resources.values().stream()
            .map(r -> Map.<String, Object>of("uri", r.uri(), "name", r.name(),
                    "description", r.description(), "mimeType", r.mimeType()))
            .toList();
        return McpMessage.success(req.id(), Map.of("resources", resourceList));
    }

    @SuppressWarnings("unchecked")
    private McpMessage handleResourceRead(McpMessage req) {
        String uri = (String) req.params().get("uri");
        McpResource resource = resources.get(uri);
        if (resource == null)
            return McpMessage.error(req.id(), McpError.METHOD_NOT_FOUND, "Resource not found: " + uri);
        Map<String, Object> contents = resource.read();
        return McpMessage.success(req.id(), Map.of("contents", List.of(Map.of(
            "uri", uri, "mimeType", resource.mimeType(), "text", toJson(contents)))));
    }

    /** Adds an SSE client for streaming tool results. */
    public SseEmitter createSseConnection() {
        SseEmitter emitter = new SseEmitter(0L);
        sseClients.add(emitter);
        emitter.onCompletion(() -> sseClients.remove(emitter));
        emitter.onTimeout(() -> sseClients.remove(emitter));
        return emitter;
    }

    /** Broadcasts a notification to all SSE clients. */
    public void broadcast(Map<String, Object> notification) {
        for (SseEmitter client : sseClients) {
            try {
                client.send(SseEmitter.event().name("notification").data(notification));
            } catch (Exception e) {
                sseClients.remove(client);
            }
        }
    }

    private String toJson(Object obj) {
        try { return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj); }
        catch (Exception e) { return "{}"; }
    }

    public Map<String, McpTool> getTools() { return tools; }
}
