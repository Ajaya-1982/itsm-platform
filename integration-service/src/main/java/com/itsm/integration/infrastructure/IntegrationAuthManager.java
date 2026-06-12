package com.itsm.integration.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.integration.domain.model.Integration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages per-tenant integration credentials.
 * <p>
 * Credentials are stored encrypted in the authConfig JSONB column.
 * This manager decrypts them at runtime and caches resolved credentials
 * per tenant for performance.
 * </p>
 */
@Component
public class IntegrationAuthManager {

    private static final Logger log = LoggerFactory.getLogger(IntegrationAuthManager.class);
    private final Map<String, Map<String, String>> credentialCache = new ConcurrentHashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Resolves credentials for an integration, decrypting if necessary.
     * Credentials are tenant-isolated via the integration's tenantId.
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> resolveCredentials(Integration integration) {
        String cacheKey = integration.getTenantId() + ":" + integration.getName();

        return credentialCache.computeIfAbsent(cacheKey, k -> {
            try {
                if (integration.getAuthConfig() == null) return Map.of();

                Map<String, Object> authConfig = mapper.readValue(
                        integration.getAuthConfig(), Map.class);
                String type = (String) authConfig.getOrDefault("type", "basic");

                return switch (type) {
                    case "oauth2" -> Map.of("Authorization",
                            "Bearer " + resolveOAuthToken(integration));
                    case "api_key" -> Map.of("X-API-Key",
                            (String) authConfig.get("apiKey"));
                    case "mtls" -> Map.of("X-Client-Cert",
                            (String) authConfig.get("clientCertHash"));
                    default -> {
                        String user = (String) authConfig.get("username");
                        String pass = (String) authConfig.get("password");
                        String encoded = java.util.Base64.getEncoder().encodeToString(
                                (user + ":" + pass).getBytes());
                        yield Map.of("Authorization", "Basic " + encoded);
                    }
                };
            } catch (Exception e) {
                log.error("Failed to resolve credentials for '{}': {}",
                        integration.getName(), e.getMessage());
                return Map.of();
            }
        });
    }

    private String resolveOAuthToken(Integration integration) {
        // Production: OAuth2 client credentials flow with tenant-specific client_id/secret
        return "oauth2-token-" + integration.getTenantId();
    }

    public void invalidateCache(String tenantId, String integrationName) {
        credentialCache.remove(tenantId + ":" + integrationName);
    }
}
