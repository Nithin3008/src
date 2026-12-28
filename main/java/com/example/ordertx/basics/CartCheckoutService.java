package com.example.ordertx.basics;

import com.example.ordertx.common.PaymentGateway;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DEMO 3: The self-invocation trap (how @Transactional actually works)
 * Test: src/test/java/com/example/ordertx/basics/SelfInvocationTest.java
 *
 * Spring doesn't change your class. It wraps the bean in a PROXY, and the proxy
 * opens/commits/rolls back the transaction around the call. Only calls that go
 * THROUGH THE PROXY (i.e. from another bean) get a transaction.
 *
 *   other bean --> [proxy: begin tx] --> checkout() --> this.placeLine()  (plain Java call, no proxy!)
 *
 * TRY IT: delete the @Transactional on checkout() and run SelfInvocationTest.
 *   You might expect placeLine()'s own @Transactional to still protect each line.
 *   It doesn't: this.placeLine() skips the proxy, so its annotation is IGNORED.
 *   -> payment fails, but stock is reduced and a CREATED order is left behind.
 *
 * Proper fixes: put @Transactional on the public entry point (as here), or move
 * placeLine() into a separate @Service and inject it.
 */
@Service
public class CartCheckoutService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;

    public CartCheckoutService(ProductRepository productRepository, OrderRepository orderRepository,
                               PaymentGateway paymentGateway) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentGateway = paymentGateway;
    }

    /** @param cart productId -> quantity */
    // @Transactional // <-- REMOVE ME to break the demo
    public void checkout(Map<Long, Integer> cart) {
        cart.forEach(this::placeLine);
    }

    /** Looks transactional. When called via this.placeLine(...) it is NOT. */
    @Transactional
    public void placeLine(long productId, int quantity) {
        Product product = productRepository.findById(productId);
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(quantity));

        productRepository.updateStock(productId, product.stock() - quantity);
        long orderId = orderRepository.insert(productId, quantity, product.price(), total, "CREATED");
        paymentGateway.charge(orderId, total);
        orderRepository.updateStatus(orderId, "PAID");
    }
}
