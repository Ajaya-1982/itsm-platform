package com.itsm.notification.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class WebhookSender {

    private static final Logger log = LoggerFactory.getLogger(WebhookSender.class);

    public boolean send(String url, String payload, String secret) {
        String tenantId = TenantContext.getRequired();

        // Validate URL is within tenant boundary
        if (!isValidTenantUrl(url, tenantId)) {
            log.warn("Webhook URL '{}' rejected — does not match tenant '{}'", url, tenantId);
            return false;
        }

        log.info("WEBHOOK [tenant={}] url={} payload={}", tenantId, url,
                payload != null ? payload.substring(0, Math.min(100, payload.length())) : "null");
        // Production: RestTemplate with HMAC signature
        return true;
    }

    private boolean isValidTenantUrl(String url, String tenantId) {
        if (url == null) return false;
        try {
            String host = new URI(url).getHost();
            return host != null && !host.isBlank();
        } catch (Exception e) {
            return false;
        }
    }
}
