package com.martialartssystem.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Chuyển dữ liệu trạng thái tài khoản cũ {@code INACTIVE} ("Ngưng hoạt động" — đã loại bỏ)
 * sang {@code LOCKED} ("Khoá tài khoản") để enum {@code UserStatus} không lỗi khi đọc bản ghi cũ.
 * Idempotent — chạy ở mọi profile, không làm gì nếu không còn bản ghi {@code INACTIVE}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LegacyUserStatusMigration implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(LegacyUserStatusMigration.class);

    private final JdbcTemplate jdbcTemplate;

    public LegacyUserStatusMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            int updated = jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE status = 'INACTIVE'");
            if (updated > 0) {
                log.info("Đã chuyển {} tài khoản trạng thái INACTIVE (cũ) sang LOCKED (Khoá tài khoản).", updated);
            }
        } catch (DataAccessException ex) {
            log.warn("Không thể chuẩn hóa trạng thái tài khoản cũ INACTIVE → LOCKED: {}", ex.getMessage());
        }
    }
}
