package com.amincars.infrastructure.audit;

import com.amincars.domain.user.UserAccount;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationFailureDisabledEvent;
import org.springframework.security.authentication.event.AuthenticationFailureLockedEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class AuditListener {

    private final AuditService auditService;

    public AuditListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        auditService.logSuccess(null, auth.getName(), getRole(auth), "LOGIN", "USER", null, null, null, null);
    }

    @EventListener
    public void onAuthenticationFailureBadCredentials(AuthenticationFailureBadCredentialsEvent event) {
        String email = event.getAuthentication().getName();
        auditService.logFailure(null, email, "UNKNOWN", "LOGIN", "USER", null, null, "Invalid credentials", null, null);
    }

    @EventListener
    public void onAuthenticationFailureLocked(AuthenticationFailureLockedEvent event) {
        String email = event.getAuthentication().getName();
        auditService.logFailure(null, email, "UNKNOWN", "LOGIN", "USER", null, null, "Account locked", null, null);
    }

    @EventListener
    public void onAuthenticationFailureDisabled(AuthenticationFailureDisabledEvent event) {
        String email = event.getAuthentication().getName();
        auditService.logFailure(null, email, "UNKNOWN", "LOGIN", "USER", null, null, "Account disabled", null, null);
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        auditService.logSuccess(null, auth.getName(), getRole(auth), "LOGOUT", "USER", null, null, null, null);
    }

    @EventListener
    public void onAuthorizationDenied(AuthorizationDeniedEvent<Authentication> event) {
        Authentication auth = authenticationFrom(event);
        String email = auth != null ? auth.getName() : "anonymous";
        String role = getRole(auth);
        auditService.logDenied(null, email, role, "ACCESS_DENIED", "RESOURCE", null, null, "Access denied", null, null);
    }

    /**
     * Spring Security 6.5 stores the principal as {@code Supplier<Authentication>}
     * on {@link AuthorizationDeniedEvent}; resolve it before recording the audit row.
     */
    private Authentication authenticationFrom(AuthorizationDeniedEvent<Authentication> event) {
        Supplier<Authentication> authentication = event.getAuthentication();
        return authentication == null ? null : authentication.get();
    }

    private String getRole(Authentication authentication) {
        if (authentication == null) {
            return "UNKNOWN";
        }
        return authentication.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst()
                .orElse("UNKNOWN");
    }

    public void logUserRegistration(UserAccount user) {
        auditService.logSuccess(user.getId(), user.getEmail(), "CUSTOMER", "REGISTER", "USER", user.getId(), user.getPublicId(), null, null);
    }

    public void logUserStatusChange(Long actorId, String actorEmail, String actorRole, Long targetUserId, String targetEmail, String newStatus, String oldStatus) {
        auditService.logSuccess(actorId, actorEmail, actorRole, "USER_STATUS_CHANGE", "USER", targetUserId, null, "{\"oldStatus\":\"" + oldStatus + "\",\"newStatus\":\"" + newStatus + "\"}", null);
    }

    public void logVehicleModeration(Long actorId, String actorEmail, String actorRole, Long vehicleId, String action, String result) {
        auditService.logSuccess(actorId, actorEmail, actorRole, "VEHICLE_" + action.toUpperCase(), "VEHICLE", vehicleId, null, "{\"result\":\"" + result + "\"}", null);
    }

    public void logDealerVerification(Long actorId, String actorEmail, String actorRole, Long dealerId, String action) {
        auditService.logSuccess(actorId, actorEmail, actorRole, "DEALER_" + action.toUpperCase(), "DEALER", dealerId, null, null, null);
    }
}
