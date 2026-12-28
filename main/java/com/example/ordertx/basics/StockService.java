package com.example.ordertx.basics;

import com.example.ordertx.common.OutOfStockException;
import com.example.ordertx.domain.Product;
import com.example.ordertx.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductRepository productRepository;

    public StockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Propagation.REQUIRED (the default):
     *  - called from inside a transaction  -> JOINS it (same connection, commits/rolls back with the caller)
     *  - called with no transaction        -> STARTS its own and commits when this method returns
     *
     * That second case is exactly what bites you in OrderService if you remove its @Transactional:
     * this method commits the stock change on its own, even though the order later fails.
     */
    @Transactional
    public void decrease(long productId, int quantity) {
        Product product = productRepository.findById(productId);
        if (product.stock() < quantity) {
            throw new OutOfStockException(productId, quantity, product.stock());
        }
        productRepository.updateStock(productId, product.stock() - quantity);
    }
}
