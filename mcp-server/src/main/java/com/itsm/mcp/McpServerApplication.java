package com.itsm.mcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP (Model Context Protocol) Server for the ITSM Platform.
 * <p>
 * Enables AI assistants (ChatGPT, Claude, Copilot, Gemini) to interact
 * with the ITSM platform — create incidents, approve changes, query
 * records, manage workflows, and search knowledge — all through a
 * standardized protocol.
 * </p>
 */
@SpringBootApplication
public class McpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }
}
