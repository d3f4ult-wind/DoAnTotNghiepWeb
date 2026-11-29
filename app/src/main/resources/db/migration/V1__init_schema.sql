-- V1: Schema ban đầu – Hệ thống quản lý bán hàng và tồn kho
-- Đặc tả: docs/design/database.md, sơ đồ: docs/design/erd.puml

CREATE TABLE app_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    DATETIME     NOT NULL,
    CONSTRAINT uk_app_user_username UNIQUE (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE app_setting (
    setting_key   VARCHAR(50)  NOT NULL PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE seller (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(50) NOT NULL,
    active BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_seller_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE category (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    active BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_category_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE supplier (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    phone   VARCHAR(20),
    address VARCHAR(255),
    note    VARCHAR(500),
    active  BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE product (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    code                VARCHAR(50),
    name                VARCHAR(200)   NOT NULL,
    category_id         BIGINT         NOT NULL,
    supplier_id         BIGINT,
    unit                VARCHAR(20)    NOT NULL,
    sale_price          DECIMAL(15, 0) NOT NULL DEFAULT 0,
    cost_price          DECIMAL(15, 0) NOT NULL DEFAULT 0,
    stock_qty           DECIMAL(12, 2) NOT NULL DEFAULT 0,
    low_stock_threshold DECIMAL(12, 2) NOT NULL DEFAULT 0,
    active              BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at          DATETIME       NOT NULL,
    updated_at          DATETIME       NOT NULL,
    CONSTRAINT uk_product_code UNIQUE (code),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id),
    CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id),
    CONSTRAINT ck_product_prices CHECK (sale_price >= 0 AND cost_price >= 0),
    CONSTRAINT ck_product_threshold CHECK (low_stock_threshold >= 0),
    INDEX idx_product_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sales_order (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    code            VARCHAR(30),
    order_date      DATETIME       NOT NULL,
    seller_id       BIGINT         NOT NULL,
    customer_name   VARCHAR(100),
    customer_phone  VARCHAR(20),
    subtotal        DECIMAL(15, 0) NOT NULL,
    discount_amount DECIMAL(15, 0) NOT NULL DEFAULT 0,
    total_amount    DECIMAL(15, 0) NOT NULL,
    payment_method  VARCHAR(20)    NOT NULL,
    payment_status  VARCHAR(20)    NOT NULL,
    paid_amount     DECIMAL(15, 0) NOT NULL DEFAULT 0,
    note            VARCHAR(500),
    status          VARCHAR(20)    NOT NULL,
    created_at      DATETIME       NOT NULL,
    cancelled_at    DATETIME,
    CONSTRAINT uk_sales_order_code UNIQUE (code),
    CONSTRAINT fk_sales_order_seller FOREIGN KEY (seller_id) REFERENCES seller (id),
    CONSTRAINT ck_sales_order_amounts CHECK (subtotal >= 0 AND discount_amount >= 0 AND total_amount >= 0 AND paid_amount >= 0),
    CONSTRAINT ck_sales_order_payment_method CHECK (payment_method IN ('CASH', 'TRANSFER')),
    CONSTRAINT ck_sales_order_payment_status CHECK (payment_status IN ('PAID', 'PARTIAL', 'UNPAID')),
    CONSTRAINT ck_sales_order_status CHECK (status IN ('COMPLETED', 'CANCELLED')),
    INDEX idx_sales_order_date (order_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE sales_order_item (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT         NOT NULL,
    product_id   BIGINT         NOT NULL,
    product_name VARCHAR(200)   NOT NULL,
    unit         VARCHAR(20)    NOT NULL,
    quantity     DECIMAL(12, 2) NOT NULL,
    list_price   DECIMAL(15, 0) NOT NULL,
    unit_price   DECIMAL(15, 0) NOT NULL,
    cost_price   DECIMAL(15, 0) NOT NULL,
    line_total   DECIMAL(15, 0) NOT NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES sales_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_order_item_qty CHECK (quantity > 0),
    CONSTRAINT ck_order_item_prices CHECK (list_price >= 0 AND unit_price >= 0 AND cost_price >= 0 AND line_total >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE stock_receipt (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    code         VARCHAR(30),
    receipt_date DATETIME       NOT NULL,
    supplier_id  BIGINT,
    note         VARCHAR(500),
    total_amount DECIMAL(15, 0) NOT NULL DEFAULT 0,
    created_at   DATETIME       NOT NULL,
    CONSTRAINT uk_stock_receipt_code UNIQUE (code),
    CONSTRAINT fk_stock_receipt_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE stock_receipt_item (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_id BIGINT         NOT NULL,
    product_id BIGINT         NOT NULL,
    quantity   DECIMAL(12, 2) NOT NULL,
    cost_price DECIMAL(15, 0) NOT NULL,
    line_total DECIMAL(15, 0) NOT NULL,
    CONSTRAINT fk_receipt_item_receipt FOREIGN KEY (receipt_id) REFERENCES stock_receipt (id) ON DELETE CASCADE,
    CONSTRAINT fk_receipt_item_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_receipt_item_qty CHECK (quantity > 0),
    CONSTRAINT ck_receipt_item_price CHECK (cost_price >= 0 AND line_total >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE stock_movement (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id      BIGINT         NOT NULL,
    movement_type   VARCHAR(20)    NOT NULL,
    quantity_change DECIMAL(12, 2) NOT NULL,
    stock_after     DECIMAL(12, 2) NOT NULL,
    ref_type        VARCHAR(30),
    ref_id          BIGINT,
    note            VARCHAR(255),
    created_at      DATETIME       NOT NULL,
    CONSTRAINT fk_stock_movement_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_stock_movement_type CHECK (movement_type IN ('OPENING', 'SALE', 'CANCEL_SALE', 'RECEIPT', 'ADJUSTMENT')),
    INDEX idx_stock_movement_product (product_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
