package com.example.ordertx.common;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(long productId, int requested, int available) {
        super("Product " + productId + ": requested " + requested + ", only " + available + " left");
    }
}
