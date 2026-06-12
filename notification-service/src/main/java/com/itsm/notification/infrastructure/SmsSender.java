package com.itsm.notification.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsSender {

    private static final Logger log = LoggerFactory.getLogger(SmsSender.class);

    public boolean send(String toPhone, String message, String apiKey) {
        String tenantId = TenantContext.getRequired();
        log.info("SMS [tenant={}] to={} body='{}'", tenantId, toPhone, message);
        // Production: Twilio adapter with per-tenant API key
        return true;
    }
}
