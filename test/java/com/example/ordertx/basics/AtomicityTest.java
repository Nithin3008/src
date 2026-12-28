package com.example.ordertx.basics;

import com.example.ordertx.DemoTestBase;
import com.example.ordertx.common.PaymentFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 1 - service: basics/OrderService.java */
class AtomicityTest extends DemoTestBase {

    @Autowired OrderService orderService;

    @Test
    void happyPath_allThreeWritesCommitted() {
        orderService.placeOrder(SHOE, 2);

        assertThat(productRepository.findStock(SHOE)).isEqualTo(8);
        assertThat(orderRepository.findAll()).hasSize(1);
        assertThat(orderRepository.findAll().get(0).status()).isEqualTo("PAID");
        assertThat(paymentRepository.count()).isEqualTo(1);
    }

    @Test
    void paymentFails_everythingRolledBack() {
        paymentGateway.setFailing(true);

        assertThatThrownBy(() -> orderService.placeOrder(SHOE, 2))
                .isInstanceOf(PaymentFailedException.class);

        print("stock=" + productRepository.findStock(SHOE) + " orders=" + orderRepository.findAll());
        assertThat(productRepository.findStock(SHOE))
                .as("stock must not be reduced for a failed order").isEqualTo(10);
        assertThat(orderRepository.count())
                .as("no half-finished order should exist").isZero();
        assertThat(paymentRepository.count()).isZero();
    }
}
