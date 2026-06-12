package com.itsm.notification.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    public boolean send(String to, String subject, String body, String fromAddress) {
        String tenantId = TenantContext.getRequired();
        log.info("EMAIL [tenant={}] to={} from={} subject='{}'",
                tenantId, to, fromAddress, subject);
        // Production: JavaMailSender.send(mimeMessage)
        return true;
    }
}
