package com.example.ordertx.isolation;

import com.example.ordertx.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 9: PHANTOM READ  (prevented by SERIALIZABLE per the SQL standard)
 * Test: src/test/java/com/example/ordertx/isolation/PhantomReadTest.java
 *
 * A report runs two queries over a RANGE of rows:
 *   query #1 -> COUNT(*) of orders            = 2
 *   (a new order is inserted and COMMITTED)
 *   query #2 -> SUM(total) of orders          = 300  (includes the new "phantom" row)
 *
 * READ_COMMITTED -> report says "2 orders, revenue 300". Average order value is wrong.
 * SERIALIZABLE   -> both queries see the same set of rows: "2 orders, revenue 200".
 *
 * Note: the difference from a non-repeatable read is that no existing row changed;
 * a NEW row appeared in the range. (H2 and PostgreSQL also block phantoms at REPEATABLE_READ
 * because they use snapshots; the SQL standard only guarantees it at SERIALIZABLE.)
 *
 * TRY IT: change SERIALIZABLE to READ_COMMITTED, or delete the annotation, and run the test.
 */
@Service
public class SalesReportService {

    public record SalesReport(int orderCount, BigDecimal revenue) {
    }

    private final OrderRepository orderRepository;

    public SalesReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE, readOnly = true) // <-- change to READ_COMMITTED (or remove) to break
    public SalesReport buildReport(Runnable betweenQueries) {
        int count = orderRepository.count();                 // query #1
        betweenQueries.run();
        BigDecimal revenue = orderRepository.sumOfTotals();  // query #2
        return new SalesReport(count, revenue);
    }
}
