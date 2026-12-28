package com.example.ordertx.isolation;

import com.example.ordertx.common.OutOfStockException;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 10: LOST UPDATE / OVERSELLING  (read-check-write race)
 * Test: src/test/java/com/example/ordertx/isolation/LostUpdateTest.java
 *
 * 1 item left. Two customers click "Buy" at the same moment:
 *   A: reads stock = 1          B: reads stock = 1
 *   A: 1 >= 1, ok               B: 1 >= 1, ok
 *   A: UPDATE stock = 0         B: UPDATE stock = 0   (overwrites A's write)
 *   A: insert order             B: insert order
 *   -> 2 orders, 1 item. B's update silently "lost" A's.
 *
 * READ_COMMITTED (or no transaction) -> oversold: 2 orders.
 * SERIALIZABLE -> the database detects the conflict and fails one buyer with an exception
 *                 (Spring translates it to a ConcurrencyFailureException); exactly 1 order.
 *                 In real code you'd catch it and retry or tell the user "sold out".
 *
 * Database note: on H2 and PostgreSQL, REPEATABLE_READ also catches this conflict.
 * On MySQL/InnoDB, REPEATABLE_READ does NOT (the SELECT reads a snapshot, the UPDATE
 * silently overwrites), so don't rely on the isolation level alone there.
 *
 * Other common fixes, often better in production:
 *   - atomic SQL:          UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?
 *   - pessimistic lock:    SELECT ... FOR UPDATE
 *   - optimistic lock:     a version column (JPA @Version)
 *
 * TRY IT: change SERIALIZABLE to READ_COMMITTED, or delete the annotation, and run the test.
 */
@Service
public class FlashSaleService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public FlashSaleService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED) // <-- change to READ_COMMITTED (or remove) to break
    public long buy(long productId, int quantity, Runnable afterStockCheck) {
        Product product = productRepository.findById(productId);
        if (product.stock() < quantity) {
            throw new OutOfStockException(productId, quantity, product.stock());
        }

        afterStockCheck.run(); // the test uses this to make both buyers pass the check before either writes

        productRepository.updateStock(productId, product.stock() - quantity);
        return orderRepository.insert(productId, quantity, product.price(),
                product.price().multiply(BigDecimal.valueOf(quantity)), "PAID");
    }
}
