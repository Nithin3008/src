package com.example.ordertx.isolation;

import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 8: NON-REPEATABLE READ  (prevented by REPEATABLE_READ and above)
 * Test: src/test/java/com/example/ordertx/isolation/NonRepeatableReadTest.java
 *
 * We read the same row twice in one transaction:
 *   read #1 -> unit price shown on the invoice
 *   (admin changes price 100 -> 120 and COMMITS)
 *   read #2 -> price used to compute the total
 *
 * READ_COMMITTED (or no transaction at all) -> read #2 sees 120:
 *     invoice says "2 x 100 = 240". Line items don't add up.
 * REPEATABLE_READ -> both reads see 100: "2 x 100 = 200". Consistent.
 *
 * TRY IT: change REPEATABLE_READ to READ_COMMITTED, or delete the annotation, and run the test.
 */
@Service
public class InvoiceService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public InvoiceService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ) // <-- change to READ_COMMITTED (or remove) to break
    public long placeOrder(long productId, int quantity, Runnable betweenReads) {
        BigDecimal unitPrice = productRepository.findPrice(productId);           // read #1

        betweenReads.run(); // in real life: some slow work (tax lookup, coupon check...) while others write

        BigDecimal priceForTotal = productRepository.findPrice(productId);       // read #2
        BigDecimal total = priceForTotal.multiply(BigDecimal.valueOf(quantity));

        return orderRepository.insert(productId, quantity, unitPrice, total, "CREATED");
    }
}
