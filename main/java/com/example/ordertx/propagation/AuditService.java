package com.example.ordertx.propagation;

import com.example.ordertx.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEMO 4: Propagation.REQUIRES_NEW
 * Test: src/test/java/com/example/ordertx/propagation/RequiresNewPropagationTest.java
 *
 * REQUIRES_NEW = suspend the caller's transaction, open a brand-new one on a
 * SEPARATE connection, commit it when this method returns, then resume the caller.
 * The audit row is committed independently - it survives even if the order rolls back.
 *
 * TRY IT: change REQUIRES_NEW to REQUIRED (or delete the annotation) and run the test.
 *   -> the audit insert joins the order transaction, and when the order rolls back
 *      the "payment failed" audit entry is rolled back with it. Your audit trail is empty
 *      exactly when you need it.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

   @Transactional(propagation = Propagation.REQUIRES_NEW) // <-- change to REQUIRED to break the demo
    public void record(String message) {
        auditLogRepository.insert(message);
    }
}
