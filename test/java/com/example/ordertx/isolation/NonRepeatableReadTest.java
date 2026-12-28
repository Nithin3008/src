package com.example.ordertx.isolation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Demo 8 - service: isolation/InvoiceService.java */
class NonRepeatableReadTest extends DemoTestBase {

    @Autowired PriceAdminService priceAdminService;
    @Autowired InvoiceService invoiceService;

    @Test
    void sameRowReadTwice_returnsSameValue_soInvoiceAddsUp() {
        invoiceService.placeOrder(SHOE, 2,
                // between the two reads, an admin raises the price and COMMITS
                () -> inOtherThread(() -> priceAdminService.changePrice(SHOE, new BigDecimal("120.00"))));

        var order = orderRepository.findAll().get(0);
        print("invoice: " + order.quantity() + " x " + order.unitPrice() + " = " + order.total());
        assertThat(order.total())
                .as("total must equal quantity x unit price shown on the invoice")
                .isEqualByComparingTo(order.unitPrice().multiply(BigDecimal.valueOf(order.quantity())));
        assertThat(productRepository.findPrice(SHOE))
                .as("the admin's change itself did commit").isEqualByComparingTo("120.00");
    }
}
