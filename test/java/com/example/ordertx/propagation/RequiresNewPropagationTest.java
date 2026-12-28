package com.example.ordertx.propagation;

import com.example.ordertx.DemoTestBase;
import com.example.ordertx.common.PaymentFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Demo 4 - service: propagation/AuditService.java (REQUIRES_NEW) */
class RequiresNewPropagationTest extends DemoTestBase {

    @Autowired OrderPlacementService orderPlacementService;

    @Test
    void paymentFails_orderRolledBack_butAuditEntrySurvives() {
        paymentGateway.setFailing(true);

        assertThatThrownBy(() -> orderPlacementService.placeOrder(SHOE, 1))
                .isInstanceOf(PaymentFailedException.class);

        print("audit=" + auditLogRepository.findAllMessages() + " orders=" + orderRepository.count());
        assertThat(orderRepository.count()).as("order rolled back").isZero();
        assertThat(productRepository.findStock(SHOE)).as("stock rolled back").isEqualTo(10);
        assertThat(auditLogRepository.findAllMessages())
                .as("REQUIRES_NEW committed the audit row in its own transaction")
                .containsExactly("PAYMENT_FAILED product=1 qty=1");
    }
}
