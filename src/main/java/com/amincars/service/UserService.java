package com.amincars.service;

import com.amincars.domain.user.UserAccount;
import com.amincars.infrastructure.audit.AuditListener;
import com.amincars.repository.UserAccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserAccountRepository userRepository;
    private final AuditListener auditListener;

    public UserService(UserAccountRepository userRepository, AuditListener auditListener) {
        this.userRepository = userRepository;
        this.auditListener = auditListener;
    }

    public UserAccount getMe(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public UserAccount updateProfile(String email, String fullName) {
        UserAccount user = getMe(email);
        user.updateProfile(fullName);
        return userRepository.save(user);
    }

    public Page<UserAccount> listUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size));
    }

    @Transactional
    public UserAccount changeStatus(Long id, String status) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String oldStatus = user.getAccountStatus().name();
        user.changeStatus(com.amincars.domain.user.AccountStatus.valueOf(status));
        UserAccount saved = userRepository.save(user);
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actorEmail = auth != null ? auth.getName() : "system";
        String actorRole = auth != null ? auth.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst().orElse("UNKNOWN") : "SYSTEM";
        
        auditListener.logUserStatusChange(
                saved.getId(), actorEmail, actorRole, saved.getId(), saved.getEmail(), saved.getAccountStatus().name(), oldStatus);
        
        return saved;
    }
}
