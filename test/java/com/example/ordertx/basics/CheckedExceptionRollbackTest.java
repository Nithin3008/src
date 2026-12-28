package com.example.ordertx.basics;

import com.example.ordertx.DemoTestBase;
import com.example.ordertx.common.PaymentDeclinedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 2 - service: basics/CheckedExceptionOrderService.java */
class CheckedExceptionRollbackTest extends DemoTestBase {

    @Autowired CheckedExceptionOrderService service;

    @Test
    void checkedExceptionThrown_stillRolledBackThanksToRollbackFor() {
        paymentGateway.setFailing(true);

        assertThatThrownBy(() -> service.placeOrder(SHOE, 3))
                .isInstanceOf(PaymentDeclinedException.class);

        print("stock=" + productRepository.findStock(SHOE) + " orders=" + orderRepository.findAll());
        assertThat(productRepository.findStock(SHOE))
                .as("declined payment must not reduce stock").isEqualTo(10);
        assertThat(orderRepository.count())
                .as("declined payment must not leave an order").isZero();
    }
}
