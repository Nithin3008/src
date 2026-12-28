package com.example.ordertx.common;

/**
 * CHECKED (extends Exception) -> by default Spring does NOT roll back for this.
 * See basics/CheckedExceptionOrderService.java.
 */
public class PaymentDeclinedException extends Exception {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}
