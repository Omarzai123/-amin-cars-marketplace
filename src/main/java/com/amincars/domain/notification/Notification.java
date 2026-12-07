package com.amincars.domain.notification;

import com.amincars.domain.shared.PublicAuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class Notification extends PublicAuditedEntity {

    @Column(name = "recipient", nullable = false, length = 255)
    private String recipient;

    @Column(nullable = false, length = 32)
    private String channel;

    @Column(nullable = false, length = 255)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false, length = 32)
    private String status = "PENDING";

    protected Notification() {
    }

    public Notification(String recipient, String channel, String subject, String body) {
        this.recipient = recipient;
        this.channel = channel;
        this.subject = subject;
        this.body = body;
    }

    public String getRecipient() { return recipient; }
    public String getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public String getStatus() { return status; }

    public void markSent() { this.status = "SENT"; }
    public void markFailed() { this.status = "FAILED"; }
}
