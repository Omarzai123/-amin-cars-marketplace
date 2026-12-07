package com.amincars.infrastructure.audit;

import com.amincars.domain.user.UserAccount;
import com.amincars.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AuditServiceIntegrationTest {

    @Autowired
    private AuditService auditService;

    @Autowired
    private AuditEventRepository auditRepository;

    @Autowired
    private UserAccountRepository userRepository;

    @Test
    @Transactional
    void logSuccessCreatesAuditEvent() {
        UserAccount user = userRepository.save(new UserAccount("test@audit.com", "1234567890", "hash", "Test User"));
        
        long countBefore = auditRepository.count();
        auditService.logSuccess(user.getId(), user.getEmail(), "CUSTOMER", "TEST_ACTION", "TEST_RESOURCE", 123L, "pub-123", null, null);
        
        assertEquals(countBefore + 1, auditRepository.count());
        AuditEvent event = auditRepository.findAll().get((int) countBefore);
        assertEquals(AuditResult.SUCCESS, event.getResult());
        assertEquals("TEST_ACTION", event.getAction());
        assertEquals("TEST_RESOURCE", event.getResourceType());
        assertEquals(user.getId(), event.getActorId());
    }

    @Test
    @Transactional
    void logFailureCreatesAuditEvent() {
        long countBefore = auditRepository.count();
        auditService.logFailure(1L, "test@fail.com", "CUSTOMER", "FAIL_ACTION", "RESOURCE", 456L, "pub-456", "Error message", null, null);
        
        assertEquals(countBefore + 1, auditRepository.count());
        AuditEvent event = auditRepository.findAll().get((int) countBefore);
        assertEquals(AuditResult.FAILURE, event.getResult());
        assertEquals("Error message", event.getErrorMessage());
    }

    @Test
    @Transactional
    void logDeniedCreatesAuditEvent() {
        long countBefore = auditRepository.count();
        auditService.logDenied(1L, "test@denied.com", "CUSTOMER", "DENIED_ACTION", "RESOURCE", 789L, "pub-789", "Access denied", null, null);
        
        assertEquals(countBefore + 1, auditRepository.count());
        AuditEvent event = auditRepository.findAll().get((int) countBefore);
        assertEquals(AuditResult.DENIED, event.getResult());
    }

    @Test
    @Transactional
    void auditEventsAreQueryableByActor() {
        UserAccount user = userRepository.save(new UserAccount("test@query.com", "1234567890", "hash", "Test User"));
        
        auditService.logSuccess(user.getId(), user.getEmail(), "CUSTOMER", "ACTION_1", "RES", 1L, "p1", null, null);
        auditService.logSuccess(user.getId(), user.getEmail(), "CUSTOMER", "ACTION_2", "RES", 2L, "p2", null, null);
        auditService.logSuccess(999L, "other@test.com", "ADMIN", "ACTION_3", "RES", 3L, "p3", null, null);
        
        var page = auditRepository.findByActorId(user.getId(), org.springframework.data.domain.Pageable.unpaged());
        assertEquals(2, page.getTotalElements());
    }
}