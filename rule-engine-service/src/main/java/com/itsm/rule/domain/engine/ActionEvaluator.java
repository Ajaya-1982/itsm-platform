package com.itsm.rule.domain.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.model.RuleAction;
import com.itsm.rule.domain.model.RuleContext;
import org.mvel2.MVEL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Evaluates rule actions. Three actions are fully implemented:
 * <ul>
 *   <li><b>SET_FIELD</b> — MVEL-evaluates an expression and mutates the record in-place.</li>
 *   <li><b>RUN_SCRIPT</b> — executes an arbitrary MVEL script with the record context.</li>
 *   <li><b>THROW_ERROR</b> — throws {@code RuleExecutionException} which rolls back the TX.</li>
 *   <li><b>LOG</b> — evaluates an MVEL expression and writes the result to the log.</li>
 * </ul>
 * Three actions delegate to external services via REST:
 * <ul>
 *   <li><b>CALL_WORKFLOW</b> — POSTs to workflow-service to start or transition a workflow.</li>
 *   <li><b>SEND_NOTIFICATION</b> — POSTs to notification-service.</li>
 *   <li><b>CALL_API</b> — makes an arbitrary HTTP call to an external endpoint.</li>
 * </ul>
 */
@Component
public class ActionEvaluator {

    private static final Logger log = LoggerFactory.getLogger(ActionEvaluator.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String workflowServiceUrl;
    private final String notificationServiceUrl;

    public ActionEvaluator() {
        // Resolved from env vars or service discovery
        this.workflowServiceUrl = envOr("WORKFLOW_SERVICE_URL", "http://localhost:8083");
        this.notificationServiceUrl = envOr("NOTIFICATION_SERVICE_URL", "http://localhost:8087");
    }

    // ── Public entry point ────────────────────────────────────────

    public void evaluate(RuleAction action, RuleContext context,
                          Map<String, Object> record) {
        switch (action.type()) {
            case RuleAction.SET_FIELD          -> executeSetField(action, record, context);
            case RuleAction.SEND_NOTIFICATION  -> executeNotification(action, context);
            case RuleAction.RUN_SCRIPT         -> executeScript(action, context, record);
            case RuleAction.CALL_WORKFLOW      -> executeWorkflow(action, context);
            case RuleAction.THROW_ERROR        -> executeThrowError(action, context);
            case RuleAction.LOG                -> executeLog(action, context);
            case RuleAction.CALL_API           -> executeApi(action, context);
            default -> log.warn("Unknown action type: {}", action.type());
        }
    }

    // ── Implemented actions ───────────────────────────────────────

    /** Fully implemented — mutates the record in-place via MVEL. */
    private void executeSetField(RuleAction action, Map<String, Object> record,
                                  RuleContext context) {
        Object value = MVEL.eval(action.expression(),
                Map.of("current", record, "previous", context.previous()));
        record.put(action.target(), value);
        log.debug("SET_FIELD: {} = {}", action.target(), value);
    }

    /** Fully implemented — executes an MVEL script with full context. */
    private void executeScript(RuleAction action, RuleContext context,
                                Map<String, Object> record) {
        MVEL.eval(action.expression(),
                Map.of("current", record, "previous", context.previous(),
                        "tenantId", context.tenantId()));
        log.debug("RUN_SCRIPT executed: {}", action.expression());
    }

    /** Fully implemented — throws a rule violation that rolls back the transaction. */
    private void executeThrowError(RuleAction action, RuleContext context) {
        String msg = action.expression() != null ? action.expression() : "Rule violation";
        throw new com.itsm.common.exception.RuleExecutionException(action.target(), msg);
    }

    /** Fully implemented — evaluates MVEL expression and logs the result. */
    private void executeLog(RuleAction action, RuleContext context) {
        Object result = MVEL.eval(action.expression(),
                Map.of("current", context.current()));
        log.info("RULE LOG [{}]: {}", action.target(), result);
    }

    // ── Delegated actions (call external services via REST) ───────

    /**
     * Calls the workflow-service to start or transition a workflow.
     * <p>
     * The {@code configuration} map specifies the operation:
     * <ul>
     *   <li>{@code operation: "start"} — starts a new workflow instance.
     *       Requires {@code workflowName} and {@code recordId}.</li>
     *   <li>{@code operation: "transition"} — advances an existing instance.
     *       Requires {@code instanceId} and {@code event}.</li>
     * </ul>
     * </p>
     */
    private void executeWorkflow(RuleAction action, RuleContext context) {
        Map<String, Object> cfg = action.configuration();
        if (cfg == null) {
            log.warn("CALL_WORKFLOW: no configuration — skipping. target={}", action.target());
            return;
        }
        String operation = (String) cfg.getOrDefault("operation", "start");
        String tenantId = TenantContext.getRequired();

        try {
            if ("start".equals(operation)) {
                String wfName = (String) cfg.getOrDefault("workflowName", action.target());
                String recordId = (String) cfg.getOrDefault("recordId",
                        String.valueOf(context.current().get("sysId")));
                String tableName = context.tableName();

                Map<String, Object> body = Map.of(
                        "recordId", recordId,
                        "tableName", tableName,
                        "context", Map.of("initiatedBy", "rule-engine")
                );

                String url = workflowServiceUrl + "/api/workflows/" + wfName + "/start";
                int status = post(url, body, tenantId);
                log.info("CALL_WORKFLOW: started '{}' for record {} on table '{}' "
                         + "(HTTP {})", wfName, recordId, tableName, status);

            } else if ("transition".equals(operation)) {
                String instanceId = (String) cfg.get("instanceId");
                String event = (String) cfg.getOrDefault("event", action.expression());

                Map<String, Object> body = Map.of("event", event, "data", Map.of());
                String url = workflowServiceUrl + "/api/workflows/instances/"
                             + instanceId + "/transition";
                int status = post(url, body, tenantId);
                log.info("CALL_WORKFLOW: transitioned instance '{}' with event '{}' "
                         + "(HTTP {})", instanceId, event, status);
            }
        } catch (Exception e) {
            log.error("CALL_WORKFLOW failed: target={}, tenant={}, error={}",
                      action.target(), tenantId, e.getMessage());
        }
    }

    /** Calls the notification-service to send a notification. */
    private void executeNotification(RuleAction action, RuleContext context) {
        String templateName = action.target();
        String tenantId = TenantContext.getRequired();

        try {
            Map<String, Object> body = Map.of(
                    "definitionName", templateName,
                    "channel", action.configuration() != null
                            ? action.configuration().getOrDefault("channel", "EMAIL")
                            : "EMAIL",
                    "recordData", context.current(),
                    "branding", Map.of()
            );

            String url = notificationServiceUrl + "/api/notifications/send";
            int status = post(url, body, tenantId);
            log.info("SEND_NOTIFICATION: template='{}', tenant={}, channel={} "
                     + "(HTTP {})", templateName, tenantId,
                     body.get("channel"), status);
        } catch (Exception e) {
            log.error("SEND_NOTIFICATION failed: template='{}', tenant={}, error={}",
                      templateName, tenantId, e.getMessage());
        }
    }

    /** Makes an arbitrary HTTP call to an external API endpoint. */
    @SuppressWarnings("unchecked")
    private void executeApi(RuleAction action, RuleContext context) {
        Map<String, Object> cfg = action.configuration();
        if (cfg == null) {
            log.warn("CALL_API: no configuration — skipping. target={}", action.target());
            return;
        }

        String url = action.target();
        String method = ((String) cfg.getOrDefault("method", "POST")).toUpperCase();
        String body = action.expression();
        String tenantId = TenantContext.getRequired();

        try {
            int status = call(url, method, body, tenantId);
            log.info("CALL_API: {} {} (HTTP {})", method, url, status);
        } catch (Exception e) {
            log.error("CALL_API failed: url={}, tenant={}, error={}",
                      url, tenantId, e.getMessage());
        }
    }

    // ── HTTP helpers ──────────────────────────────────────────────

    private int post(String url, Object body, String tenantId) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("X-Tenant-Id", tenantId)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .timeout(Duration.ofSeconds(30))
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        return resp.statusCode();
    }

    private int call(String url, String method, String body, String tenantId)
            throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("X-Tenant-Id", tenantId)
                .timeout(Duration.ofSeconds(30));

        HttpRequest req = switch (method) {
            case "GET"    -> builder.GET().build();
            case "PUT"    -> builder.PUT(HttpRequest.BodyPublishers.ofString(
                                     body != null ? body : "{}")).build();
            case "DELETE" -> builder.DELETE().build();
            default       -> builder.POST(HttpRequest.BodyPublishers.ofString(
                                     body != null ? body : "{}")).build();
        };

        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        return resp.statusCode();
    }

    private static String envOr(String key, String fallback) {
        String val = System.getenv(key);
        return val != null && !val.isBlank() ? val : fallback;
    }
}
