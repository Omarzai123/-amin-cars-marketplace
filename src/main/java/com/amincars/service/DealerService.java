package com.amincars.service;

import com.amincars.domain.user.SellerProfile;
import com.amincars.domain.user.SellerType;
import com.amincars.infrastructure.audit.AuditListener;
import com.amincars.infrastructure.exception.ResourceNotFoundException;
import com.amincars.repository.SellerProfileRepository;
import com.amincars.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DealerService {

    private final SellerProfileRepository sellerProfileRepository;
    private final UserAccountRepository userRepository;
    private final AuditListener auditListener;

    public DealerService(SellerProfileRepository sellerProfileRepository, UserAccountRepository userRepository, AuditListener auditListener) {
        this.sellerProfileRepository = sellerProfileRepository;
        this.userRepository = userRepository;
        this.auditListener = auditListener;
    }

    @Transactional
    public SellerProfile create(String email) {
        com.amincars.domain.user.UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"));
        SellerProfile sp = new SellerProfile(SellerType.BUSINESS);
        user.attachSellerProfile(sp);
        return sellerProfileRepository.save(sp);
    }

    public SellerProfile getMe(String email) {
        return get(requireUserId(email));
    }

    private Long requireUserId(String email) {
        Long id = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"))
                .getId();
        if (id == null) {
            throw new IllegalStateException("User id is not assigned");
        }
        return id;
    }

    public SellerProfile get(Long userId) {
        return sellerProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("DEALER_NOT_FOUND", "Dealer not found"));
    }

    @Transactional
    public SellerProfile verify(Long userId) {
        SellerProfile sp = get(userId);
        sp.verify();
        SellerProfile saved = sellerProfileRepository.save(sp);
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actorEmail = auth != null ? auth.getName() : "system";
        String actorRole = auth != null ? auth.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst().orElse("UNKNOWN") : "SYSTEM";
        Long actorId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails) {
            // For JWT auth, the principal is the email/username
            // We need to look up the user ID
            var user = userRepository.findByEmail(actorEmail).orElse(null);
            if (user != null) {
                actorId = user.getId();
            }
        }
        
        auditListener.logDealerVerification(actorId, actorEmail, actorRole, saved.getUserId(), "VERIFY");
        
        return saved;
    }
}
