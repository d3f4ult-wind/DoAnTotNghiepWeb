-- V3: Nhật ký lỗi hệ thống (lỗi bất ngờ – HTTP 500) để Quản trị viên xem và xử lý.
-- Mỗi lỗi có một mã ngắn (error_code, ví dụ E-7K3M9Q) hiện cho người dùng, để họ báo lại khi cần.
-- Ghi bởi: common/GlobalExceptionHandler -> errorlog/ErrorLogService. Xem: docs/decisions.md D22.

CREATE TABLE error_log (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    error_code     VARCHAR(20)   NOT NULL,
    occurred_at    DATETIME      NOT NULL,
    username       VARCHAR(50)   NULL,
    http_method    VARCHAR(10)   NULL,
    path           VARCHAR(255)  NULL,
    exception_type VARCHAR(255)  NOT NULL,
    message        VARCHAR(1000) NULL,
    stack_trace    TEXT          NULL,
    resolved       BOOLEAN       NOT NULL DEFAULT FALSE,
    resolved_at    DATETIME      NULL,
    resolved_by    VARCHAR(50)   NULL,
    CONSTRAINT uk_error_log_code UNIQUE (error_code),
    INDEX idx_error_log_occurred (occurred_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
