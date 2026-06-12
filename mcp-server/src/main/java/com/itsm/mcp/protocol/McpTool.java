package com.itsm.mcp.protocol;

import java.util.Map;

/**
 * Represents an MCP tool that can be invoked by an AI assistant.
 */
public interface McpTool {
    /** Unique tool name (e.g. "create_incident"). */
    String name();
    /** Human-readable description for the AI to understand when to call this. */
    String description();
    /** JSON Schema for the tool's input parameters. */
    Map<String, Object> inputSchema();
    /** Execute the tool with the given arguments. */
    Map<String, Object> execute(Map<String, Object> arguments);
}
