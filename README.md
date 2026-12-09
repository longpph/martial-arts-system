# martial_arts_system (Hệ thống Quản lý Trung tâm Võ thuật)

> **Trạng thái:** Đã chốt tên dự án (`martial_arts_system`, package gốc `com.martialartssystem`), hoàn tất phân tích nghiệp vụ & thiết kế CSDL v2.0 (26 bảng chuẩn 1NF–3NF) — sẵn sàng triển khai Sprint 1.

## Công nghệ chính
- **Java:** 21 (LTS)
- **Framework:** Spring Boot 3.5.16 (Spring MVC, Spring Data JPA, Spring Security)
- **Build tool:** Maven (kèm Maven Wrapper `mvnw` / `mvnw.cmd`), đóng gói `jar`
- **Database:** MySQL (Hibernate ORM)
- **View:** Thymeleaf + HTML/CSS/JavaScript thuần
- **Mở rộng:** REST API + JWT (`jjwt`) + OAuth2 Client

## Tài liệu bộ nhớ cho AI
Toàn bộ ngữ cảnh, kiến trúc, quyết định kỹ thuật và bàn giao giữa các phiên làm việc nằm trong thư mục `docs/ai/`:
- `docs/ai/PROJECT_CONTEXT.md`
- `docs/ai/CURRENT_STATE.md`
- `docs/ai/ARCHITECTURE.md`
- `docs/ai/HANDOFF.md`
- `docs/ai/DECISIONS.md`
- `docs/ai/DATABASE.md`
- `docs/ai/API_SPECIFICATION.md`
- `docs/ai/BUSINESS_RULES.md`
- `docs/ai/rules/ai-coding-rules.md`

## Chạy nhanh (Development)
1. Tạo database MySQL `martial_arts_system_dev` với charset `utf8mb4`.
2. Cấu hình biến môi trường `DB_USERNAME` và `DB_PASSWORD` (hoặc tạo `application-local.properties` không commit lên Git).
3. Chạy ứng dụng bằng Maven Wrapper:
   - Windows: `.\mvnw.cmd spring-boot:run`
   - Linux/macOS: `./mvnw spring-boot:run`
