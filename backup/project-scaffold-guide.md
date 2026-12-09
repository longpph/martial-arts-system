# Tài liệu khởi tạo khung dự án Spring Boot MVC (`no-name`)

> **Ngày xuất:** 2026-12-02  
> **Đường dẫn dự án:** `D:\java-spring-mvc\no-name`  
> **Trạng thái kiểm chứng:** Đã tải toàn bộ dependency qua Maven Wrapper và biên dịch thành công (`.\mvnw.cmd -B clean test-compile` → `BUILD SUCCESS`). Không có code nghiệp vụ, Controller, Service, Entity, cấu hình Security hay nội dung HTML/CSS/JS thực.

---

## Giả định đã sử dụng

- **Tên dự án / `artifactId` tạm:** `no-name` (khớp tên thư mục gốc).
- **Package gốc tạm:** `com.example.noname` (dấu gạch ngang không hợp lệ trong Java package; có thể refactor đổi tên sau).
- **Phiên bản Java:** **Java 21 (LTS)** — khớp với `JAVA_HOME` (`jdk-21.0.11`) đang cài sẵn trên máy. *(Lưu ý: `java -version` trên `PATH` hiện là JDK 17; Maven Wrapper `mvnw.cmd` ưu tiên `JAVA_HOME` nên build/run bằng JDK 21 bình thường. Nếu chạy `java -jar` trực tiếp, hãy trỏ `PATH` về JDK 21 hoặc đổi `<java.version>` về `17`.)*
- **Phiên bản Spring Boot:** **3.5.16** (bản ổn định mới nhất của nhánh Spring Boot 3.x trên Maven Central).
- **Thư viện ngoài Spring Boot BOM:** `jjwt` **0.13.0**, `springdoc-openapi-starter-webmvc-ui` **2.10.1** (nhánh 2.x tương thích Spring Boot 3.x).

---

## 1. Cây thư mục đầy đủ

```text
D:\java-spring-mvc\no-name\
├── pom.xml                                  # Khai báo build Maven, Java 21, Spring Boot 3.5.16 và các dependency
├── mvnw                                     # Maven Wrapper script cho Linux/macOS
├── mvnw.cmd                                 # Maven Wrapper script cho Windows
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties         # Cấu hình phiên bản Maven Wrapper (Maven 3.9.16)
├── .gitignore                               # Loại trừ target/, IDE, .env và file chứa secret khỏi Git
├── README.md                                # Tổng quan khung dự án và hướng dẫn chạy nhanh
│
├── backup/
│   └── project-scaffold-guide.md            # File tài liệu tổng hợp này
│
├── docs/
│   └── ai/                                  # Bộ nhớ dài hạn cho AI qua các phiên làm việc
│       ├── PROJECT_CONTEXT.md               # Giới thiệu dự án, mục tiêu, đối tượng, phạm vi
│       ├── CURRENT_STATE.md                 # Nhật ký ngắn gọn: Đã làm / Đang làm / Việc tiếp theo
│       ├── ARCHITECTURE.md                  # Kiến trúc phân tầng, cấu trúc package, chiến lược binding
│       ├── HANDOFF.md                       # Bàn giao giữa các phiên (kèm hướng dẫn đầu/cuối phiên)
│       ├── DECISIONS.md                     # Các quyết định kỹ thuật đã chốt (ADR-001 → ADR-007)
│       ├── DATABASE.md                      # Khung mô tả bảng, quan hệ, ràng buộc, quy ước đặt tên
│       ├── API_SPECIFICATION.md             # Khung đặc tả endpoint MVC & REST API, mã lỗi, phân quyền
│       ├── BUSINESS_RULES.md                # Khung quy tắc nghiệp vụ, vai trò, trường hợp biên
│       ├── rules/
│       │   └── .gitkeep                     # Để trống — bổ sung rule cho AI sau
│       └── skills/
│           └── .gitkeep                     # Để trống — bổ sung skill cho AI sau
│
└── src/
    ├── main/
    │   ├── java/com/example/noname/
    │   │   ├── Application.java             # Entry point @SpringBootApplication (chỉ bootstrap, không code nghiệp vụ)
    │   │   ├── controller/                  # Spring MVC Controller trả về View Thymeleaf
    │   │   │   └── api/                     # @RestController cho REST API (JSON) mở rộng về sau
    │   │   ├── service/                     # Interface định nghĩa tầng nghiệp vụ
    │   │   │   └── impl/                    # Class @Service triển khai logic nghiệp vụ & @Transactional
    │   │   ├── repository/                  # Spring Data JPA Repository (JpaRepository)
    │   │   ├── model/                       # JPA Entity (tự viết constructor, getter/setter, equals/hashCode/toString)
    │   │   │   └── enums/                   # Enum dùng chung trong domain (Role, Status, ...)
    │   │   ├── dto/                         # DTO (khuyến nghị Java record) cho API hoặc form nhạy cảm
    │   │   ├── config/                      # Cấu hình Spring Bean (WebMvc, JPA Auditing, OpenAPI, ...)
    │   │   ├── security/                    # SecurityFilterChain, UserDetailsService, OAuth2, JWT filter/provider
    │   │   ├── exception/                   # Custom Exception & GlobalExceptionHandler (@ControllerAdvice)
    │   │   ├── validator/                   # Custom Bean Validation annotation/validator
    │   │   ├── constant/                    # Hằng số hệ thống (URL, Role, Message key, ...)
    │   │   └── util/                        # Hàm tiện ích thuần Java (Date, String, File, ...)
    │   └── resources/
    │       ├── application.properties       # Cấu hình chung mọi môi trường
    │       ├── application-dev.properties   # Cấu hình môi trường dev (MySQL local, ddl-auto=update, tắt cache Thymeleaf)
    │       ├── application-prod.properties  # Cấu hình môi trường prod (env vars, ddl-auto=validate, bật cache)
    │       ├── messages.properties          # Thông điệp hiển thị & thông báo lỗi Validation (UTF-8)
    │       ├── templates/                   # View Thymeleaf (.html)
    │       │   ├── layout/                  # Layout khung chung (base layout)
    │       │   ├── fragments/               # Thành phần tái sử dụng (header, footer, navbar, sidebar, alert)
    │       │   ├── auth/                    # Trang đăng nhập, đăng ký, quên mật khẩu
    │       │   ├── admin/                   # Giao diện khu vực quản trị
    │       │   ├── user/                    # Giao diện khu vực người dùng
    │       │   └── error/                   # Trang lỗi tùy biến (403, 404, 500)
    │       └── static/                      # Tài nguyên tĩnh phục vụ trực tiếp
    │           ├── css/                     # Stylesheet tùy biến
    │           ├── js/                      # JavaScript thuần tùy biến
    │           ├── images/                  # Hình ảnh, icon, logo
    │           └── vendor/                  # Thư viện CSS/JS bên thứ ba (nếu host local)
    └── test/
        └── java/com/example/noname/
            ├── controller/                  # Unit/Slice test Controller (@WebMvcTest + MockMvc)
            ├── service/                     # Unit test Service (JUnit 5 + Mockito)
            ├── repository/                  # Slice test Repository (@DataJpaTest)
            └── integration/                 # Integration test toàn luồng (@SpringBootTest)
```

*(Lưu ý nhỏ: Các thư mục rỗng trong `src/` được giữ sạch không chèn `.gitkeep` để tránh làm rối cây package trong IDE như IntelliJ IDEA; Git sẽ chỉ track các thư mục này khi thêm file đầu tiên vào.)*

---

## 2. Vai trò từng phần & Luồng MVC

### Luồng xử lý MVC chuẩn
```text
HTTP Request
  → Security Filter Chain (kiểm tra xác thực & phân quyền)
  → Controller (nhận request, @ModelAttribute/@RequestParam, @Valid + BindingResult)
  → Service (xử lý nghiệp vụ, @Transactional, kiểm tra quy tắc, load & copy field an toàn khi update)
  → Repository (Spring Data JPA sinh truy vấn)
  → Database (MySQL)
  → Model / DTO (đưa dữ liệu vào Model hoặc trả JSON nếu là /api)
  → View Thymeleaf (render HTML hoàn chỉnh từ server trả về trình duyệt)
```

### Nguyên tắc kiến trúc
- **Tách lớp rõ ràng:** Controller chỉ gọi Service; Service gọi Repository (hoặc Service khác); Controller không truy cập trực tiếp Repository.
- **Controller mỏng:** chỉ điều phối HTTP (đọc tham số, kiểm tra `BindingResult`, đẩy dữ liệu vào `Model`, trả về tên View hoặc `redirect:` theo mẫu PRG).
- **Logic nghiệp vụ tập trung ở Service:** quản lý transaction (`@Transactional`), kiểm tra quyền/trạng thái, load Entity theo `id` rồi chép các trường được phép sửa trước khi lưu.

### Vai trò ngắn gọn các nhóm thư mục chính
- `controller/` & `controller/api/`: Tách biệt rõ endpoint trả View Thymeleaf và endpoint REST API JSON để dễ áp dụng 2 `SecurityFilterChain` khác nhau (Session/Form cho Web, Stateless JWT cho `/api/**`).
- `service/` & `service/impl/`: Tách interface và implementation giúp dễ mock khi unit test và giữ hợp đồng nghiệp vụ rõ ràng.
- `model/` & `dto/`: `model` ánh xạ bảng CSDL (JPA Entity); `dto` dùng cho payload API hoặc form chứa trường nhạy cảm nhằm tránh lộ cấu trúc DB và chống mass assignment.
- `security/`, `config/`, `exception/`, `validator/`: Tách riêng mối quan tâm xuyên suốt (cross-cutting concerns) để không trộn lẫn vào code nghiệp vụ.
- `templates/` & `static/`: Tổ chức giao diện theo vai trò (`auth`, `admin`, `user`, `error`) và thành phần dùng chung (`layout`, `fragments`).

---

## 3. Bảng Dependency (Maven)

Dự án cố ý **KHÔNG** khai báo Lombok và **KHÔNG** khai báo MapStruct.

| Tên | `groupId:artifactId` | Mục đích | Bắt buộc / Tùy chọn |
| :--- | :--- | :--- | :--- |
| Spring Web (MVC) | `org.springframework.boot:spring-boot-starter-web` | Spring MVC, Tomcat nhúng, Jackson JSON | Bắt buộc |
| Thymeleaf | `org.springframework.boot:spring-boot-starter-thymeleaf` | Template engine render HTML phía server | Bắt buộc |
| Thymeleaf Security 6 | `org.thymeleaf.extras:thymeleaf-extras-springsecurity6` | Tích hợp thuộc tính `sec:authorize`, `sec:authentication` trên HTML | Bắt buộc |
| Spring Data JPA | `org.springframework.boot:spring-boot-starter-data-jpa` | ORM Hibernate, `JpaRepository`, HikariCP | Bắt buộc |
| MySQL Driver | `com.mysql:mysql-connector-j` (`runtime`) | JDBC Driver kết nối MySQL | Bắt buộc |
| Validation | `org.springframework.boot:spring-boot-starter-validation` | Jakarta Bean Validation (`@Valid`, `@NotBlank`, ...) + `BindingResult` | Bắt buộc |
| Spring Security | `org.springframework.boot:spring-boot-starter-security` | Authentication & Authorization (Form login, Session, CSRF, Filter Chain) | Bắt buộc |
| OAuth2 Client | `org.springframework.boot:spring-boot-starter-oauth2-client` | Đăng nhập qua nhà cung cấp OAuth2 (Google, GitHub, ...) | Bắt buộc *(theo định hướng đã chốt)* |
| JWT (JJWT 0.13.0) | `io.jsonwebtoken:jjwt-api`, `jjwt-impl` (`runtime`), `jjwt-jackson` (`runtime`) | Ký, phân tích và xác thực JWT cho REST API mở rộng | Bắt buộc *(cho nhánh REST API)* |
| Spring Boot DevTools | `org.springframework.boot:spring-boot-devtools` (`runtime`, `optional`) | Auto-restart & LiveReload khi dev; tự loại khỏi JAR production | Tùy chọn |
| Actuator | `org.springframework.boot:spring-boot-starter-actuator` | Endpoint giám sát `/actuator/health`, `/actuator/info` | Tùy chọn |
| SpringDoc OpenAPI | `org.springdoc:springdoc-openapi-starter-webmvc-ui` (`2.10.1`) | Tự sinh tài liệu OpenAPI 3 & Swagger UI cho REST API | Tùy chọn |
| Spring Boot Test | `org.springframework.boot:spring-boot-starter-test` (`test`) | JUnit 5, Mockito, AssertJ, MockMvc | Bắt buộc |
| Spring Security Test | `org.springframework.security:spring-security-test` (`test`) | Hỗ trợ `@WithMockUser`, `csrf()` khi test bảo mật | Bắt buộc |
| H2 Database | `com.h2database:h2` (`test`) | CSDL in-memory chạy test nhanh không cần Docker | Tùy chọn *(đang bật mặc định)* |
| Testcontainers (MySQL) | `org.springframework.boot:spring-boot-testcontainers`, `org.testcontainers:mysql`, `org.testcontainers:junit-jupiter` (`test`) | Chạy MySQL thật trong Docker cho integration test | Tùy chọn *(để dạng comment sẵn trong `pom.xml`)* |

### So sánh nhanh H2 vs Testcontainers cho kiểm thử
- **H2 (`test`):**
  - *Ưu điểm:* cực nhanh, nhẹ, không cần cài Docker, phù hợp unit/slice test đơn giản.
  - *Nhược điểm:* cú pháp SQL và hành vi (index, collation, `AUTO_INCREMENT`, JSON/native query) đôi khi khác MySQL thật.
- **Testcontainers (MySQL):**
  - *Ưu điểm:* chạy đúng phiên bản MySQL thật, phát hiện sớm lỗi SQL/migration trước khi lên production.
  - *Nhược điểm:* bắt buộc máy/CI có Docker, khởi động container tốn thêm vài giây.

---

## 4. Nội dung `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- Spring Boot 3.x bản ổn định mới nhất -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.16</version>
        <relativePath/> <!-- Tra cứu parent từ repository -->
    </parent>

    <!-- Đổi groupId, artifactId, name khi đặt tên dự án chính thức -->
    <groupId>com.example</groupId>
    <artifactId>no-name</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <packaging>jar</packaging>

    <name>no-name</name>
    <description>Spring Boot MVC Web Application Scaffold (Thymeleaf + JPA + MySQL + Security)</description>

    <properties>
        <java.version>21</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>

        <!-- Phiên bản các thư viện ngoài Spring Boot BOM -->
        <jjwt.version>0.13.0</jjwt.version>
        <springdoc.version>2.10.1</springdoc.version>
    </properties>

    <dependencies>
        <!-- ==================== WEB & MVC ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- ==================== VIEW (THYMELEAF) ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.thymeleaf.extras</groupId>
            <artifactId>thymeleaf-extras-springsecurity6</artifactId>
        </dependency>

        <!-- ==================== DATA & DATABASE (JPA + MYSQL) ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- ==================== VALIDATION ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- ==================== SECURITY & OAUTH2 ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-oauth2-client</artifactId>
        </dependency>

        <!-- ==================== JWT (MỞ RỘNG REST API) ==================== -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- ==================== DEVTOOLS (TÙY CHỌN - CHỈ DÙNG KHI DEV) ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- ==================== MONITORING & API DOCS (TÙY CHỌN) ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>${springdoc.version}</version>
        </dependency>

        <!-- ==================== TESTING ==================== -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>

        <!-- H2 in-memory database cho test nhanh (không cần Docker) -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>

        <!--
            Tùy chọn thay thế H2 bằng Testcontainers (chạy MySQL thật trong Docker khi chạy integration test):
            Bỏ comment 3 dependency dưới đây khi máy đã cài Docker và cần test sát MySQL thật.
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-testcontainers</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>mysql</artifactId>
            <scope>test</scope>
        </dependency>
        -->

        <!-- LƯU Ý: Dự án cố ý KHÔNG dùng Lombok và KHÔNG dùng MapStruct -->
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

---

## 5. Các file `application.properties` mẫu

> **Cảnh báo bảo mật:** Tuyệt đối **KHÔNG** commit mật khẩu MySQL thật, JWT secret hay OAuth2 client secret lên Git. Hãy truyền qua biến môi trường (`DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`...) hoặc đặt trong file `application-local.properties` (đã được thêm vào `.gitignore`).

### `src/main/resources/application.properties` (Chung)
```properties
# --- Thông tin ứng dụng ---
spring.application.name=no-name

# --- Profile mặc định ---
spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}

# --- Server & Encoding UTF-8 ---
server.port=${SERVER_PORT:8080}
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true

# --- Thymeleaf (View Engine) ---
spring.thymeleaf.encoding=UTF-8
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.mode=HTML

# --- Đa ngôn ngữ / Thông báo Validation (messages.properties) ---
spring.messages.basename=messages
spring.messages.encoding=UTF-8

# --- JPA / Hibernate (Cấu hình chung) ---
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.time_zone=Asia/Ho_Chi_Minh

# --- Jackson (JSON cho REST API mở rộng về sau) ---
spring.jackson.time-zone=Asia/Ho_Chi_Minh

# --- Spring Boot Actuator (Tùy chọn) ---
management.endpoints.web.exposure.include=health,info

# --- Khung cấu hình OAuth2 Client (bỏ comment và điền qua biến môi trường khi dùng) ---
# spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
# spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
# spring.security.oauth2.client.registration.google.scope=openid,profile,email

# --- Khung cấu hình JWT (tùy biến dùng khi mở rộng REST API) ---
# app.jwt.secret=${JWT_SECRET}
# app.jwt.expiration-ms=${JWT_EXPIRATION_MS:3600000}
```

### `src/main/resources/application-dev.properties` (Development)
```properties
# --- Kết nối MySQL (Development) ---
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/no_name_dev?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&useSSL=false&allowPublicKeyRetrieval=true}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# --- JPA / Hibernate (Development) ---
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# --- Thymeleaf (Development) ---
spring.thymeleaf.cache=false

# --- Spring Boot DevTools ---
spring.devtools.restart.enabled=true
spring.devtools.livereload.enabled=true

# --- Logging (Development) ---
logging.level.com.example.noname=DEBUG
logging.level.org.hibernate.SQL=DEBUG
# logging.level.org.hibernate.orm.jdbc.bind=TRACE

# --- SpringDoc / Swagger UI (Development) ---
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
```

### `src/main/resources/application-prod.properties` (Production)
```properties
# --- Kết nối MySQL (Production) ---
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# HikariCP Connection Pool
spring.datasource.hikari.maximum-pool-size=${DB_POOL_MAX_SIZE:20}
spring.datasource.hikari.minimum-idle=${DB_POOL_MIN_IDLE:5}
spring.datasource.hikari.connection-timeout=30000

# --- JPA / Hibernate (Production) ---
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# --- Thymeleaf (Production) ---
spring.thymeleaf.cache=true

# --- Xử lý lỗi an toàn ---
server.error.include-stacktrace=never
server.error.include-message=never

# --- Tắt Swagger UI ở Production ---
springdoc.api-docs.enabled=false
springdoc.swagger-ui.enabled=false

# --- Logging (Production) ---
logging.level.root=INFO
logging.level.com.example.noname=INFO
```

---

## 6. Bộ file bộ nhớ dài hạn cho AI (`docs/ai/`)

- `docs/ai/PROJECT_CONTEXT.md`: Thông tin chung, Tech Stack đã chốt, khung Mục tiêu / Đối tượng sử dụng / In Scope / Out of Scope.
- `docs/ai/CURRENT_STATE.md`: Nhật ký ngắn gọn 3 mục **Đã làm / Đang làm / Việc tiếp theo**.
- `docs/ai/ARCHITECTURE.md`: Luồng MVC, vai trò từng package, chiến lược Data Binding & chống Mass Assignment, khung thiết kế module chi tiết.
- `docs/ai/HANDOFF.md`: Có sẵn dòng hướng dẫn ngay đầu file:
  > *Đầu phiên: đọc `PROJECT_CONTEXT`, `CURRENT_STATE`, `HANDOFF`, `DECISIONS`. Cuối phiên: cập nhật `CURRENT_STATE` và `HANDOFF`.*
  Kèm 4 mục: Công việc đang dang dở, Lưu ý quan trọng, File đã sửa gần nhất, Bước tiếp theo.
- `docs/ai/DECISIONS.md`: Đã điền sẵn 7 quyết định kỹ thuật (`ADR-001` đến `ADR-007`) tương ứng toàn bộ mục 3 kèm lý do và ngày `2026-12-02`.
- `docs/ai/DATABASE.md`: Quy ước MySQL `utf8mb4` + đặt tên `snake_case`, cùng khung Danh sách bảng, Quan hệ/ERD, Ràng buộc & Index, Seed Data.
- `docs/ai/API_SPECIFICATION.md`: Quy ước Web MVC (PRG) & REST API (`/api/v1/**`, JWT), khung bảng Endpoint MVC, Endpoint REST API, Mã lỗi chuẩn, Ma trận phân quyền.
- `docs/ai/BUSINESS_RULES.md`: Khung Vai trò người dùng, Quy tắc nghiệp vụ (`BR-xxx`), Validation Rules, Luồng trạng thái, Edge Cases.
- `docs/ai/rules/.gitkeep` và `docs/ai/skills/.gitkeep`: Để rỗng sẵn sàng bổ sung sau.

---

## 7. Hướng dẫn kiểm tra khởi tạo thành công

### Bước 1: Tạo database MySQL với `utf8mb4`
Chạy câu lệnh sau trong MySQL Workbench hoặc MySQL CLI:
```sql
CREATE DATABASE IF NOT EXISTS no_name_dev
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Bước 2: Thiết lập thông tin kết nối DB tạm thời trên terminal (PowerShell)
```powershell
cd D:\java-spring-mvc\no-name
$env:DB_USERNAME="root"
$env:DB_PASSWORD="mat_khau_mysql_cua_ban"
```

### Bước 3: Build và chạy bằng Maven Wrapper
```powershell
# Kiểm tra biên dịch & đóng gói JAR (bỏ qua test vì chưa có test case)
.\mvnw.cmd clean package -DskipTests

# Chạy ứng dụng với profile dev mặc định
.\mvnw.cmd spring-boot:run
```
*(Trên Linux/macOS dùng `./mvnw` thay cho `.\mvnw.cmd`.)*

### Bước 4: Cách xác nhận ứng dụng khởi động thành công
- Console in ra:
  - `The following 1 profile is active: "dev"`
  - `HikariPool-1 - Start completed.` (kết nối MySQL thành công)
  - `Tomcat started on port 8080 (http)`
  - `Started Application in ... seconds`
- Mở trình duyệt vào `http://localhost:8080`:
  - Vì `spring-boot-starter-security` đã được thêm nhưng chưa có cấu hình Security, Spring Security sẽ tự chuyển hướng về trang `/login` mặc định và in `Using generated security password: ...` trong console. Thấy trang login mặc định của Spring Security nghĩa là Spring MVC + Tomcat + JPA/MySQL + Security đều đã hoạt động bình thường.

---

## 8. Lưu ý lỗi thường gặp & Thứ tự code tiếp theo

### Các lỗi thường gặp cần tránh
1. **Xung đột phiên bản dependency:** Không ghi đè `<version>` thủ công cho các thư viện đã được `spring-boot-starter-parent` (BOM) quản lý (như `mysql-connector-j`, `hibernate-core`, `thymeleaf-extras-springsecurity6`, `spring-security-*`). Chỉ khai báo version cho thư viện ngoài BOM (`jjwt`, `springdoc`).
2. **Driver MySQL 8 & lỗi `Public Key Retrieval is not allowed`:** Driver chuẩn là `com.mysql.cj.jdbc.Driver` (không dùng `com.mysql.jdbc.Driver` cũ). Khi chạy local với MySQL 8 (`caching_sha2_password`) và `useSSL=false`, cần có `allowPublicKeyRetrieval=true` trên URL dev (đã cấu hình sẵn trong `application-dev.properties`).
3. **Charset `utf8mb4` (lỗi dấu tiếng Việt / emoji):** Luôn tạo DB với `CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci`, đồng thời giữ `useUnicode=true&characterEncoding=UTF-8` trên JDBC URL và `server.servlet.encoding.force=true` (đã cấu hình sẵn).
4. **Lệch múi giờ giữa Java và MySQL:** Luôn đồng bộ `serverTimezone=Asia/Ho_Chi_Minh` trên JDBC URL cùng `spring.jpa.properties.hibernate.jdbc.time_zone=Asia/Ho_Chi_Minh` và `spring.jackson.time-zone=Asia/Ho_Chi_Minh` để tránh lệch 7 tiếng khi lưu/đọc `LocalDateTime`/`Instant`.
5. **Chênh lệch JDK trên máy:** `JAVA_HOME` hiện là JDK 21 còn `java` trên `PATH` là JDK 17 — nếu sau này chạy `java -jar target\no-name-0.0.1-SNAPSHOT.jar`, hãy dùng `java` thuộc JDK 21 (hoặc cập nhật `PATH`) để tránh lỗi `UnsupportedClassVersionError` (class file version 65.0).
6. **Không để `ddl-auto=update` ở production:** Luôn dùng `validate` ở `application-prod.properties`.

### Thứ tự triển khai code đề xuất
1. **Chốt yêu cầu & đổi tên dự án:** cập nhật `PROJECT_CONTEXT.md`, `DATABASE.md`, `BUSINESS_RULES.md`, đổi `artifactId` và package gốc `com.example.<tenduan>`.
2. **Entity (`model/`, `model/enums/`):** thiết kế bảng, quan hệ, ràng buộc JPA, tự viết constructor / getter / setter / `equals` / `hashCode` / `toString`.
3. **Repository (`repository/`):** tạo interface kế thừa `JpaRepository`, định nghĩa truy vấn cần thiết.
4. **Service (`service/`, `service/impl/`):** cài đặt nghiệp vụ, `@Transactional`, quy tắc cập nhật an toàn (load theo `id` → copy trường cho phép sửa) và viết unit test.
5. **Controller (`controller/`):** xây dựng MVC Controller mỏng với `@ModelAttribute` + `@Valid` + `BindingResult`, `@InitBinder` + `setAllowedFields(...)` cho form nhạy cảm, và `GlobalExceptionHandler`.
6. **View (`templates/`, `static/`):** dựng `layout` + `fragments` trước, sau đó làm từng màn hình Thymeleaf và CSS/JS thuần.
7. **Security (`security/`):** cấu hình `SecurityFilterChain`, `UserDetailsService`, `PasswordEncoder` (BCrypt), phân quyền URL, tích hợp `sec:authorize` trên Thymeleaf, sau đó mới mở rộng OAuth2 và JWT cho `controller/api/`.
