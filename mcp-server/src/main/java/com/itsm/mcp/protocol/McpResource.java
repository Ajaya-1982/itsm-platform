package com.itsm.mcp.protocol;

import java.util.Map;

/** MCP Resource — exposes platform data to AI assistants. */
public interface McpResource {
    String uri();
    String name();
    String description();
    String mimeType();
    Map<String, Object> read();
}
