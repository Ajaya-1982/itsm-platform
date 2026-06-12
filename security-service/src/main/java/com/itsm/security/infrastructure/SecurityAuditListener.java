package com.itsm.security.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Logs authentication and authorization events for security auditing.
 */
@Component
public class SecurityAuditListener {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuditListener.class);

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        log.info("AUTH_SUCCESS user={} tenant={}", principal, TenantContext.get());
    }

    @EventListener
    public void onLoginFailure(AuthenticationFailureBadCredentialsEvent event) {
        log.warn("AUTH_FAILURE user={} tenant={}",
                event.getAuthentication().getName(), TenantContext.get());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("AUTH_LOGOUT user={} tenant={}",
                event.getAuthentication().getName(), TenantContext.get());
    }
}
