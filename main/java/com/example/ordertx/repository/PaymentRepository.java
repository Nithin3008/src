package com.example.ordertx.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public class PaymentRepository {

    private final JdbcTemplate jdbc;

    public PaymentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(long orderId, BigDecimal amount) {
        jdbc.update("INSERT INTO payment (order_id, amount) VALUES (?, ?)", orderId, amount);
    }

    public int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM payment", Integer.class);
    }
}
