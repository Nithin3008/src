package com.example.ordertx.isolation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 7 - service: isolation/QuoteCheckoutService.java */
class DirtyReadTest extends DemoTestBase {

    @Autowired PriceAdminService priceAdminService;
    @Autowired QuoteCheckoutService quoteCheckoutService;

    @Test
    void customerNeverSeesUncommittedPrice() {
        assertThatThrownBy(() ->
                priceAdminService.changePriceThenRollback(SHOE, new BigDecimal("1.00"),
                        // while the admin's 1.00 is NOT committed, a customer checks out in another transaction
                        () -> inOtherThread(() -> quoteCheckoutService.placeOrderAtCurrentPrice(SHOE, 2))))
                .isInstanceOf(IllegalStateException.class); // admin rolls back

        var order = orderRepository.findAll().get(0);
        print("price now=" + productRepository.findPrice(SHOE) + " order unitPrice=" + order.unitPrice()
                + " total=" + order.total());
        assertThat(order.unitPrice())
                .as("the order must use the committed price, not the rolled-back 1.00")
                .isEqualByComparingTo("100.00");
        assertThat(order.total()).isEqualByComparingTo("200.00");
    }
}
