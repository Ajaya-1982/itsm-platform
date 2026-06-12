package com.itsm.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record McpMessage(
    String jsonrpc,
    String id,
    String method,
    Map<String, Object> params,
    Map<String, Object> result,
    McpError error
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static McpMessage request(String id, String method, Map<String, Object> params) {
        return new McpMessage("2.0", id, method, params, null, null);
    }

    public static McpMessage success(String id, Map<String, Object> result) {
        return new McpMessage("2.0", id, null, null, result, null);
    }

    public static McpMessage error(String id, int code, String message) {
        return new McpMessage("2.0", id, null, null, null, new McpError(code, message));
    }

    public static McpMessage fromJson(String json) {
        try { return MAPPER.readValue(json, McpMessage.class); }
        catch (Exception e) { return error(null, -32700, "Parse error: " + e.getMessage()); }
    }

    public String toJson() {
        try { return MAPPER.writeValueAsString(this); }
        catch (Exception e) { return "{}"; }
    }

    public boolean isRequest() { return method != null; }
    public boolean isNotification() { return id == null && method != null; }
    public boolean isResponse() { return result != null || error != null; }
}
