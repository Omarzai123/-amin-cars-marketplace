package com.amincars.infrastructure.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    Page<AuditEvent> findByActorId(Long actorId, Pageable pageable);
    Page<AuditEvent> findByResourceTypeAndResourceId(String resourceType, Long resourceId, Pageable pageable);
    Page<AuditEvent> findByAction(String action, Pageable pageable);
    Page<AuditEvent> findByCreatedAtBetween(Instant from, Instant to, Pageable pageable);
}