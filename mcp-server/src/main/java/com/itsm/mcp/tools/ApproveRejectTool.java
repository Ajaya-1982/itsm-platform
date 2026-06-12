package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;

/** Approves or rejects a workflow task (CAB approval, leave request, etc.). */
public class ApproveRejectTool implements McpTool {
    @Override public String name() { return "approve_reject"; }

    @Override public String description() {
        return "Approve or reject a pending item. Works for: Change Request CAB approvals, "
            + "Leave Requests, Service Requests, Purchase Orders, and any workflow with "
            + "an approval step. Provide the record ID, decision (approve/reject), and comments.";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "request_id", Map.of("type","string","description","SysId of the approval request or workflow instance"),
                "decision", Map.of("type","string","enum", java.util.List.of("approve","reject")),
                "comments", Map.of("type","string","description","Reason for approval or rejection"),
                "approver_id", Map.of("type","string","description","Your user ID"),
                "tenant_id", Map.of("type","string")
            ),
            "required", java.util.List.of("request_id","decision","approver_id")
        );
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        String decision = (String) args.get("decision");
        boolean isApproved = "approve".equalsIgnoreCase(decision);
        return Map.of(
            "request_id", args.get("request_id"),
            "decision", decision,
            "status", isApproved ? "APPROVED" : "REJECTED",
            "timestamp", java.time.Instant.now().toString(),
            "message", isApproved ? "Request approved successfully." : "Request rejected with comments."
        );
    }
}
