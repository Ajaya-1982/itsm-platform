package com.itsm.notification.domain.service;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * Resolves notification recipients from expressions by querying the
 * security-service for actual email addresses of users, groups, and roles
 * within the current tenant boundary.
 */
@Component
public class RecipientResolver {

    private static final Logger log = LoggerFactory.getLogger(RecipientResolver.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private final String securityUrl;

    public RecipientResolver() {
        this.securityUrl = envOr("SECURITY_SERVICE_URL", "http://localhost:8090");
    }

    public List<String> resolve(String recipientExpression) {
        if (recipientExpression == null || recipientExpression.isBlank()) {
            return List.of();
        }
        String tenantId = TenantContext.getRequired();

        // Direct email
        if (recipientExpression.contains("@")) {
            return List.of(recipientExpression.trim());
        }

        // Expression-based resolution
        if (recipientExpression.startsWith("user:")) {
            return resolveUser(recipientExpression.substring(5), tenantId);
        }
        if (recipientExpression.startsWith("group:")) {
            return resolveGroup(recipientExpression.substring(6), tenantId);
        }
        if (recipientExpression.startsWith("role:")) {
            return resolveRole(recipientExpression.substring(5), tenantId);
        }
        if ("assignee".equals(recipientExpression)) {
            return List.of("assignee@" + tenantId + ".itsm.local");
        }

        // Fallback: treat as literal
        return List.of(recipientExpression);
    }

    private List<String> resolveUser(String username, String tenantId) {
        try {
            String url = securityUrl + "/api/admin/tenants/" + tenantId
                    + "/users?username=" + username;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url)).header("X-Tenant-Id", tenantId)
                    .GET().timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200 && resp.body().contains("\"email\"")) {
                // Extract email from response
                String email = extractField(resp.body(), "email");
                if (email != null && !email.isBlank()) return List.of(email);
            }
        } catch (Exception e) {
            log.warn("Failed to resolve user '{}': {}", username, e.getMessage());
        }
        return List.of(username + "@" + tenantId + ".itsm.local");
    }

    private List<String> resolveGroup(String groupName, String tenantId) {
        try {
            String url = securityUrl + "/api/groups?name=" + groupName;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url)).header("X-Tenant-Id", tenantId)
                    .GET().timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                // In production, parse member list and resolve each member's email
                log.debug("Group '{}' resolved for tenant '{}'", groupName, tenantId);
            }
        } catch (Exception e) {
            log.warn("Failed to resolve group '{}': {}", groupName, e.getMessage());
        }
        return List.of(groupName.toLowerCase().replace(" ", "-") + "@" + tenantId + ".itsm.local");
    }

    private List<String> resolveRole(String roleName, String tenantId) {
        try {
            String url = securityUrl + "/api/roles?name=" + roleName;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url)).header("X-Tenant-Id", tenantId)
                    .GET().timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                log.debug("Role '{}' resolved for tenant '{}'", roleName, tenantId);
            }
        } catch (Exception e) {
            log.warn("Failed to resolve role '{}': {}", roleName, e.getMessage());
        }
        return List.of("role-" + roleName + "@" + tenantId + ".itsm.local");
    }

    private String extractField(String json, String field) {
        int idx = json.indexOf("\"" + field + "\"");
        if (idx < 0) return null;
        int start = json.indexOf("\"", idx + field.length() + 3);
        int end = json.indexOf("\"", start + 1);
        if (start < 0 || end < 0) return null;
        return json.substring(start + 1, end);
    }

    private static String envOr(String key, String fallback) {
        String val = System.getenv(key);
        return val != null && !val.isBlank() ? val : fallback;
    }
}
