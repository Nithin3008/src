package com.example.ordertx.repository;

import com.example.ordertx.domain.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long productId, int quantity, BigDecimal unitPrice, BigDecimal total, String status) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (product_id, quantity, unit_price, total, status) VALUES (?, ?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setLong(1, productId);
            ps.setInt(2, quantity);
            ps.setBigDecimal(3, unitPrice);
            ps.setBigDecimal(4, total);
            ps.setString(5, status);
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public void updateStatus(long orderId, String status) {
        jdbc.update("UPDATE orders SET status = ? WHERE id = ?", status, orderId);
    }

    public int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
    }

    public BigDecimal sumOfTotals() {
        return jdbc.queryForObject("SELECT COALESCE(SUM(total), 0) FROM orders", BigDecimal.class);
    }

    public List<Order> findAll() {
        return jdbc.query("SELECT * FROM orders ORDER BY id",
                (rs, n) -> new Order(rs.getLong("id"), rs.getLong("product_id"), rs.getInt("quantity"),
                        rs.getBigDecimal("unit_price"), rs.getBigDecimal("total"), rs.getString("status")));
    }
}
