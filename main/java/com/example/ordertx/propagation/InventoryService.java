package com.example.ordertx.propagation;

import com.example.ordertx.common.OutOfStockException;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEMO 6: Propagation.MANDATORY
 * Test: src/test/java/com/example/ordertx/propagation/MandatoryPropagationTest.java
 *
 * MANDATORY = "I must be part of somebody else's transaction. If there isn't one, throw."
 * Deducting stock on its own (without creating an order in the same transaction)
 * is always a bug, so we make it impossible.
 *
 * TRY IT: change MANDATORY to REQUIRED (or delete the annotation) and run the test.
 *   -> a controller/job calling deductStock() directly silently removes stock with no order.
 * With MANDATORY -> IllegalTransactionStateException, nothing is written.
 */
@Service
public class InventoryService {

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(propagation = Propagation.REQUIRED) // <-- change to REQUIRED to break the demo
    public void deductStock(long productId, int quantity) {
        Product product = productRepository.findById(productId);
        if (product.stock() < quantity) {
            throw new OutOfStockException(productId, quantity, product.stock());
        }
        productRepository.updateStock(productId, product.stock() - quantity);
    }
}
