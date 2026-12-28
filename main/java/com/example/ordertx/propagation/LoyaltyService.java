package com.example.ordertx.propagation;

import com.example.ordertx.common.LoyaltyServiceDownException;
import com.example.ordertx.repository.LoyaltyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEMO 5: Propagation.NESTED
 * Test: src/test/java/com/example/ordertx/propagation/NestedPropagationTest.java
 *
 * NESTED = run inside the caller's transaction, but set a SAVEPOINT first.
 * If this method fails, only the work since the savepoint is undone; the caller
 * can catch the exception and carry on. (Same connection, unlike REQUIRES_NEW.
 * Needs savepoint support: works with JDBC transaction managers; with JPA the savepoint
 * rollback won't undo entity changes Hibernate is still tracking.)
 *
 * Loyalty points are a "nice to have": a loyalty outage must not block the order.
 *
 * TRY IT: change NESTED to REQUIRED and run the test.
 *   -> the exception marks the WHOLE shared transaction "rollback-only". The caller catches it
 *      and carries on, but at commit Spring throws UnexpectedRollbackException and the order is lost.
 * TRY IT: delete the annotation entirely.
 *   -> the half-written loyalty row is committed together with the order, even though
 *      awarding points "failed".
 */
@Service
public class LoyaltyService {

    private final LoyaltyRepository loyaltyRepository;
    private volatile boolean down = false;

    public LoyaltyService(LoyaltyRepository loyaltyRepository) {
        this.loyaltyRepository = loyaltyRepository;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    @Transactional(propagation = Propagation.REQUIRED) // <-- change to REQUIRED, or delete, to break the demo
    public void awardPoints(long orderId, int points) {
        loyaltyRepository.insert(orderId, points); // written...
        if (down) {
            throw new LoyaltyServiceDownException(); // ...then we fail -> roll back to the savepoint
        }
    }
}
