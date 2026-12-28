package com.example.ordertx.propagation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.IllegalTransactionStateException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 6 - service: propagation/InventoryService.java (MANDATORY) */
class MandatoryPropagationTest extends DemoTestBase {

    @Autowired InventoryService inventoryService;
    @Autowired OrderPlacementService orderPlacementService;

    @Test
    void calledInsideOrderTransaction_works() {
        orderPlacementService.placeOrder(SHOE, 4);
        assertThat(productRepository.findStock(SHOE)).isEqualTo(6);
    }

    @Test
    void calledWithoutTransaction_isRejected_andStockUntouched() {
        // e.g. a careless admin endpoint calling inventory directly
        assertThatThrownBy(() -> inventoryService.deductStock(SHOE, 4))
                .isInstanceOf(IllegalTransactionStateException.class);

        print("stock=" + productRepository.findStock(SHOE) + " orders=" + orderRepository.count());
        assertThat(productRepository.findStock(SHOE))
                .as("stock must never be deducted without an order").isEqualTo(10);
    }
}
