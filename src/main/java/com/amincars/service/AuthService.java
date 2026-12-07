package com.amincars.service;

import com.amincars.domain.user.RefreshSession;
import com.amincars.domain.user.UserAccount;
import com.amincars.infrastructure.audit.AuditListener;
import com.amincars.infrastructure.exception.DuplicateResourceException;
import com.amincars.infrastructure.exception.UnauthorizedException;
import com.amincars.repository.RefreshSessionRepository;
import com.amincars.repository.RoleRepository;
import com.amincars.repository.UserAccountRepository;
import com.amincars.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {

    private final UserAccountRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshSessionRepository refreshSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditListener auditListener;

    public AuthService(UserAccountRepository userRepository, RoleRepository roleRepository,
                       RefreshSessionRepository refreshSessionRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, AuditListener auditListener) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshSessionRepository = refreshSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditListener = auditListener;
    }

    @Transactional
    public AuthTokens register(String email, String phone, String password, String fullName) {
        if (email != null && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("EMAIL_ALREADY_REGISTERED", "Email already registered");
        }
        UserAccount user = new UserAccount(email, phone, passwordEncoder.encode(password), fullName);
        roleRepository.findByCode("CUSTOMER").ifPresent(user::addRole);
        userRepository.save(user);
        auditListener.logUserRegistration(user);
        return issueTokens(user, null, null);
    }

    @Transactional
    public AuthTokens login(String email, String password, HttpServletRequest request) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        if (!user.isUsable()) {
            throw new UnauthorizedException("Account not active");
        }
        return issueTokens(user, getClientIp(request), getUserAgent(request));
    }

    @Transactional
    public AuthTokens refresh(String refreshToken, HttpServletRequest request) {
        String tokenHash = hashToken(refreshToken);
        RefreshSession session = refreshSessionRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!session.isActive()) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }

        UserAccount user = session.getUser();
        if (!user.isUsable()) {
            throw new UnauthorizedException("Account not active");
        }

        // Rotate: revoke current session and create new one
        RefreshSession newSession = new RefreshSession(
                user,
                tokenHash, // Will be replaced with new hash below
                Instant.now().plusMillis(jwtService.getRefreshExpirationMs()),
                getUserAgent(request),
                getClientIp(request)
        );
        
        // Generate new tokens
        String newAccessToken = jwtService.generateAccessToken(user.getEmail());
        String newRefreshToken = jwtService.generateRefreshToken(user.getEmail());
        String newTokenHash = hashToken(newRefreshToken);
        
        // Update new session with new hash
        newSession = new RefreshSession(
                user,
                newTokenHash,
                Instant.now().plusMillis(jwtService.getRefreshExpirationMs()),
                getUserAgent(request),
                getClientIp(request)
        );
        
        // Rotate: revoke old, link to new
        session.rotateTo(newSession);
        refreshSessionRepository.save(session);
        refreshSessionRepository.save(newSession);

        return new AuthTokens(newAccessToken, newRefreshToken, "Bearer");
    }

    @Transactional
    public void logout(String refreshToken) {
        String tokenHash = hashToken(refreshToken);
        refreshSessionRepository.findByTokenHash(tokenHash).ifPresent(session -> {
            session.revoke();
            refreshSessionRepository.save(session);
        });
    }

    @Transactional
    public void revokeAllUserSessions(Long userId) {
        Instant now = Instant.now();
        refreshSessionRepository.findByUserIdAndRevokedAtIsNull(userId).forEach(session -> {
            if (session.isActive()) {
                session.revoke();
                refreshSessionRepository.save(session);
            }
        });
    }

    private AuthTokens issueTokens(UserAccount user, String ipAddress, String userAgent) {
        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        String tokenHash = hashToken(refreshToken);

        RefreshSession session = new RefreshSession(
                user,
                tokenHash,
                Instant.now().plusMillis(jwtService.getRefreshExpirationMs()),
                userAgent,
                ipAddress
        );
        refreshSessionRepository.save(session);

        return new AuthTokens(accessToken, refreshToken, "Bearer");
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // Take first IP if multiple
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "unknown";
    }

    private String getUserAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua != null ? ua : "unknown";
    }

    public record AuthTokens(String accessToken, String refreshToken, String tokenType) {}
}
