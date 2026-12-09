# PROJECT_CONTEXT — Ngữ cảnh dự án

> Cập nhật lần cuối: 2026-12-04  
> Trạng thái: **Đã chốt phạm vi, nghiệp vụ & thiết kế CSDL v2.0 (chuẩn 1NF – 2NF – 3NF)**  
> Tài liệu thiết kế trực quan (ERD + Flowcharts): `plan/martial_arts_system_design.html`

## 1. Thông tin chung
- **Tên dự án / `artifactId`:** `martial_arts_system` (Hệ thống Quản lý Trung tâm Võ thuật)
- **Thư mục gốc:** `D:\java-spring-mvc\martial-arts-system`
- **Package gốc Java:** `com.martialartssystem`
- **Database dev mặc định:** `martial_arts_system_dev` (MySQL 8, `utf8mb4_unicode_ci`, `Asia/Ho_Chi_Minh`)
- **Loại ứng dụng:** Ứng dụng web Server-Side Rendering (**Spring Boot 3.5 MVC + Thymeleaf**), có kiến trúc mở rộng **REST API (JWT)** và **đa cổng thanh toán (Strategy Pattern)**.
- **Bối cảnh phát triển:** Dự án cá nhân xây dựng bài bản cho CV/Portfolio, chú trọng chuẩn hóa CSDL (1NF–3NF), phân tách lớp rõ ràng, xử lý đồng thời và tính nguyên tử giao dịch.

## 2. Mục tiêu dự án
Xây dựng hệ thống quản lý vận hành toàn diện cho trung tâm võ thuật đa bộ môn, giải quyết 4 bài toán thực tế:
1. **Đa bộ môn (có đai & không có đai):** Hỗ trợ song song môn có thang đai truyền thống (Taekwondo, Vovinam, Karate, BJJ...) qua `belt_ranks` và môn không dùng đai (Boxing, MMA, Sanda, Muay Thai...) qua cờ `has_belt_system = FALSE` kết hợp `skill_level`.
2. **Song hành 2 hình thức đào tạo:**
   - **Lớp nhóm lịch cố định:** 1 gói lớp nhóm gắn cố định với 1 lớp học, hỗ trợ bảo lưu và chuyển lớp có lưu lịch sử (`class_transfers`).
   - **Kèm riêng 1-1 (`private_sessions`):** Kết nối Học viên – Thầy theo lịch rảnh, hỗ trợ cả gói nhiều buổi lẫn đặt lẻ (Thầy xác nhận trước rồi mới sinh hóa đơn).
3. **Chống trùng lịch tài nguyên:** Không cho phép trùng lịch Thầy hoặc Phòng tập giữa lớp nhóm (`class_sessions`, kể cả dạy thay) và buổi kèm 1-1 (`private_sessions`).
4. **Minh bạch tiến độ, lên đai & tài chính:**
   - Kiểm tra lên đai diễn ra ngay **cuối buổi tập** (miễn phí, không tách ngày/phòng riêng); Học viên không tự đăng ký — **Thầy đề xuất & chấm điểm → Admin phê duyệt** mới cấp đai mới vào bảng đai hợp nhất `user_belts`.
   - Hóa đơn thu đủ **1 lần** (không trả góp), tách riêng bảng `payments` để sẵn sàng tích hợp nhiều phương thức thanh toán (Tiền mặt, Chuyển khoản/VietQR, VNPay, MoMo, ZaloPay...).

## 3. Đối tượng sử dụng (Target Users — Multi-Role RBAC)
Hệ thống hỗ trợ **1 tài khoản mang nhiều vai trò** (`users` N-N `roles`), tách 3 bảng hồ sơ (`student_profiles`, `instructor_profiles`, `staff_profiles`) và dùng chung bảng đai **`user_belts`**:
- **Guest (Khách vãng lai):** Xem môn võ, thang đai, hồ sơ Thầy (đai, chứng chỉ, đánh giá), lịch lớp cố định, bảng giá và gửi yêu cầu tập thử (`trial_requests`).
- **Student (`ROLE_STUDENT`):** Ghi danh lớp/mua gói 1-1, đặt lịch kèm 1-1 với Thầy, thanh toán hóa đơn, theo dõi lịch cá nhân, điểm danh, tiến độ đai, xem thông báo đề xuất lên đai và gửi đánh giá (`reviews`).
- **Instructor (`ROLE_INSTRUCTOR`):** Khai báo lịch rảnh 1-1, duyệt/từ chối/báo bận lịch 1-1, điểm danh & nhận xét buổi học, **đề xuất học viên lên đai, chọn buổi kiểm tra cuối giờ & chấm điểm**.
- **Staff (`ROLE_STAFF`):** Tư vấn & xếp buổi học thử (`trial_requests`), ghi danh tại quầy, thu học phí & xác nhận thanh toán, xử lý chuyển lớp (`class_transfers`), bảo lưu, gán Thầy dạy thay.
- **Admin (`ROLE_ADMIN`):** Cấu hình môn võ, thang đai, phòng tập, gói học; quản lý nhân sự, chuyên môn, chứng chỉ & đai HLV; mở/đóng lớp; **phê duyệt kết quả lên đai & cấp đai mới**; duyệt hoàn tiền; xem dashboard doanh thu & vận hành.

## 4. Công nghệ sử dụng (Tech Stack)
- **Ngôn ngữ:** Java 21 (LTS) *(Lưu ý: `JAVA_HOME` trỏ JDK 21; luôn build/run bằng `.\mvnw.cmd`)*.
- **Framework:** Spring Boot 3.5.16 (Spring MVC, Spring Data JPA, Spring Security 6, OAuth2 Client, Bean Validation, Actuator).
- **View:** Thymeleaf (`thymeleaf-extras-springsecurity6`), HTML5, CSS3, JavaScript thuần.
- **Database:** MySQL 8 + Hibernate ORM (`open-in-view=false`).
- **Build tool:** Maven + Maven Wrapper (`mvnw` / `mvnw.cmd`), đóng gói `jar`.
- **Mở rộng & Tài liệu API:** `jjwt` 0.13.0 (JWT cho REST API), `springdoc-openapi-starter-webmvc-ui` 2.10.1.
- **Testing:** JUnit 5, Mockito, MockMvc, Spring Security Test, H2 in-memory (tùy chọn Testcontainers MySQL).
- **KHÔNG sử dụng:** Lombok, MapStruct, SPA framework (React/Vue/Angular).

## 5. Phạm vi dự án (In Scope — 3 Sprint / 26 bảng chuẩn 3NF)
- **Sprint 1 — Nền tảng, Danh mục & Hồ sơ chuẩn 3NF (13 bảng):**
  - Xác thực & phân quyền Multi-Role RBAC (Form Login + Spring Security 6; chuẩn bị hook OAuth2 Google).
  - Quản lý người dùng & hồ sơ (`users`, `roles`, `user_roles`, `student_profiles`, `instructor_profiles`, `staff_profiles`).
  - Danh mục môn võ (`has_belt_system`), thang đai (`belt_ranks`), chuyên môn Thầy (`instructor_specialties`), chứng chỉ Thầy (`instructor_certifications`), đai hợp nhất (`user_belts`), phòng tập (`training_rooms`), gói học phí (`tuition_packages`).
- **Sprint 2 — Lõi vận hành Lớp học, Học thử & Tài chính (9 bảng):**
  - Mở lớp cố định (`martial_classes`, `class_schedules`), tự động sinh buổi học (`class_sessions`) chống trùng lịch Thầy/Phòng, gán Thầy dạy thay.
  - Tiếp nhận & chuyển đổi yêu cầu tập thử (`trial_requests`).
  - Ghi danh 1 gói = 1 lớp (`enrollments`), bảo lưu, chuyển lớp có lưu lịch sử (`class_transfers`), điểm danh & nhận xét (`attendances`).
  - Hóa đơn thu 1 lần (`invoices`) & thanh toán đa cổng theo Strategy Pattern (`payments`).
- **Sprint 3 — Tính năng Ăn điểm CV (4 bảng + Dashboard):**
  - Đặt lịch kèm riêng 1-1 (`instructor_availabilities`, `private_sessions`): hỗ trợ gói buổi & đặt lẻ (Thầy confirm → sinh hóa đơn → thanh toán), chính sách hủy 12h & Thầy bận đột xuất.
  - Luồng Lên đai cuối buổi tập (`belt_promotions`): Thầy đề xuất → chốt buổi cuối giờ → chấm điểm → Admin duyệt & cấp đai `@Transactional` vào `user_belts`.
  - Đánh giá trung thực (`reviews`) & tính điểm rating Thầy động bằng JPQL/DTO.
  - Dashboard thống kê doanh thu, sĩ số, giờ dạy & báo cáo vận hành.

## 6. Ngoài phạm vi (Out of Scope — Phase 1)
- Không tạo tài khoản phụ huynh riêng (`ROLE_PARENT`) — chỉ lưu `guardian_name`, `guardian_phone` trên `student_profiles`.
- Không lưu thông tin liên hệ khẩn cấp (`emergency_contact_*`) trên hồ sơ học viên.
- Không hỗ trợ trả góp / thanh toán một phần (`PARTIALLY_PAID`).
- Không tổ chức kỳ thi lên đai độc lập theo ngày/phòng riêng, không có hội đồng nhiều giám khảo và không thu lệ phí thi lên đai.
- Không xây dựng e-commerce bán võ phục/dụng cụ, chấm công/tính lương nhân sự, chat realtime WebSocket, hay ứng dụng di động native.
