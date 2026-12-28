package com.example.ordertx.basics;

import com.example.ordertx.DemoTestBase;
import com.example.ordertx.common.PaymentFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 3 - service: basics/CartCheckoutService.java */
class SelfInvocationTest extends DemoTestBase {

    @Autowired CartCheckoutService cartCheckoutService;

    @Test
    void happyPath_wholeCartPlaced() {
        Map<Long, Integer> cart = new LinkedHashMap<>();
        cart.put(SHOE, 1);
        cart.put(SOCKS, 3);

        cartCheckoutService.checkout(cart);

        assertThat(productRepository.findStock(SHOE)).isEqualTo(9);
        assertThat(productRepository.findStock(SOCKS)).isEqualTo(7);
        assertThat(orderRepository.count()).isEqualTo(2);
    }

    @Test
    void paymentFails_noLineIsLeftBehind() {
        paymentGateway.setFailing(true);

        assertThatThrownBy(() -> cartCheckoutService.checkout(Map.of(SHOE, 1)))
                .isInstanceOf(PaymentFailedException.class);

        print("stock=" + productRepository.findStock(SHOE) + " orders=" + orderRepository.findAll());
        assertThat(productRepository.findStock(SHOE)).isEqualTo(10);
        assertThat(orderRepository.count())
                .as("placeLine()'s @Transactional is ignored on self-invocation; only checkout()'s protects us")
                .isZero();
    }
}
