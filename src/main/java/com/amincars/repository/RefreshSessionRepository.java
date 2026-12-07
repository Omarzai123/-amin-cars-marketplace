package com.amincars.repository;

import com.amincars.domain.user.RefreshSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshSessionRepository extends JpaRepository<RefreshSession, Long> {

    Optional<RefreshSession> findByTokenHash(String tokenHash);

    @Query("SELECT r FROM RefreshSession r WHERE r.user.id = :userId AND r.revokedAt IS NULL AND r.expiresAt > :now")
    long countActiveByUserId(Long userId, Instant now);

    List<RefreshSession> findByUserIdAndRevokedAtIsNull(Long userId);

    void deleteByRevokedAtBefore(Instant threshold);
}