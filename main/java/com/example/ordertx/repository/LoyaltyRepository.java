package com.example.ordertx.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LoyaltyRepository {

    private final JdbcTemplate jdbc;

    public LoyaltyRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(long orderId, int points) {
        jdbc.update("INSERT INTO loyalty_points (order_id, points) VALUES (?, ?)", orderId, points);
    }

    public int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM loyalty_points", Integer.class);
    }
}
