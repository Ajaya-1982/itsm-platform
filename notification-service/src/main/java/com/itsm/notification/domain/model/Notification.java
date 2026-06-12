package com.itsm.notification.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "notification")
public class Notification extends TenantAwareEntity {

    @Column(name = "definition_id", length = 32)
    private String definitionId;

    @Column(name = "recipient", length = 255, nullable = false)
    private String recipient;

    @Column(name = "channel", length = 20, nullable = false)
    private String channel;

    @Column(name = "subject", length = 500)
    private String subject;

    @Column(name = "body", columnDefinition = "TEXT")
    private String body;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "related_table", length = 255)
    private String relatedTable;

    @Column(name = "related_record_id", length = 32)
    private String relatedRecordId;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    public static final String PENDING = "PENDING";
    public static final String SENT = "SENT";
    public static final String FAILED = "FAILED";
    public static final String READ = "READ";

    protected Notification() {}

    public Notification(String recipient, String channel, String subject,
                         String body, String tenantId) {
        super(tenantId);
        this.recipient = Objects.requireNonNull(recipient);
        this.channel = Objects.requireNonNull(channel);
        this.subject = subject;
        this.body = body;
        this.status = PENDING;
    }

    public String getDefinitionId() { return definitionId; }
    public void setDefinitionId(String d) { this.definitionId = d; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String r) { this.recipient = r; }
    public String getChannel() { return channel; }
    public void setChannel(String c) { this.channel = c; }
    public String getSubject() { return subject; }
    public void setSubject(String s) { this.subject = s; }
    public String getBody() { return body; }
    public void setBody(String b) { this.body = b; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public String getRelatedTable() { return relatedTable; }
    public void setRelatedTable(String t) { this.relatedTable = t; }
    public String getRelatedRecordId() { return relatedRecordId; }
    public void setRelatedRecordId(String r) { this.relatedRecordId = r; }
    public Instant getSentAt() { return sentAt; }
    public void setSentAt(Instant s) { this.sentAt = s; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String e) { this.errorMessage = e; }
}
