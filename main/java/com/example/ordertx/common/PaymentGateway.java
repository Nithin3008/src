package com.example.ordertx.common;

import com.example.ordertx.repository.PaymentRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Fake payment gateway. Tests flip {@link #setFailing(boolean)} to simulate
 * a card being declined AFTER we've already touched stock and orders.
 */
@Component
public class PaymentGateway {

    private final PaymentRepository paymentRepository;
    private volatile boolean failing = false;

    public PaymentGateway(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    /** Throws an UNCHECKED exception when failing. */
    public void charge(long orderId, BigDecimal amount) {
        if (failing) {
            throw new PaymentFailedException("Card declined for order " + orderId);
        }
        paymentRepository.insert(orderId, amount);
    }

    /** Same thing, but throws a CHECKED exception when failing. */
    public void chargeOrDecline(long orderId, BigDecimal amount) throws PaymentDeclinedException {
        if (failing) {
            throw new PaymentDeclinedException("Card declined for order " + orderId);
        }
        paymentRepository.insert(orderId, amount);
    }
}
