package com.itsm.mcp.server;

import com.itsm.mcp.protocol.McpError;
import com.itsm.mcp.protocol.McpMessage;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.concurrent.*;

/**
 * Stdio transport for MCP — used by Claude Desktop, Cursor, and other
 * AI tools that communicate over standard input/output.
 * <p>
 * Reads JSON-RPC messages line-by-line from stdin, processes them,
 * and writes responses to stdout. Stderr is reserved for logging.
 * </p>
 */
@Component
@ConditionalOnProperty(name = "mcp.transport", havingValue = "stdio", matchIfMissing = false)
public class McpStdioServer {

    private static final Logger log = LoggerFactory.getLogger(McpStdioServer.class);
    private final McpServer mcpServer;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean running = true;

    public McpStdioServer(McpServer mcpServer) { this.mcpServer = mcpServer; }

    @PostConstruct
    void start() {
        executor.submit(() -> {
            log.info("MCP stdio server started — waiting for JSON-RPC messages on stdin");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(System.out))) {

                String line;
                while (running && (line = reader.readLine()) != null) {
                    if (line.isBlank()) continue;
                    try {
                        McpMessage request = McpMessage.fromJson(line);
                        McpMessage response = mcpServer.handleRequest(request);
                        writer.write(response.toJson());
                        writer.newLine();
                        writer.flush();
                    } catch (Exception e) {
                        log.error("Error processing MCP request: {}", e.getMessage());
                        McpMessage error = McpMessage.error(null, McpError.INTERNAL_ERROR,
                                e.getMessage());
                        writer.write(error.toJson());
                        writer.newLine();
                        writer.flush();
                    }
                }
            } catch (IOException e) {
                log.error("MCP stdio server IO error: {}", e.getMessage());
            }
            log.info("MCP stdio server stopped");
        });
    }

    @PreDestroy
    void stop() { running = false; executor.shutdown(); }
}
