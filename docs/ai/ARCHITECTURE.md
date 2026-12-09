# ARCHITECTURE — Kiến trúc hệ thống

> Cập nhật lần cuối: 2026-12-04  
> Tham chiếu: `docs/ai/DECISIONS.md` (ADR-001 → ADR-013), `docs/ai/DATABASE.md`, `docs/ai/BUSINESS_RULES.md`

## 1. Mô hình tổng quan
Ứng dụng sử dụng **Layered MVC Architecture** trên nền Spring Boot 3.5.16 (Java 21):

```text
HTTP Request
  → Dual SecurityFilterChain
      ├── @Order(1): /api/v1/**  (Stateless + JWT Bearer Filter)
      └── @Order(2): /**         (Session + Form Login + OAuth2 + CSRF)
  → Controller (Spring MVC trả View Thymeleaf hoặc @RestController trả JSON)
  → Service (Business Logic, Validation nghiệp vụ, @Transactional, Strategy, Lock)
  → Repository (Spring Data JPA + JPQL/DTO Projection)
  → Database (MySQL 8 — 26 bảng chuẩn 3NF)
  → View (Thymeleaf HTML5 + CSS3 + JS thuần) hoặc JSON Response
```

**Nguyên tắc cốt lõi:**
- Tách lớp nghiêm ngặt: **Controller → Service → Repository**. Tuyệt đối không gọi Repository trực tiếp từ Controller.
- **Controller mỏng:** chỉ đọc request, validate form (`@Valid` + `BindingResult`), gọi Service, đẩy DTO/Entity vào `Model`, trả về tên View hoặc `redirect:` theo mẫu **PRG (Post-Redirect-Get)**.
- **Service chịu trách nhiệm toàn bộ nghiệp vụ:** quản lý `@Transactional`, chống trùng lịch, khóa đồng thời, chuyển đổi trạng thái hợp lệ và kiểm tra quyền sở hữu tài nguyên (ownership check).
- **`spring.jpa.open-in-view=false`:** Mọi dữ liệu cần render lên Thymeleaf phải được load đủ trong tầng Service (dùng `JOIN FETCH`, `@EntityGraph`, hoặc DTO Projection) để tuyệt đối tránh `LazyInitializationException` và N+1 query.

## 2. Cấu trúc Package (`src/main/java/com/martialartssystem/`)
```text
com.martialartssystem/
├── Application.java                 # Entry point @SpringBootApplication (bật @EnableJpaAuditing ở config)
├── controller/                      # Spring MVC Controller chia theo Khu vực Role / URL (khớp templates/)
│   ├── publicweb/                   # Guest: trang chủ, môn võ, hồ sơ thầy, lớp mở, gói học, học thử
│   ├── auth/                        # Đăng nhập, đăng ký, hồ sơ cá nhân, đổi mật khẩu
│   ├── student/                     # Khu vực Học viên (/student/**)
│   ├── instructor/                  # Khu vực Thầy/HLV (/instructor/**)
│   ├── staff/                       # Khu vực Staff/Lễ tân (/staff/**)
│   ├── admin/                       # Khu vực Quản trị (/admin/** — tách gọn: Catalog, User, Class, Promotion, Dashboard)
│   ├── payment/                     # Khởi tạo thanh toán & nhận callback cổng thanh toán
│   └── api/                         # @RestController (/api/v1/**) mở rộng về sau
├── service/                         # Tầng nghiệp vụ chia theo Cụm Domain (dùng chung giữa các Role)
│   ├── iam/                         # Auth, User, Role, Profile (+ impl/)
│   ├── catalog/                     # MartialArt, BeltRank, Instructor, TrainingRoom (+ impl/)
│   ├── training/                    # MartialClass, Schedule, Session, Attendance, ClassTransfer, ScheduleConflict (+ impl/)
│   ├── booking/                     # InstructorAvailability, PrivateSession (+ impl/)
│   ├── finance/                     # TuitionPackage, Enrollment, Invoice, Payment (+ impl/)
│   ├── progression/                 # UserBelt, BeltPromotion, Review, TrialRequest (+ impl/)
│   └── payment/                     # PaymentGatewayStrategy, PaymentGatewayFactory & các cổng (Cash, VietQR, VNPay, MoMo...)
├── repository/                      # Spring Data JPA Repository chia đối xứng theo cụm với model/
│   ├── iam/                         # User, Role, UserRole, StudentProfile, InstructorProfile, StaffProfile
│   ├── catalog/                     # MartialArt, BeltRank, InstructorSpecialty, InstructorCertification, TrainingRoom
│   ├── training/                    # MartialClass, ClassSchedule, ClassSession, Attendance, ClassTransfer (Sprint 2)
│   ├── booking/                     # InstructorAvailability, PrivateSession (Sprint 3)
│   ├── finance/                     # TuitionPackage, Enrollment, Invoice, Payment
│   └── progression/                 # UserBelt, BeltPromotion, Review, TrialRequest
├── model/                           # 26 JPA Entity chia theo cụm nghiệp vụ (viết tay — KHÔNG Lombok)
│   ├── common/                      # BaseAuditableEntity (@MappedSuperclass)
│   ├── iam/                         # User, Role, UserRole, UserRoleId, StudentProfile, InstructorProfile, StaffProfile
│   ├── catalog/                     # MartialArt, BeltRank, InstructorSpecialty, InstructorCertification, TrainingRoom
│   ├── training/                    # MartialClass, ClassSchedule, ClassSession, Attendance, ClassTransfer (Sprint 2)
│   ├── booking/                     # InstructorAvailability, PrivateSession (Sprint 3)
│   ├── finance/                     # TuitionPackage, Enrollment, Invoice, Payment
│   └── progression/                 # UserBelt, BeltPromotion, Review, TrialRequest
├── enums/                           # Toàn bộ Enum domain (tách ngang hàng model/)
├── dto/                             # Java record chia theo cụm (auth/, iam/, catalog/, training/, booking/, finance/, progression/, common/)
├── config/                          # JpaAuditingConfig, WebMvcConfig, OpenApiConfig, DataInitializer (dev seed)
├── security/                        # SecurityConfig (Dual FilterChain), CustomUserDetails, CustomUserDetailsService, OAuth2 handler, JWT provider/filter
├── exception/                       # ResourceNotFoundException, BusinessRuleException, ScheduleConflictException, GlobalExceptionHandler
├── validator/                       # Custom Bean Validation annotation/validator (vd: ValidTimeRange, ValidPhone)
├── constant/                        # RoleConstants, AppConstants, ValidationMessages
└── util/                            # CodeGeneratorUtil (HV/HLV/NV/INV/CERT), DateTimeUtil
```

## 3. Cấu trúc View Thymeleaf (`src/main/resources/templates/`)
```text
templates/
├── layout/
│   ├── public-layout.html           # Layout trang công khai (Guest / Landing)
│   └── dashboard-layout.html        # Layout trang nội bộ (Sidebar phân nhánh theo sec:authorize)
├── fragments/                       # navbar, sidebar, footer, alerts, pagination, belt-badge
├── public/                          # Trang chủ, danh sách/chi tiết môn võ, hồ sơ thầy, lịch lớp, form học thử
├── auth/                            # login, register, profile
├── student/                         # dashboard, enrollments, schedule, private-sessions, invoices, belts, reviews
├── instructor/                      # dashboard, availabilities, sessions, attendance, private-sessions, promotions
├── staff/                           # dashboard, trial-requests, enrollments, transfer-form, invoices
├── admin/                           # dashboard, users, martial-arts, belt-ranks, rooms, packages, classes, promotions, reviews
└── error/                           # 403.html, 404.html, 500.html
```

## 4. Chiến lược Data Binding & Bảo mật Form (ADR-006)
- Tham số đơn giản: `@RequestParam` / `@PathVariable`.
- Form nhiều trường: dùng **Form DTO (Java `record` hoặc class riêng)** hoặc `@ModelAttribute` Entity kết hợp `@InitBinder` + `setAllowedFields(...)` để chặn tuyệt đối mass assignment trên các trường nhạy cảm (`id`, `roles`, `status`, `price`, `totalAmount`, `approvedByAdmin`, `version`).
- Luôn kiểm tra `@Valid` + `BindingResult` trước khi gọi Service; khi lỗi validation trả về đúng View kèm giữ lại dữ liệu đã nhập.
- Khi cập nhật: Service load Entity từ DB bằng `findById(...)`, kiểm tra quyền & trạng thái hiện tại, rồi sao chép tường minh từng trường được phép sửa.

## 5. Thiết kế các cơ chế kỹ thuật trọng tâm

### 5.1. Chiến lược Thanh toán Đa cổng (`PaymentGatewayStrategy` — ADR-012)
```text
PaymentService
  └── PaymentGatewayFactory (Map<PaymentMethod, PaymentGatewayStrategy>)
        ├── CashPaymentStrategy          (Staff xác nhận trực tiếp tại quầy -> SUCCESS)
        ├── BankTransferPaymentStrategy  (VietQR / chuyển khoản -> Staff đối soát xác nhận -> SUCCESS)
        ├── VnpayPaymentStrategy         (Sinh URL redirect -> nhận IPN/Return callback -> verify checksum -> SUCCESS/FAILED)
        └── MomoPaymentStrategy          (Tương tự — dễ cắm thêm mà không sửa PaymentService)
```
- Mỗi khi 1 `Payment` chuyển `SUCCESS` trong `@Transactional`:
  1. Kiểm tra `invoice.status == UNPAID` (đảm bảo chỉ thu đủ 1 lần, idempotent khi cổng gọi callback lặp).
  2. Cập nhật `invoice.status = PAID`.
  3. Kích hoạt đối tượng nguồn:
     - Nếu `invoice.enrollment != null` → kích hoạt `enrollment.status = ACTIVE` (và khởi tạo Đai trắng trên `user_belts` nếu môn có `has_belt_system = TRUE` và user chưa có đai môn đó).
     - Nếu `invoice.privateSession != null` → chuyển `privateSession.status = CONFIRMED`.

### 5.2. Kiểm tra Chống trùng lịch (`ScheduleConflictService` — BR-002)
- Hai khoảng thời gian `[start1, end1)` và `[start2, end2)` trên cùng 1 ngày bị coi là **trùng** khi: `start1 < end2 AND start2 < end1`.
- Trước khi tạo/sửa `class_sessions` (hoặc gán dạy thay) và trước khi Thầy xác nhận `private_sessions` (`AWAITING_PAYMENT` / `CONFIRMED`), service luôn kiểm tra chéo cả **Thầy** và **Phòng tập** trên 2 bảng:
  1. `class_sessions` có `status = SCHEDULED`
  2. `private_sessions` có `status IN ('AWAITING_PAYMENT', 'CONFIRMED')`
- Kiểm tra lên đai (`belt_promotions`) diễn ra cuối buổi tập có sẵn nên không tạo thêm khung giờ xung đột.

### 5.3. Xử lý Đồng thời & Tính Nguyên tử (`@Version`, Pessimistic Lock, `@Transactional`)
- **Chống vượt sĩ số lớp (`martial_classes`):** Vì bỏ cột cache `current_students` theo 3NF, khi ghi danh hoặc chuyển lớp vào `targetClass`, sử dụng `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên dòng `martial_classes` (kết hợp `@Version`) trước khi đếm `countByMartialClassIdAndStatus(classId, ACTIVE)` và tạo/chuyển `Enrollment`.
- **Chống đặt trùng slot 1-1:** Dùng `@Version` trên `private_sessions` kết hợp khóa kiểm tra theo `(instructor_profile_id, session_date)` trong `@Transactional`.
- **Thăng đai nguyên tử (`BR-010`):** Khi Admin duyệt `belt_promotions` → `APPROVED`, trong 1 `@Transactional`: đánh dấu bản ghi `user_belts` hiện tại (`is_current = true`) của `user` ở cùng `martial_art` thành `is_current = false` → chèn bản ghi `user_belts` mới (`is_current = true`) + sinh `certificate_code`.

### 5.4. Chiến lược Truy vấn cho các chỉ số 3NF (Không lưu cache)
- Sĩ số hiện tại của lớp: `EnrollmentRepository.countByMartialClassIdAndStatus(classId, EnrollmentStatus.ACTIVE)` hoặc `GROUP BY` trả về DTO danh sách lớp.
- Rating trung bình & số đánh giá của Thầy: JPQL tính `AVG(r.rating)` và `COUNT(r.id)` trên `reviews` (`is_visible = true`) JOIN `martial_classes` / `private_sessions` theo `instructor_profile_id`.
- Điểm tổng kiểm tra lên đai: tính trong method domain/DTO từ `techniqueScore`, `sparringScore`, `theoryScore`.
