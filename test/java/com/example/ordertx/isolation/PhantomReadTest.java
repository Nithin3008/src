package com.example.ordertx.isolation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Demo 9 - service: isolation/SalesReportService.java */
class PhantomReadTest extends DemoTestBase {

    @Autowired SalesReportService salesReportService;

    @Test
    void reportSeesOneConsistentSetOfOrders() {
        BigDecimal hundred = new BigDecimal("100.00");
        orderRepository.insert(SHOE, 1, hundred, hundred, "PAID");
        orderRepository.insert(SHOE, 1, hundred, hundred, "PAID");

        var report = salesReportService.buildReport(
                // between COUNT and SUM, a new order is inserted and committed (auto-commit, other thread)
                () -> inOtherThread(() -> orderRepository.insert(SHOE, 1, hundred, hundred, "PAID")));

        print("report: " + report.orderCount() + " orders, revenue " + report.revenue()
                + " (orders in DB now: " + orderRepository.count() + ")");
        assertThat(report.revenue())
                .as("revenue must belong to the same set of orders that was counted")
                .isEqualByComparingTo(hundred.multiply(BigDecimal.valueOf(report.orderCount())));
    }
}
