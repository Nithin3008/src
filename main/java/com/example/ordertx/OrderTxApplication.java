package com.example.ordertx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot auto-configures a DataSource (H2) and a JdbcTransactionManager,
 * and turns on @Transactional support (@EnableTransactionManagement) for us.
 *
 * Run the demos with:  mvn test
 * Run one demo with:   mvn test -Dtest=AtomicityTest
 */
@SpringBootApplication
public class OrderTxApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderTxApplication.class, args);
    }
}
