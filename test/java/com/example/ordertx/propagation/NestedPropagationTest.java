package com.example.ordertx.propagation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/** Demo 5 - service: propagation/LoyaltyService.java (NESTED) */
class NestedPropagationTest extends DemoTestBase {

    @Autowired OrderPlacementService orderPlacementService;

    @Test
    void happyPath_orderAndPointsSaved() {
        orderPlacementService.placeOrder(SHOE, 2);

        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(loyaltyRepository.count()).isEqualTo(1);
    }

    @Test
    void loyaltyDown_onlyLoyaltyRolledBack_orderStillPlaced() {
        loyaltyService.setDown(true);

        orderPlacementService.placeOrder(SHOE, 2); // must NOT throw

        print("orders=" + orderRepository.findAll() + " loyaltyRows=" + loyaltyRepository.count());
        assertThat(orderRepository.findAll()).hasSize(1);
        assertThat(orderRepository.findAll().get(0).status()).isEqualTo("PAID");
        assertThat(productRepository.findStock(SHOE)).isEqualTo(8);
        assertThat(loyaltyRepository.count())
                .as("the failed loyalty insert was rolled back to the savepoint")
                .isZero();
    }
}
