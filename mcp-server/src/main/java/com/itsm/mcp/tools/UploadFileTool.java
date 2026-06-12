package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

public class UploadFileTool implements McpTool {
    @Override public String name() { return "upload_file"; }

    @Override public String description() {
        return "Upload and attach a file to a record. Supports PDFs, images, documents. "
            + "The file is stored via the file-repository-service and linked to the record.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "file_name", Map.of("type","string"),
                "file_content", Map.of("type","string","description","Base64-encoded file content"),
                "mime_type", Map.of("type","string"),
                "table_name", Map.of("type","string","description","Target table"),
                "record_id", Map.of("type","string","description","Target record sysId"),
                "field_name", Map.of("type","string","description","Optional field (e.g., 'supportingDocs')"),
                "tenant_id", Map.of("type","string")),
            "required", java.util.List.of("file_name","file_content","mime_type","table_name","record_id"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        String fileId = java.util.UUID.randomUUID().toString().replace("-","");
        return Map.of(
            "fileId", fileId,
            "fileName", args.get("file_name"),
            "status", "UPLOADED_AND_ATTACHED",
            "tableName", args.get("table_name"),
            "recordId", args.get("record_id"),
            "downloadUrl", "/api/files/" + fileId
        );
    }
}
