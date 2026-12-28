package com.example.ordertx.basics;

import com.example.ordertx.common.PaymentGateway;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * DEMO 1: Atomicity + Propagation.REQUIRED
 * Test: src/test/java/com/example/ordertx/basics/AtomicityTest.java
 *
 * Placing an order is 3 writes: decrease stock, insert order, record payment.
 * They must succeed or fail TOGETHER.
 *
 * TRY IT: delete the @Transactional below and run AtomicityTest.
 *   -> payment fails, but stock is already reduced and a "CREATED" order is left behind.
 *      Customer was not charged, yet the item is gone from inventory. Data error.
 * Put it back -> everything rolls back, stock is untouched, no order.
 */
@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final StockService stockService;
    private final PaymentGateway paymentGateway;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository,
                        StockService stockService, PaymentGateway paymentGateway) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.stockService = stockService;
        this.paymentGateway = paymentGateway;
    }

//   @Transactional // <-- REMOVE ME to break the demo
    public long placeOrder(long productId, int quantity) {
        Product product = productRepository.findById(productId);
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(quantity));

        // write #1 - StockService is REQUIRED, so it JOINS this transaction
        stockService.decrease(productId, quantity);

        // write #2
        long orderId = orderRepository.insert(productId, quantity, product.price(), total, "CREATED");

        // write #3 - may throw PaymentFailedException (unchecked) -> whole transaction rolls back
        paymentGateway.charge(orderId, total);

        orderRepository.updateStatus(orderId, "PAID");
        return orderId;
    }
}
