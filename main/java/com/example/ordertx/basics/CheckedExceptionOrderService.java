package com.example.ordertx.basics;

import com.example.ordertx.common.PaymentDeclinedException;
import com.example.ordertx.common.PaymentGateway;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 2: Rollback rules (checked vs unchecked exceptions)
 * Test: src/test/java/com/example/ordertx/basics/CheckedExceptionRollbackTest.java
 *
 * Spring's default rule:
 *   RuntimeException / Error -> ROLLBACK
 *   checked Exception        -> COMMIT (!!) - the exception still propagates, but the data is saved
 *
 * PaymentDeclinedException is a checked exception, so we must opt in with rollbackFor.
 *
 * TRY IT: change the annotation to plain @Transactional (drop rollbackFor) and run the test.
 *   -> the method throws, but stock reduction and the CREATED order are COMMITTED.
 */
@Service
public class CheckedExceptionOrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;

    public CheckedExceptionOrderService(ProductRepository productRepository, OrderRepository orderRepository,
                                        PaymentGateway paymentGateway) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional(rollbackFor = PaymentDeclinedException.class) // <-- REMOVE rollbackFor to break the demo
    public long placeOrder(long productId, int quantity) throws PaymentDeclinedException {
        Product product = productRepository.findById(productId);
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(quantity));

        productRepository.updateStock(productId, product.stock() - quantity);
        long orderId = orderRepository.insert(productId, quantity, product.price(), total, "CREATED");

        paymentGateway.chargeOrDecline(orderId, total); // throws CHECKED exception when declined

        orderRepository.updateStatus(orderId, "PAID");
        return orderId;
    }
}
