DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS loyalty_points;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;

CREATE TABLE product (
    id     BIGINT PRIMARY KEY,
    name   VARCHAR(100)   NOT NULL,
    price  DECIMAL(10, 2) NOT NULL,
    stock  INT            NOT NULL
);

CREATE TABLE orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id  BIGINT         NOT NULL,
    quantity    INT            NOT NULL,
    unit_price  DECIMAL(10, 2) NOT NULL,
    total       DECIMAL(10, 2) NOT NULL,
    status      VARCHAR(20)    NOT NULL
);

CREATE TABLE payment (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id  BIGINT         NOT NULL,
    amount    DECIMAL(10, 2) NOT NULL
);

CREATE TABLE loyalty_points (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id  BIGINT NOT NULL,
    points    INT    NOT NULL
);

CREATE TABLE audit_log (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    message  VARCHAR(255) NOT NULL
);
