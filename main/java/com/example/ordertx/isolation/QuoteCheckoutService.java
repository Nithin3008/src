package com.example.ordertx.isolation;

import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 7: DIRTY READ  (prevented by READ_COMMITTED and above)
 * Test: src/test/java/com/example/ordertx/isolation/DirtyReadTest.java
 *
 * Timeline:
 *   Admin  : UPDATE price 100 -> 1   (typo, not committed yet)
 *   Customer: reads price  -> ???   <- this method
 *   Admin  : ROLLBACK (price is 100 again)
 *
 * READ_COMMITTED   -> customer sees 100 (only committed data). Correct.
 * READ_UNCOMMITTED -> customer sees 1, order saved at 1 each - a price that never officially existed.
 *
 * TRY IT: change READ_COMMITTED to READ_UNCOMMITTED and run DirtyReadTest.
 */
@Service
public class QuoteCheckoutService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public QuoteCheckoutService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED) // <-- change to READ_UNCOMMITTED to break the demo
    public long placeOrderAtCurrentPrice(long productId, int quantity) {
        BigDecimal price = productRepository.findPrice(productId);
        return orderRepository.insert(productId, quantity, price,
                price.multiply(BigDecimal.valueOf(quantity)), "CREATED");
    }
}
