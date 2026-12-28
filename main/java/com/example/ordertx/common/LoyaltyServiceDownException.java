package com.example.ordertx.common;

public class LoyaltyServiceDownException extends RuntimeException {
    public LoyaltyServiceDownException() {
        super("Loyalty service is down");
    }
}
