package com.example.ordertx.propagation;

import com.example.ordertx.common.LoyaltyServiceDownException;
import com.example.ordertx.common.PaymentFailedException;
import com.example.ordertx.common.PaymentGateway;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.OrderRepository;
import com.example.ordertx.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * The OUTER transaction for all propagation demos. Each collaborator uses a different propagation:
 *
 *   placeOrder()  @Transactional (REQUIRED)  -> starts transaction T1
 *     |- inventoryService.deductStock()  MANDATORY     -> joins T1 (would throw if no T1)
 *     |- orderRepository.insert()        (no annotation) -> runs in T1
 *     |- loyaltyService.awardPoints()    NESTED        -> savepoint inside T1
 *     |- paymentGateway.charge()         may throw
 *     '- auditService.record()           REQUIRES_NEW  -> separate transaction T2, commits on its own
 */
@Service
public class OrderPlacementService {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacementService.class);

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final LoyaltyService loyaltyService;
    private final AuditService auditService;
    private final PaymentGateway paymentGateway;

    public OrderPlacementService(ProductRepository productRepository, OrderRepository orderRepository,
                                 InventoryService inventoryService, LoyaltyService loyaltyService,
                                 AuditService auditService, PaymentGateway paymentGateway) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.loyaltyService = loyaltyService;
        this.auditService = auditService;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public long placeOrder(long productId, int quantity) {
        Product product = productRepository.findById(productId);
        BigDecimal total = product.price().multiply(BigDecimal.valueOf(quantity));

        inventoryService.deductStock(productId, quantity);
        long orderId = orderRepository.insert(productId, quantity, product.price(), total, "CREATED");

        try {
            loyaltyService.awardPoints(orderId, quantity * 10);
        } catch (LoyaltyServiceDownException e) {
            log.warn("Loyalty down, placing order without points: {}", e.getMessage());
        }

        try {
            paymentGateway.charge(orderId, total);
        } catch (PaymentFailedException e) {
            auditService.record("PAYMENT_FAILED product=" + productId + " qty=" + quantity);
            throw e; // order transaction rolls back; the audit row must survive
        }

        orderRepository.updateStatus(orderId, "PAID");
        return orderId;
    }
}
