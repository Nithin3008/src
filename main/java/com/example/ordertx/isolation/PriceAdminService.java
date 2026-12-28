package com.example.ordertx.isolation;

import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * The "other user" in the isolation demos: an admin changing prices at the same moment
 * a customer is checking out.
 *
 * The Runnable hooks let a test run the customer's code at an exact moment
 * (e.g. while the admin's change is still uncommitted), so the race is deterministic.
 */
@Service
public class PriceAdminService {

    private final ProductRepository productRepository;

    public PriceAdminService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Updates the price, lets someone else run while it's UNCOMMITTED, then rolls back. */
    @Transactional
    public void changePriceThenRollback(long productId, BigDecimal newPrice, Runnable whileUncommitted) {
        productRepository.updatePrice(productId, newPrice);
        whileUncommitted.run();
        throw new IllegalStateException("Admin typo - price change rolled back");
    }

    /** Normal price change that commits. */
    @Transactional
    public void changePrice(long productId, BigDecimal newPrice) {
        productRepository.updatePrice(productId, newPrice);
    }
}
