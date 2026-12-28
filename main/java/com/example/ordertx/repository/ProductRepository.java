package com.example.ordertx.repository;

import com.example.ordertx.domain.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * Plain JdbcTemplate. Note: there is NO @Transactional here.
 * JdbcTemplate automatically uses the connection of the current transaction
 * if one exists (Spring keeps it in a ThreadLocal). If there is no transaction,
 * every statement runs on its own in auto-commit mode and is saved immediately.
 */
@Repository
public class ProductRepository {

    private final JdbcTemplate jdbc;

    public ProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(long id, String name, BigDecimal price, int stock) {
        jdbc.update("INSERT INTO product (id, name, price, stock) VALUES (?, ?, ?, ?)", id, name, price, stock);
    }

    public Product findById(long id) {
        return jdbc.queryForObject(
                "SELECT id, name, price, stock FROM product WHERE id = ?",
                (rs, n) -> new Product(rs.getLong("id"), rs.getString("name"),
                        rs.getBigDecimal("price"), rs.getInt("stock")),
                id);
    }

    public BigDecimal findPrice(long id) {
        return jdbc.queryForObject("SELECT price FROM product WHERE id = ?", BigDecimal.class, id);
    }

    public int findStock(long id) {
        return jdbc.queryForObject("SELECT stock FROM product WHERE id = ?", Integer.class, id);
    }

    public void updateStock(long id, int newStock) {
        jdbc.update("UPDATE product SET stock = ? WHERE id = ?", newStock, id);
    }

    public void updatePrice(long id, BigDecimal newPrice) {
        jdbc.update("UPDATE product SET price = ? WHERE id = ?", newPrice, id);
    }
}
