package com.example.ordertx.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AuditLogRepository {

    private final JdbcTemplate jdbc;

    public AuditLogRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String message) {
        jdbc.update("INSERT INTO audit_log (message) VALUES (?)", message);
    }

    public List<String> findAllMessages() {
        return jdbc.queryForList("SELECT message FROM audit_log ORDER BY id", String.class);
    }
}
