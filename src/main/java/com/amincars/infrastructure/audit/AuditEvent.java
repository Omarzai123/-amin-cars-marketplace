package com.amincars.infrastructure.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import com.amincars.domain.shared.PublicAuditedEntity;

@Entity
@Table(name = "audit_logs")
public class AuditEvent extends PublicAuditedEntity {

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "actor_email", length = 255)
    private String actorEmail;

    @Column(name = "actor_role", length = 64)
    private String actorRole;

    @Column(name = "action", nullable = false, length = 64)
    private String action;

    @Column(name = "resource_type", nullable = false, length = 64)
    private String resourceType;

    @Column(name = "resource_id")
    private Long resourceId;

    @Column(name = "resource_public_id", length = 36)
    private String resourcePublicId;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 16)
    private AuditResult result;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    protected AuditEvent() {}

    public AuditEvent(Long actorId, String actorEmail, String actorRole, String action,
                      String resourceType, Long resourceId, String resourcePublicId,
                      AuditResult result, String errorMessage, String metadata,
                      String ipAddress, String userAgent) {
        this.actorId = actorId;
        this.actorEmail = actorEmail;
        this.actorRole = actorRole;
        this.action = action;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.resourcePublicId = resourcePublicId;
        this.result = result;
        this.errorMessage = errorMessage;
        this.metadata = metadata;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    public Long getActorId() { return actorId; }
    public String getActorEmail() { return actorEmail; }
    public String getActorRole() { return actorRole; }
    public String getAction() { return action; }
    public String getResourceType() { return resourceType; }
    public Long getResourceId() { return resourceId; }
    public String getResourcePublicId() { return resourcePublicId; }
    public AuditResult getResult() { return result; }
    public String getErrorMessage() { return errorMessage; }
    public String getMetadata() { return metadata; }
    public String getIpAddress() { return ipAddress; }
    public String getUserAgent() { return userAgent; }
}