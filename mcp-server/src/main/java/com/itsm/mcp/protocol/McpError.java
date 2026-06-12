package com.itsm.mcp.protocol;

public record McpError(int code, String message, Object data) {
    public McpError(int code, String message) { this(code, message, null); }

    // Standard JSON-RPC error codes
    public static final int PARSE_ERROR = -32700;
    public static final int INVALID_REQUEST = -32600;
    public static final int METHOD_NOT_FOUND = -32601;
    public static final int INVALID_PARAMS = -32602;
    public static final int INTERNAL_ERROR = -32603;
    public static final int AUTH_ERROR = -32001;
    public static final int TENANT_NOT_FOUND = -32002;
    public static final int RECORD_NOT_FOUND = -32003;
}
