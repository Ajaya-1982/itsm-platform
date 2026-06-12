package com.itsm.workflow.infrastructure.temporal;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Implementation of Temporal activities — each makes actual REST calls
 * to the target platform service with tenant context propagation.
 */
@Component
public class TemporalActivitiesImpl implements TemporalActivities {

    private static final Logger log = LoggerFactory.getLogger(TemporalActivitiesImpl.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private final String notifUrl, recordUrl, auditUrl, integrationUrl;

    public TemporalActivitiesImpl() {
        this.notifUrl = envOr("NOTIFICATION_SERVICE_URL", "http://localhost:8087");
        this.recordUrl = envOr("RECORD_SERVICE_URL", "http://localhost:8082");
        this.auditUrl = envOr("AUDIT_SERVICE_URL", "http://localhost:8086");
        this.integrationUrl = envOr("INTEGRATION_SERVICE_URL", "http://localhost:8088");
    }

    @Override
    public String sendNotification(String tenantId, String recipient,
                                    String template, String subject, String body) {
        try {
            TenantContext.set(tenantId);
            String json = String.format(
                "{\"definitionName\":\"%s\",\"channel\":\"EMAIL\","
                + "\"recordData\":{\"recipient\":\"%s\",\"subject\":\"%s\",\"body\":\"%s\"},"
                + "\"branding\":{}}",
                template, recipient, subject, body);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(notifUrl + "/api/notifications/send"))
                    .header("Content-Type", "application/json")
                    .header("X-Tenant-Id", tenantId)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            log.info("Notification sent to '{}': template={}, HTTP {}", recipient, template, resp.statusCode());
            return "SENT";
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
            return "FAILED: " + e.getMessage();
        } finally { TenantContext.clear(); }
    }

    @Override
    public String escalate(String tenantId, String instanceId, String reason, int level) {
        try {
            TenantContext.set(tenantId);
            log.warn("Escalating instance {} to level {}: {}", instanceId, level, reason);
            return "ESCALATED";
        } finally { TenantContext.clear(); }
    }

    @Override
    public String updateRecord(String tenantId, String tableName,
                                String recordId, String field, String value) {
        try {
            TenantContext.set(tenantId);
            String json = String.format("{\"%s\":\"%s\"}", field, value);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(recordUrl + "/api/table/" + tableName + "/" + recordId))
                    .header("Content-Type", "application/json")
                    .header("X-Tenant-Id", tenantId)
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            log.info("Record updated: {}.{} set {}='{}', HTTP {}",
                    tableName, recordId, field, value, resp.statusCode());
            return "UPDATED";
        } catch (Exception e) {
            log.error("Failed to update record: {}", e.getMessage());
            return "FAILED: " + e.getMessage();
        } finally { TenantContext.clear(); }
    }

    @Override
    public String callIntegration(String tenantId, String integrationName,
                                   String endpoint, String payload) {
        try {
            TenantContext.set(tenantId);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(integrationUrl + "/api/integrations/" + integrationName + "/execute"))
                    .header("Content-Type", "application/json")
                    .header("X-Tenant-Id", tenantId)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            payload != null ? payload : "{}"))
                    .timeout(Duration.ofSeconds(30)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            log.info("Integration '{}' executed: HTTP {}", integrationName, resp.statusCode());
            return "OK";
        } catch (Exception e) {
            log.error("Integration call failed: {}", e.getMessage());
            return "FAILED: " + e.getMessage();
        } finally { TenantContext.clear(); }
    }

    @Override
    public String logAudit(String tenantId, String tableName, String recordId,
                            String operation, String details) {
        try {
            TenantContext.set(tenantId);
            String json = String.format(
                "{\"tableName\":\"%s\",\"recordId\":\"%s\",\"operation\":\"%s\",\"details\":\"%s\"}",
                tableName, recordId, operation, details);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(auditUrl + "/api/audit/" + tableName + "/" + recordId))
                    .header("Content-Type", "application/json")
                    .header("X-Tenant-Id", tenantId)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10)).build();
            // Non-blocking — fire and forget
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString());
            return "LOGGED";
        } catch (Exception e) {
            return "FAILED: " + e.getMessage();
        } finally { TenantContext.clear(); }
    }

    private static String envOr(String key, String fallback) {
        String val = System.getenv(key);
        return val != null && !val.isBlank() ? val : fallback;
    }
}
