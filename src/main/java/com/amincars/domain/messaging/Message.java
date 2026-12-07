package com.amincars.domain.messaging;

import com.amincars.domain.shared.PublicAuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "messages")
public class Message extends PublicAuditedEntity {

    @Column(name = "conversation_id", nullable = false)
    private Long conversationId;

    @Column(name = "sender_id", nullable = false)
    private Long senderId;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "read_at")
    private Instant readAt;

    protected Message() {
    }

    public Message(Long conversationId, Long senderId, String content) {
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
    }

    public Long getConversationId() { return conversationId; }
    public Long getSenderId() { return senderId; }
    public String getContent() { return content; }
    public Instant getReadAt() { return readAt; }

    public void markRead() { this.readAt = Instant.now(); }
    public boolean isRead() { return readAt != null; }
}
