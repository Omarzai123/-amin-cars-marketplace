package com.amincars.domain.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.jspecify.annotations.Nullable;
import java.time.Instant;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {

    @Id
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private UserAccount user;

    @Enumerated(EnumType.STRING)
    @Column(name = "seller_type", nullable = false, length = 32)
    private SellerType sellerType = SellerType.INDIVIDUAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 32)
    private SellerVerificationStatus verificationStatus = SellerVerificationStatus.UNVERIFIED;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SellerProfile() {
    }

    public SellerProfile(SellerType sellerType) {
        this.sellerType = sellerType;
    }

    void assignUser(UserAccount user) {
        this.user = user;
    }

    public boolean isVerified() {
        return verificationStatus == SellerVerificationStatus.VERIFIED;
    }

    public void verify() {
        this.verificationStatus = SellerVerificationStatus.VERIFIED;
        this.verifiedAt = Instant.now();
        this.rejectionReason = null;
        this.updatedAt = Instant.now();
    }

    public void reject(String reason) {
        this.verificationStatus = SellerVerificationStatus.REJECTED;
        this.rejectionReason = reason;
        this.updatedAt = Instant.now();
    }

    public void submitForReview() {
        this.verificationStatus = SellerVerificationStatus.PENDING;
        this.updatedAt = Instant.now();
    }

    public Long getUserId() {
        return userId;
    }

    public SellerType getSellerType() {
        return sellerType;
    }

    public SellerVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    @Nullable
    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    @Nullable
    public String getRejectionReason() {
        return rejectionReason;
    }
}
