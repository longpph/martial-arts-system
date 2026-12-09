# DATABASE — Thiết kế Cơ sở dữ liệu (v2.0 — Chuẩn 1NF / 2NF / 3NF)

> Cập nhật lần cuối: 2026-12-09  
> Trạng thái: **Đã chốt (27 bảng / 6 cụm nghiệp vụ — Chuẩn 1NF, 2NF, 3NF)**  
> Tham chiếu trực quan: `plan/martial_arts_system_design.html`

## 1. Thông tin hệ quản trị CSDL
- **DBMS:** MySQL 8.x (`ENGINE=InnoDB`)
- **Database Dev:** `martial_arts_system_dev`
- **Charset / Collation chuẩn:** `utf8mb4` / `utf8mb4_unicode_ci`
- **Múi giờ:** `Asia/Ho_Chi_Minh` (`+07:00`) — đồng bộ JDBC URL, Hibernate và Jackson.
- **Kiểu thời gian:** `DATETIME(6)` cho `LocalDateTime`, `DATE` cho `LocalDate`, `TIME` cho `LocalTime`.
- **Tiền tệ / Điểm số:** `DECIMAL(12,2)` cho số tiền (`BigDecimal`); `DECIMAL(4,2)` cho điểm thi (`BigDecimal`).

## 2. Quy ước đặt tên & Nguyên tắc chuẩn hóa
- **Tên bảng:** `snake_case`, số nhiều (`martial_classes`, `user_belts`, `belt_promotions`...).
- **Tên cột:** `snake_case` (`created_at`, `updated_at`, `is_active`, `has_belt_system`...).
- **Khóa chính:** `id` (`BIGINT AUTO_INCREMENT`), trừ bảng liên kết thuần `user_roles` dùng khóa chính tổng hợp `(user_id, role_id)`.
- **Khóa ngoại:** `<ten_bang_so_it>_id` (`user_id`, `belt_rank_id`, `martial_class_id`...).
- **Tên constraint:** `pk_*`, `fk_*`, `uk_*`, `idx_*`, `chk_*`.
- **Nguyên tắc chuẩn hóa đã chốt (ADR-008):**
  - **1NF:** Không lưu nhiều giá trị trong 1 cột TEXT (tách `instructor_certifications`; tách nhiều đai vào `user_belts`).
  - **2NF:** Không phụ thuộc bộ phận trên bảng khóa tổng hợp (`user_roles`).
  - **3NF:** Không lưu cột phụ thuộc bắc cầu (`martial_art_id` trên `user_belts`/`belt_promotions`; `instructor_profile_id` trên `reviews`) và không lưu cột dẫn xuất tính được (`current_students`, `average_rating`, `total_reviews`, `total_score`). Không dùng polymorphic FK trên `invoices` (dùng FK thật `enrollment_id` / `private_session_id`).
  - **Historical Snapshot có chủ đích:** Giữ `invoices.subtotal_amount`, `invoices.total_amount`, `enrollments.total_sessions` để bảo toàn dữ liệu kế toán/hợp đồng khi danh mục gói học thay đổi sau này.

---

## 3. Danh sách 26 bảng & Ánh xạ JPA Entity

### Cụm 1: Quản lý Người dùng & Phân quyền (IAM — 6 bảng)

#### 1. `users` → Entity `User`
| Cột | Kiểu MySQL | Ràng buộc | Ghi chú |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PK, AUTO_INCREMENT` | |
| `email` | `VARCHAR(150)` | `NOT NULL, UK` | `uk_users_email` |
| `password_hash` | `VARCHAR(255)` | `NULL` | BCrypt (`NULL` nếu chỉ login OAuth2) |
| `full_name` | `VARCHAR(120)` | `NOT NULL` | |
| `phone` | `VARCHAR(20)` | `NULL, IDX` | `idx_users_phone` |
| `avatar_url` | `VARCHAR(500)` | `NULL` | |
| `date_of_birth` | `DATE` | `NULL` | |
| `gender` | `VARCHAR(20)` | `NULL` | Enum `Gender`: `MALE`, `FEMALE`, `OTHER` |
| `address` | `VARCHAR(255)` | `NULL` | |
| `auth_provider` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'LOCAL'` | Enum `AuthProvider`: `LOCAL`, `GOOGLE` |
| `provider_id` | `VARCHAR(150)` | `NULL` | Subject ID từ OAuth2 |
| `status` | `VARCHAR(20)` | `NOT NULL, DEFAULT 'ACTIVE'` | Enum `UserStatus`: `ACTIVE`, `LOCKED` (`INACTIVE` cũ được `LegacyUserStatusMigration` tự chuyển sang `LOCKED`) |
| `created_at` / `updated_at` | `DATETIME(6)` | `NOT NULL` | JPA Auditing |

#### 2. `roles` → Entity `Role`
- `id` (`BIGINT PK AUTO_INCREMENT`), `code` (`VARCHAR(50) NOT NULL UK` — Enum `RoleCode`: `ROLE_ADMIN`, `ROLE_STAFF`, `ROLE_INSTRUCTOR`, `ROLE_STUDENT`), `name` (`VARCHAR(100) NOT NULL`), `description` (`VARCHAR(255) NULL`).

#### 3. `user_roles` → Entity `UserRole` *(hoặc `@EmbeddedId UserRoleId`)*
- `user_id` (`BIGINT NOT NULL, FK -> users.id`), `role_id` (`BIGINT NOT NULL, FK -> roles.id`), `assigned_at` (`DATETIME(6) NOT NULL`).
- **PK:** `pk_user_roles (user_id, role_id)`.

#### 4. `student_profiles` → Entity `StudentProfile`
- `id` (`BIGINT PK`), `user_id` (`BIGINT NOT NULL UK, FK -> users.id`), `student_code` (`VARCHAR(30) NOT NULL UK` — VD: `HV20260001`), `height_cm` (`DECIMAL(5,2) NULL`), `weight_kg` (`DECIMAL(5,2) NULL`), `medical_notes` (`TEXT NULL`), `guardian_name` (`VARCHAR(120) NULL`), `guardian_phone` (`VARCHAR(20) NULL`), `joined_date` (`DATE NOT NULL`).
- *(Đã bỏ `emergency_contact_name` và `emergency_contact_phone` theo yêu cầu đã chốt).*

#### 5. `instructor_profiles` → Entity `InstructorProfile`
- `id` (`BIGINT PK`), `user_id` (`BIGINT NOT NULL UK, FK -> users.id`), `instructor_code` (`VARCHAR(30) NOT NULL UK` — VD: `HLV001`), `bio` (`TEXT NULL`), `portrait_url` (`VARCHAR(500) NULL` — ảnh chân dung công khai HLV do Admin quản lý, tách biệt với `users.avatar_url` cá nhân), `years_of_experience` (`INT NOT NULL DEFAULT 0`), `private_hourly_rate` (`DECIMAL(12,2) NULL`), `is_accepting_private` (`BOOLEAN NOT NULL DEFAULT TRUE`).
- *(Không chứa `certifications TEXT`, `average_rating`, `total_reviews` để giữ 1NF/3NF).*

#### 6. `staff_profiles` → Entity `StaffProfile`
- `id` (`BIGINT PK`), `user_id` (`BIGINT NOT NULL UK, FK -> users.id`), `staff_code` (`VARCHAR(30) NOT NULL UK` — VD: `NV001`), `position` (`VARCHAR(50) NOT NULL` — Enum `StaffPosition`: `RECEPTIONIST`, `CONSULTANT`, `OPERATION_STAFF`), `hire_date` (`DATE NOT NULL`), `work_shift` (`VARCHAR(50) NULL`).

---

### Cụm 2: Danh mục Võ thuật, Đai, Chứng chỉ & Phòng tập (5 bảng)

#### 7. `martial_arts` → Entity `MartialArt`
- `id` (`BIGINT PK`), `code` (`VARCHAR(30) NOT NULL UK` — VD: `TKD`, `VVN`, `BOXING`, `MMA`, `SANDA`), `name` (`VARCHAR(100) NOT NULL UK`), `has_belt_system` (`BOOLEAN NOT NULL DEFAULT TRUE`), `description` (`TEXT NULL`), `image_url` (`VARCHAR(500) NULL`), `is_active` (`BOOLEAN NOT NULL DEFAULT TRUE`), `created_at`, `updated_at`.

#### 8. `belt_ranks` → Entity `BeltRank` *(Chỉ áp dụng khi `martial_art.has_belt_system = TRUE`)*
- `id` (`BIGINT PK`), `martial_art_id` (`BIGINT NOT NULL, FK -> martial_arts.id`), `name` (`VARCHAR(100) NOT NULL`), `color_hex` (`VARCHAR(20) NULL`), `level_order` (`INT NOT NULL`), `min_sessions_required` (`INT NOT NULL DEFAULT 0`), `min_months_required` (`INT NOT NULL DEFAULT 0`), `description` (`VARCHAR(500) NULL`).
- **UK:** `uk_belt_ranks_art_level (martial_art_id, level_order)`.

#### 9. `instructor_specialties` → Entity `InstructorSpecialty`
- `id` (`BIGINT PK`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `martial_art_id` (`BIGINT NOT NULL, FK -> martial_arts.id`), `can_teach_group` (`BOOLEAN NOT NULL DEFAULT TRUE`), `can_teach_private` (`BOOLEAN NOT NULL DEFAULT TRUE`), `qualification_note` (`VARCHAR(255) NULL`).
- **UK:** `uk_instructor_specialty (instructor_profile_id, martial_art_id)`.

#### 10. `instructor_certifications` → Entity `InstructorCertification` *(Chuẩn 1NF)*
- `id` (`BIGINT PK`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `martial_art_id` (`BIGINT NULL, FK -> martial_arts.id`), `title` (`VARCHAR(200) NOT NULL`), `issuing_organization` (`VARCHAR(150) NOT NULL`), `certificate_code` (`VARCHAR(80) NULL`), `issued_date` (`DATE NULL`), `expiry_date` (`DATE NULL`), `file_url` (`VARCHAR(500) NULL`), `created_at` (`DATETIME(6) NOT NULL`).

#### 11. `training_rooms` → Entity `TrainingRoom`
- `id` (`BIGINT PK`), `code` (`VARCHAR(30) NOT NULL UK`), `name` (`VARCHAR(100) NOT NULL`), `room_type` (`VARCHAR(30) NOT NULL` — Enum `RoomType`: `TATAMI`, `BOXING_RING`, `MULTIPURPOSE`, `PRIVATE_ZONE`), `max_capacity` (`INT NOT NULL`), `equipment_notes` (`VARCHAR(500) NULL`), `status` (`VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'` — Enum `RoomStatus`: `ACTIVE`, `MAINTENANCE`, `INACTIVE`).

---

### Cụm 3: Lớp học, Thời khóa biểu, Điểm danh & Chuyển lớp (5 bảng)

#### 12. `martial_classes` → Entity `MartialClass`
- `id` (`BIGINT PK`), `class_code` (`VARCHAR(30) NOT NULL UK`), `name` (`VARCHAR(150) NOT NULL`), `martial_art_id` (`BIGINT NOT NULL, FK -> martial_arts.id`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `room_id` (`BIGINT NOT NULL, FK -> training_rooms.id`), `skill_level` (`VARCHAR(20) NOT NULL DEFAULT 'ALL_LEVELS'` — Enum `SkillLevel`: `ALL_LEVELS`, `BEGINNER`, `INTERMEDIATE`, `ADVANCED`), `min_belt_rank_id` (`BIGINT NULL, FK -> belt_ranks.id`), `max_belt_rank_id` (`BIGINT NULL, FK -> belt_ranks.id`), `max_students` (`INT NOT NULL`), `start_date` (`DATE NOT NULL`), `end_date` (`DATE NULL`), `status` (`VARCHAR(20) NOT NULL DEFAULT 'DRAFT'` — Enum `MartialClassStatus`: `DRAFT`, `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `description` (`TEXT NULL`), `version` (`BIGINT NOT NULL DEFAULT 0` — `@Version`), `created_at`, `updated_at`.
- *(Không có cột `current_students`; tính động qua `EnrollmentRepository`).*

#### 13. `class_schedules` → Entity `ClassSchedule`
- `id` (`BIGINT PK`), `martial_class_id` (`BIGINT NOT NULL, FK -> martial_classes.id`), `day_of_week` (`TINYINT NOT NULL` — `1=Thứ 2 .. 7=Chủ Nhật`), `start_time` (`TIME NOT NULL`), `end_time` (`TIME NOT NULL`), `room_id` (`BIGINT NULL, FK -> training_rooms.id`).

#### 14. `class_sessions` → Entity `ClassSession`
- `id` (`BIGINT PK`), `martial_class_id` (`BIGINT NOT NULL, FK -> martial_classes.id`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `room_id` (`BIGINT NOT NULL, FK -> training_rooms.id`), `session_date` (`DATE NOT NULL`), `start_time` (`TIME NOT NULL`), `end_time` (`TIME NOT NULL`), `topic` (`VARCHAR(200) NULL`), `status` (`VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'` — Enum `ClassSessionStatus`: `SCHEDULED`, `COMPLETED`, `CANCELLED`), `notes` (`VARCHAR(500) NULL`).

#### 15. `attendances` → Entity `Attendance`
- `id` (`BIGINT PK`), `class_session_id` (`BIGINT NOT NULL, FK -> class_sessions.id`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `status` (`VARCHAR(25) NOT NULL` — Enum `AttendanceStatus`: `PRESENT`, `LATE`, `ABSENT_EXCUSED`, `ABSENT_UNEXCUSED`), `check_in_time` (`DATETIME(6) NULL`), `instructor_note` (`VARCHAR(500) NULL`), `marked_by_user_id` (`BIGINT NOT NULL, FK -> users.id`).
- **UK:** `uk_attendance_session_student (class_session_id, student_profile_id)`.

#### 16. `class_transfers` → Entity `ClassTransfer`
- `id` (`BIGINT PK`), `enrollment_id` (`BIGINT NOT NULL, FK -> enrollments.id`), `from_class_id` (`BIGINT NOT NULL, FK -> martial_classes.id`), `to_class_id` (`BIGINT NOT NULL, FK -> martial_classes.id`), `reason` (`VARCHAR(300) NULL`), `transferred_by_user_id` (`BIGINT NOT NULL, FK -> users.id`), `transferred_at` (`DATETIME(6) NOT NULL`).

---

### Cụm 4: Kết nối Học viên – Thầy 1-1 (2 bảng)

#### 17. `instructor_availabilities` → Entity `InstructorAvailability`
- `id` (`BIGINT PK`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `is_recurring` (`BOOLEAN NOT NULL DEFAULT TRUE`), `day_of_week` (`TINYINT NULL`), `specific_date` (`DATE NULL`), `start_time` (`TIME NOT NULL`), `end_time` (`TIME NOT NULL`), `is_active` (`BOOLEAN NOT NULL DEFAULT TRUE`).

#### 18. `private_sessions` → Entity `PrivateSession`
- `id` (`BIGINT PK`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `instructor_profile_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `martial_art_id` (`BIGINT NOT NULL, FK -> martial_arts.id`), `enrollment_id` (`BIGINT NULL, FK -> enrollments.id`), `room_id` (`BIGINT NULL, FK -> training_rooms.id`), `session_date` (`DATE NOT NULL`), `start_time` (`TIME NOT NULL`), `end_time` (`TIME NOT NULL`), `goal_note` (`VARCHAR(500) NULL`), `status` (`VARCHAR(30) NOT NULL DEFAULT 'PENDING'` — Enum `PrivateSessionStatus`: `PENDING`, `AWAITING_PAYMENT`, `CONFIRMED`, `REJECTED`, `COMPLETED`, `CANCELLED_BY_STUDENT`, `CANCELLED_BY_INSTRUCTOR`, `NO_SHOW`), `cancel_reason` (`VARCHAR(300) NULL`), `instructor_feedback` (`TEXT NULL`), `version` (`BIGINT NOT NULL DEFAULT 0` — `@Version`), `created_at`, `updated_at`.

---

### Cụm 5: Gói học, Ghi danh & Tài chính (5 bảng)

#### 19. `tuition_packages` → Entity `TuitionPackage`
- `id` (`BIGINT PK`), `code` (`VARCHAR(30) NOT NULL UK`), `name` (`VARCHAR(150) NOT NULL`), `martial_art_id` (`BIGINT NULL, FK -> martial_arts.id`), `package_type` (`VARCHAR(30) NOT NULL` — Enum `PackageType`: `GROUP_MONTHLY`, `GROUP_COURSE`, `PRIVATE_1ON1`), `duration_days` (`INT NULL`), `total_sessions` (`INT NULL`), `price` (`DECIMAL(12,2) NOT NULL`), `description` (`TEXT NULL`), `is_active` (`BOOLEAN NOT NULL DEFAULT TRUE`).

#### 20. `enrollments` → Entity `Enrollment`
- `id` (`BIGINT PK`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `tuition_package_id` (`BIGINT NOT NULL, FK -> tuition_packages.id`), `martial_class_id` (`BIGINT NULL, FK -> martial_classes.id`), `preferred_instructor_id` (`BIGINT NULL, FK -> instructor_profiles.id`), `start_date` (`DATE NOT NULL`), `end_date` (`DATE NOT NULL`), `total_sessions` (`INT NULL`), `remaining_sessions` (`INT NULL`), `status` (`VARCHAR(25) NOT NULL` — Enum `EnrollmentStatus`: `PENDING_PAYMENT`, `ACTIVE`, `PAUSED`, `EXPIRED`, `COMPLETED`, `CANCELLED`), `pause_start_date` (`DATE NULL`), `pause_end_date` (`DATE NULL`), `pause_count` (`INT NOT NULL DEFAULT 0`), `created_by_user_id` (`BIGINT NOT NULL, FK -> users.id`), `created_at`, `updated_at`.

#### 21. `invoices` → Entity `Invoice`
- `id` (`BIGINT PK`), `invoice_code` (`VARCHAR(40) NOT NULL UK` — VD: `INV-202612-0001`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `enrollment_id` (`BIGINT NULL, FK -> enrollments.id`), `private_session_id` (`BIGINT NULL, UK, FK -> private_sessions.id`), `subtotal_amount` (`DECIMAL(12,2) NOT NULL`), `discount_amount` (`DECIMAL(12,2) NOT NULL DEFAULT 0.00`), `total_amount` (`DECIMAL(12,2) NOT NULL`), `status` (`VARCHAR(25) NOT NULL DEFAULT 'UNPAID'` — Enum `InvoiceStatus`: `UNPAID`, `PAID`, `REFUNDED`, `CANCELLED`), `due_date` (`DATETIME(6) NOT NULL`), `issued_by_user_id` (`BIGINT NULL, FK -> users.id`), `notes` (`VARCHAR(500) NULL`), `created_at`, `updated_at`.

#### 22. `payments` → Entity `Payment`
- `id` (`BIGINT PK`), `invoice_id` (`BIGINT NOT NULL, FK -> invoices.id`), `amount` (`DECIMAL(12,2) NOT NULL`), `payment_method` (`VARCHAR(30) NOT NULL` — Enum `PaymentMethod`: `CASH`, `BANK_TRANSFER`), `transaction_ref` (`VARCHAR(100) NULL, IDX`), `proof_image_url` (`VARCHAR(500) NULL` — ảnh biên lai chuyển khoản lưu tại `uploads/payment-proofs/`), `paid_at` (`DATETIME(6) NULL`), `received_by_user_id` (`BIGINT NULL, FK -> users.id`), `status` (`VARCHAR(20) NOT NULL` — Enum `PaymentStatus`: `PENDING`, `SUCCESS`, `FAILED`, `REFUNDED`), `note` (`VARCHAR(300) NULL`), `created_at` (`DATETIME(6) NOT NULL`).

#### 27. `refund_requests` → Entity `RefundRequest` *(Luồng hoàn tiền 2 cấp — Chuẩn 3NF)*
- `id` (`BIGINT PK`), `request_code` (`VARCHAR(40) NOT NULL UK` — VD: `REF-202612-0001`), `invoice_id` (`BIGINT NOT NULL, FK -> invoices.id`), `requested_by_user_id` (`BIGINT NOT NULL, FK -> users.id`), `refund_method` (`VARCHAR(30) NOT NULL` — Enum `PaymentMethod`: `CASH`, `BANK_TRANSFER`), `bank_account_info` (`VARCHAR(255) NULL`), `reason` (`VARCHAR(500) NOT NULL`), `refund_amount` (`DECIMAL(12,2) NOT NULL` — Historical Snapshot theo công thức hoàn tiền tại thời điểm lập/duyệt), `status` (`VARCHAR(20) NOT NULL DEFAULT 'PENDING'` — Enum `RefundRequestStatus`: `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`), `reviewed_by_user_id` (`BIGINT NULL, FK -> users.id`), `reviewed_at` (`DATETIME(6) NULL`), `review_note` (`VARCHAR(500) NULL`), `created_at`, `updated_at`.

---

### Cụm 6: Tiến độ Đai, Lên đai, Đánh giá & Học thử (4 bảng)

#### 23. `user_belts` → Entity `UserBelt` *(Hợp nhất đai Học viên & Thầy/HLV — Chuẩn 3NF)*
- `id` (`BIGINT PK`), `user_id` (`BIGINT NOT NULL, FK -> users.id`), `belt_rank_id` (`BIGINT NOT NULL, FK -> belt_ranks.id`), `achieved_date` (`DATE NOT NULL`), `certificate_code` (`VARCHAR(50) NULL UK`), `belt_promotion_id` (`BIGINT NULL UK, FK -> belt_promotions.id`), `is_current` (`BOOLEAN NOT NULL DEFAULT TRUE`), `notes` (`VARCHAR(300) NULL`), `created_at` (`DATETIME(6) NOT NULL`).

#### 24. `belt_promotions` → Entity `BeltPromotion` *(Chuẩn 3NF)*
- `id` (`BIGINT PK`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `current_belt_rank_id` (`BIGINT NOT NULL, FK -> belt_ranks.id`), `target_belt_rank_id` (`BIGINT NOT NULL, FK -> belt_ranks.id`), `class_session_id` (`BIGINT NULL, FK -> class_sessions.id`), `private_session_id` (`BIGINT NULL, FK -> private_sessions.id`), `nominated_by_instructor_id` (`BIGINT NOT NULL, FK -> instructor_profiles.id`), `status` (`VARCHAR(25) NOT NULL DEFAULT 'NOMINATED'` — Enum `BeltPromotionStatus`: `NOMINATED`, `SCHEDULED`, `PENDING_APPROVAL`, `APPROVED`, `FAILED`, `REJECTED`, `CANCELLED`), `technique_score` (`DECIMAL(4,2) NULL`), `sparring_score` (`DECIMAL(4,2) NULL`), `theory_score` (`DECIMAL(4,2) NULL`), `examiner_comment` (`TEXT NULL`), `approved_by_admin_id` (`BIGINT NULL, FK -> users.id`), `approved_at` (`DATETIME(6) NULL`), `admin_note` (`VARCHAR(300) NULL`), `created_at`, `updated_at`.

#### 25. `reviews` → Entity `Review` *(Chuẩn 3NF)*
- `id` (`BIGINT PK`), `student_profile_id` (`BIGINT NOT NULL, FK -> student_profiles.id`), `martial_class_id` (`BIGINT NULL, FK -> martial_classes.id`), `private_session_id` (`BIGINT NULL UK, FK -> private_sessions.id`), `rating` (`TINYINT NOT NULL`), `comment` (`TEXT NULL`), `is_visible` (`BOOLEAN NOT NULL DEFAULT TRUE`), `created_at` (`DATETIME(6) NOT NULL`).

#### 26. `trial_requests` → Entity `TrialRequest`
- `id` (`BIGINT PK`), `full_name` (`VARCHAR(120) NOT NULL`), `phone` (`VARCHAR(20) NOT NULL`), `email` (`VARCHAR(150) NULL`), `martial_art_id` (`BIGINT NOT NULL, FK -> martial_arts.id`), `scheduled_session_id` (`BIGINT NULL, FK -> class_sessions.id`), `preferred_schedule_note` (`VARCHAR(300) NULL`), `status` (`VARCHAR(20) NOT NULL DEFAULT 'NEW'` — Enum `TrialRequestStatus`: `NEW`, `CONTACTED`, `SCHEDULED`, `CONVERTED`, `CANCELLED`), `assigned_staff_id` (`BIGINT NULL, FK -> staff_profiles.id`), `note` (`VARCHAR(500) NULL`), `created_at`, `updated_at`.

---

## 4. Chiến lược Quan hệ JPA, Fetch & Cascade
- **Fetch mặc định:** Luôn cấu hình `fetch = FetchType.LAZY` trên **mọi `@ManyToOne` và `@OneToOne`** (kể cả quan hệ 1-1 profile). Không dùng `FetchType.EAGER` để tránh kéo đồ thị entity không kiểm soát.
- **Load dữ liệu cho View (`open-in-view=false`):** Dùng `JOIN FETCH`, `@EntityGraph`, hoặc DTO Projection ở Repository.
- **Cascade:**
  - **Không** dùng `CascadeType.REMOVE` hay `orphanRemoval = true` trên dữ liệu lịch sử/tài chính (`invoices`, `payments`, `enrollments`, `class_transfers`, `attendances`, `user_belts`, `belt_promotions`).
  - Có thể dùng `CascadeType.PERSIST` / `MERGE` cục bộ cho `class_schedules` thuộc `martial_classes` hoặc `instructor_certifications` khi thao tác trực tiếp.
- **`equals` / `hashCode` trên Entity (ADR-005):** Không dùng tất cả field và tuyệt đối không chạm vào association `LAZY`. So sánh theo `id != null && Objects.equals(id, other.id)` hoặc business key bất biến (natural key), trả về `getClass().hashCode()` ổn định cho Hibernate proxy.

## 5. Ràng buộc & Chỉ mục trọng yếu (Constraints & Indexes)
- **Unique Constraints (`uk_*`):**
  - `uk_users_email` (`users.email`)
  - `uk_roles_code` (`roles.code`)
  - `uk_student_profiles_user`, `uk_student_profiles_code`
  - `uk_instructor_profiles_user`, `uk_instructor_profiles_code`
  - `uk_staff_profiles_user`, `uk_staff_profiles_code`
  - `uk_martial_arts_code`, `uk_martial_arts_name`
  - `uk_belt_ranks_art_level` (`belt_ranks (martial_art_id, level_order)`)
  - `uk_instructor_specialty` (`instructor_specialties (instructor_profile_id, martial_art_id)`)
  - `uk_martial_classes_code` (`martial_classes.class_code`)
  - `uk_attendance_session_student` (`attendances (class_session_id, student_profile_id)`)
  - `uk_tuition_packages_code` (`tuition_packages.code`)
  - `uk_invoices_code`, `uk_invoices_private_session` (`invoices.private_session_id`)
  - `uk_refund_requests_code` (`refund_requests.request_code`)
  - `uk_user_belts_cert_code`, `uk_user_belts_promotion`
  - `uk_reviews_private_session` (`reviews.private_session_id`)
- **Composite Indexes tối ưu truy vấn (`idx_*`):**
  - `idx_class_sessions_instructor_date` (`class_sessions (instructor_profile_id, session_date, start_time, end_time)`)
  - `idx_class_sessions_room_date` (`class_sessions (room_id, session_date, start_time, end_time)`)
  - `idx_private_sessions_instructor_date` (`private_sessions (instructor_profile_id, session_date, start_time, end_time)`)
  - `idx_private_sessions_room_date` (`private_sessions (room_id, session_date, start_time, end_time)`)
  - `idx_enrollments_class_status` (`enrollments (martial_class_id, status)`) — tối ưu đếm sĩ số 3NF
  - `idx_invoices_student_status` (`invoices (student_profile_id, status)`)
  - `idx_payments_transaction_ref` (`payments (transaction_ref)`)
  - `idx_refund_requests_invoice_status` (`refund_requests (invoice_id, status)`), `idx_refund_requests_status_created` (`refund_requests (status, created_at)`)
  - `idx_user_belts_current` (`user_belts (user_id, is_current)`)
  - `idx_belt_promotions_status` (`belt_promotions (status, student_profile_id)`)
- **Ràng buộc XOR (kiểm tra ở tầng Service + Check Constraint MySQL 8 nếu bật):**
  - `invoices`: `(enrollment_id IS NOT NULL) XOR (private_session_id IS NOT NULL)`
  - `reviews`: `(martial_class_id IS NOT NULL) XOR (private_session_id IS NOT NULL)`
  - `belt_promotions`: tối đa 1 trong `class_session_id`, `private_session_id` khác `NULL` (và bắt buộc đúng 1 cột khác `NULL` khi `status = SCHEDULED`).

## 6. Migration & Dữ liệu khởi tạo (Seed Data cho môi trường `dev`)
- **Tạo database MySQL local:**
  ```sql
  CREATE DATABASE IF NOT EXISTS martial_arts_system_dev
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
  ```
- **Chiến lược khởi tạo:** Dev dùng `spring.jpa.hibernate.ddl-auto=update` kèm `DataInitializer` (`@Profile("dev")`, idempotent — kiểm tra tồn tại trước khi insert). Prod dùng `ddl-auto=validate` (có thể bổ sung Flyway khi chuẩn bị deploy thật).
- **Seed Data mặc định (`dev`):**
  - **4 Roles:** `ROLE_ADMIN`, `ROLE_STAFF`, `ROLE_INSTRUCTOR`, `ROLE_STUDENT`.
  - **Tài khoản mẫu (BCrypt):** 1 Admin (kiêm `ROLE_INSTRUCTOR` để test Multi-Role), 1 Staff Lễ tân/Tư vấn, 2 Thầy/HLV (1 dạy Taekwondo/Vovinam, 1 dạy Boxing/MMA), 2 Học viên mẫu.
  - **Bộ môn mẫu:** Taekwondo (`has_belt_system=true`), Vovinam (`has_belt_system=true`), Boxing (`has_belt_system=false`), MMA (`has_belt_system=false`), Sanda (`has_belt_system=false`).
  - **Thang đai mẫu:** Taekwondo (Đai Trắng → Đai Vàng → Đai Xanh → Đai Đỏ → Đai Đen 1 Đẳng), Vovinam (Lam đai tự vệ → Lam đai → Hoàng đai → Hồng đai).
  - **Phòng tập & Gói học mẫu:** 3 phòng (`FLOOR-A` Tatami, `RING-01` Boxing Ring, `ZONE-1ON1` Private Zone) và 4 gói (`GROUP_MONTHLY` 1 tháng / 3 tháng, `GROUP_COURSE`, `PRIVATE_1ON1` 10 buổi).
