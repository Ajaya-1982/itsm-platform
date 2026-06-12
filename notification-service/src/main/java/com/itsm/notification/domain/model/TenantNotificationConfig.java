package com.itsm.notification.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Objects;

/**
 * Per-tenant notification provider configuration.
 */
public final class TenantNotificationConfig implements ValueObject {

    private final String emailProvider;   // smtp, sendgrid, ses
    private final String smsProvider;     // twilio, vonage
    private final String fromAddress;
    private final String fromName;
    private final String brandingLogo;
    private final String brandingColor;

    public TenantNotificationConfig() {
        this("smtp", "twilio", "noreply@itsm.local",
             "ITSM Platform", null, "#0052CC");
    }

    public TenantNotificationConfig(String emailProvider, String smsProvider,
                                     String fromAddress, String fromName,
                                     String brandingLogo, String brandingColor) {
        this.emailProvider = Objects.requireNonNull(emailProvider);
        this.smsProvider = Objects.requireNonNull(smsProvider);
        this.fromAddress = Objects.requireNonNull(fromAddress);
        this.fromName = fromName;
        this.brandingLogo = brandingLogo;
        this.brandingColor = brandingColor;
    }

    public String emailProvider() { return emailProvider; }
    public String smsProvider() { return smsProvider; }
    public String fromAddress() { return fromAddress; }
    public String fromName() { return fromName; }
    public String brandingLogo() { return brandingLogo; }
    public String brandingColor() { return brandingColor; }
}
