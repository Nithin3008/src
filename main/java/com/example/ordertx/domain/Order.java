package com.example.ordertx.domain;

import java.math.BigDecimal;

public record Order(long id, long productId, int quantity, BigDecimal unitPrice, BigDecimal total, String status) {
}
