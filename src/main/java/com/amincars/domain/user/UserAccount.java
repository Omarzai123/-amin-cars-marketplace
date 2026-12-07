package com.amincars.domain.user;

import com.amincars.domain.shared.PublicAuditedEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class UserAccount extends PublicAuditedEntity {

    @Column(unique = true)
    private String email;

    @Column(unique = true, length = 32)
    private String phone;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 32)
    private AccountStatus accountStatus = AccountStatus.PENDING_VERIFICATION;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(name = "phone_verified_at")
    private Instant phoneVerifiedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SellerProfile sellerProfile;

    protected UserAccount() {
    }

    public UserAccount(String email, String phone, String passwordHash, String fullName) {
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    public void addRole(Role role) {
        roles.add(role);
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void updateProfile(String fullName) {
        this.fullName = fullName;
    }

    public void markEmailVerified() {
        this.emailVerifiedAt = Instant.now();
        activateIfVerified();
    }

    public void markPhoneVerified() {
        this.phoneVerifiedAt = Instant.now();
        activateIfVerified();
    }

    public void changeStatus(AccountStatus status) {
        this.accountStatus = status;
    }

    public boolean isUsable() {
        return accountStatus == AccountStatus.ACTIVE;
    }

    public boolean isVerifiedContact() {
        return emailVerifiedAt != null || phoneVerifiedAt != null;
    }

    private void activateIfVerified() {
        if (isVerifiedContact() && accountStatus == AccountStatus.PENDING_VERIFICATION) {
            accountStatus = AccountStatus.ACTIVE;
        }
    }

    public void attachSellerProfile(SellerProfile profile) {
        this.sellerProfile = profile;
        profile.assignUser(this);
    }

    public String getEmail() {
        return email;
    }

    @Nullable
    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    @Nullable
    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    @Nullable
    public Instant getPhoneVerifiedAt() {
        return phoneVerifiedAt;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    @Nullable
    public SellerProfile getSellerProfile() {
        return sellerProfile;
    }
}
