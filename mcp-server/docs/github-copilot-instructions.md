# ITSM Platform — GitHub Copilot Extension

## Setup

1. In VS Code / GitHub Copilot Chat, open settings
2. Add the MCP server configuration:

```json
{
  "mcp": {
    "servers": {
      "itsm-platform": {
        "command": "java",
        "args": ["-jar", "mcp-server-1.0.0-SNAPSHOT.jar", "--mcp.transport=stdio"],
        "env": {
          "MCP_API_KEY": "itsm-mcp-key-change-me",
          "X-Tenant-Id": "acme-corp"
        }
      }
    }
  }
}
```

## Available Tools

Once connected, Copilot can invoke these tools directly:

| Tool | What it does |
|------|-------------|
| `create_incident` | Log a new incident |
| `create_change_request` | Submit a change request |
| `approve_reject` | Approve or reject pending items |
| `get_my_tasks` | List your assigned tasks |
| `claim_task` | Claim a task from queue |
| `complete_task` | Complete a task with form data |
| `query_records` | Search records in any table |
| `list_tables` | List available dynamic tables |
| `search_knowledge` | Search knowledge base |
| `get_workflow_status` | Check workflow state |
| `transition_workflow` | Advance a workflow |
| `upload_file` | Attach a file to a record |
| `create_table` | Create a new entity |

## Example Conversations

**Creating an incident:**
> User: "The payment gateway is returning 504 errors. Log a P1 incident."
> Copilot: *calls create_incident with priority="1 - Critical", impact="Enterprise"*
> "Incident INC00042 created. Assigned to IT-Support group."

**Approving a change:**
> User: "Approve the CAB request for change CR-042."
> Copilot: *calls approve_reject with decision="approve"*
> "Change CR-042 approved. Moving to Scheduled state."
