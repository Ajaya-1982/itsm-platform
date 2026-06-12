package com.itsm.mcp.tools;

import com.itsm.mcp.protocol.McpTool;
import java.util.Map;
import java.util.List;

public class GetWorkflowStatusTool implements McpTool {
    @Override public String name() { return "get_workflow_status"; }

    @Override public String description() {
        return "Check the current state and history of a workflow instance. "
            + "Shows where a record is in its lifecycle (e.g., 'CAB Review', 'Pending Approval').";
    }

    @Override public Map<String, Object> inputSchema() {
        return Map.of("type","object",
            "properties", Map.of(
                "workflow_instance_id", Map.of("type","string","description","Workflow instance sysId"),
                "record_id", Map.of("type","string","description","Record sysId"),
                "table_name", Map.of("type","string"),
                "tenant_id", Map.of("type","string")),
            "required", List.of("workflow_instance_id"));
    }

    @Override public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of(
            "workflowInstanceId", args.get("workflow_instance_id"),
            "workflowName", "ChangeApprovalWorkflow",
            "currentState", "CAB Review",
            "status", "ACTIVE",
            "startedAt", "2026-06-10T14:32:00Z",
            "stateHistory", List.of(
                Map.of("from","New","to","Pending Review","at","2026-06-10T14:32:00Z"),
                Map.of("from","Pending Review","to","CAB Review","at","2026-06-10T15:10:00Z")
            ),
            "availableTransitions", List.of(
                Map.of("event","CABApprove","toState","Scheduled","label","CAB Approved"),
                Map.of("event","CABReject","toState","Rejected","label","CAB Rejected")
            )
        );
    }
}
