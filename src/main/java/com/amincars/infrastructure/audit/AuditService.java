package com.amincars.infrastructure.audit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void log(AuditEvent event) {
        repository.save(event);
    }

    @Transactional
    public void logSuccess(Long actorId, String actorEmail, String actorRole, String action,
                           String resourceType, Long resourceId, String resourcePublicId,
                           String metadata, HttpServletRequest request) {
        AuditEvent event = new AuditEvent(
                actorId, actorEmail, actorRole, action, resourceType, resourceId, resourcePublicId,
                AuditResult.SUCCESS, null, metadata, getClientIp(request), getUserAgent(request)
        );
        repository.save(event);
    }

    @Transactional
    public void logFailure(Long actorId, String actorEmail, String actorRole, String action,
                           String resourceType, Long resourceId, String resourcePublicId,
                           String errorMessage, String metadata, HttpServletRequest request) {
        AuditEvent event = new AuditEvent(
                actorId, actorEmail, actorRole, action, resourceType, resourceId, resourcePublicId,
                AuditResult.FAILURE, errorMessage, metadata, getClientIp(request), getUserAgent(request)
        );
        repository.save(event);
    }

    @Transactional
    public void logDenied(Long actorId, String actorEmail, String actorRole, String action,
                          String resourceType, Long resourceId, String resourcePublicId,
                          String errorMessage, String metadata, HttpServletRequest request) {
        AuditEvent event = new AuditEvent(
                actorId, actorEmail, actorRole, action, resourceType, resourceId, resourcePublicId,
                AuditResult.DENIED, errorMessage, metadata, getClientIp(request), getUserAgent(request)
        );
        repository.save(event);
    }

    @Transactional
    public void logError(Long actorId, String actorEmail, String actorRole, String action,
                         String resourceType, Long resourceId, String resourcePublicId,
                         String errorMessage, String metadata, HttpServletRequest request) {
        AuditEvent event = new AuditEvent(
                actorId, actorEmail, actorRole, action, resourceType, resourceId, resourcePublicId,
                AuditResult.ERROR, errorMessage, metadata, getClientIp(request), getUserAgent(request)
        );
        repository.save(event);
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        String xri = request.getHeader("X-Real-IP");
        if (xri != null && !xri.isEmpty()) {
            return xri;
        }
        return request.getRemoteAddr();
    }

    private String getUserAgent(HttpServletRequest request) {
        if (request == null) return null;
        return request.getHeader("User-Agent");
    }
}