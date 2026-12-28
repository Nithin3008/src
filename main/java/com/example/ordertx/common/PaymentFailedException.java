package com.example.ordertx.common;

/** Unchecked (extends RuntimeException) -> Spring rolls back by default. */
public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
