package com.martialartssystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Tách @EnableJpaAuditing ra khỏi lớp Application chính để các bài kiểm thử slice
 * (như @WebMvcTest) không bị lỗi khi không nạp JPA context.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
