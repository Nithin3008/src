package com.example.ordertx;

import com.example.ordertx.common.PaymentGateway;
import com.example.ordertx.propagation.LoyaltyService;
import com.example.ordertx.repository.AuditLogRepository;
import com.example.ordertx.repository.LoyaltyRepository;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.PaymentRepository;
import com.example.ordertx.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Shared setup. IMPORTANT: the tests are deliberately NOT annotated with @Transactional.
 * A @Transactional test would wrap everything in one transaction and roll it back,
 * which would hide exactly the behaviour we want to see.
 */
@SpringBootTest
public abstract class DemoTestBase {

    protected static final long SHOE = 1L;
    protected static final long SOCKS = 2L;

    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected ProductRepository productRepository;
    @Autowired protected OrderRepository orderRepository;
    @Autowired protected PaymentRepository paymentRepository;
    @Autowired protected AuditLogRepository auditLogRepository;
    @Autowired protected LoyaltyRepository loyaltyRepository;
    @Autowired protected PaymentGateway paymentGateway;
    @Autowired protected LoyaltyService loyaltyService;

    @BeforeEach
    void resetDatabase() {
        jdbc.update("DELETE FROM audit_log");
        jdbc.update("DELETE FROM loyalty_points");
        jdbc.update("DELETE FROM payment");
        jdbc.update("DELETE FROM orders");
        jdbc.update("DELETE FROM product");
        productRepository.insert(SHOE, "Running Shoe", new BigDecimal("100.00"), 10);
        productRepository.insert(SOCKS, "Socks", new BigDecimal("10.00"), 10);
        paymentGateway.setFailing(false);
        loyaltyService.setDown(false);
    }

    /** Runs code in another thread (= another DB connection / transaction) and waits for it. */
    protected static void inOtherThread(Runnable work) {
        AtomicReference<Throwable> error = new AtomicReference<>();
        Thread t = new Thread(() -> {
            try {
                work.run();
            } catch (Throwable e) {
                error.set(e);
            }
        });
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        if (error.get() != null) {
            throw new RuntimeException("Other thread failed", error.get());
        }
    }

    protected static void print(String line) {
        System.out.println(">>> " + line);
    }
}
