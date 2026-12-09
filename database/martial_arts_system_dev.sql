-- =============================================================================
-- HỆ THỐNG QUẢN LÝ TRUNG TÂM VÕ THUẬT (martial_arts_system)
-- Script khởi tạo Database, 27 Bảng chuẩn 1NF - 2NF - 3NF & Dữ liệu mẫu (Seed)
-- Hệ quản trị: MySQL 8.x (InnoDB, utf8mb4_unicode_ci, +07:00)
-- Cách chạy trên MySQL Workbench: Mở file này -> nhấn Ctrl + Shift + Enter
-- =============================================================================

-- =============================================================================
-- PHẦN 1: TẠO DATABASE
-- =============================================================================
CREATE DATABASE IF NOT EXISTS martial_arts_system_dev
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE martial_arts_system_dev;

SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;
SET time_zone = '+07:00';

-- =============================================================================
-- PHẦN 2: TẠO 27 BẢNG CHUẨN 3NF (THEO THỨ TỰ KHÓA NGOẠI HỢP LỆ)
-- =============================================================================

-- -----------------------------------------------------------------------------
-- CỤM 1: QUẢN LÝ NGƯỜI DÙNG & PHÂN QUYỀN (IAM - 6 BẢNG)
-- -----------------------------------------------------------------------------

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NULL,
    full_name     VARCHAR(120) NOT NULL,
    phone         VARCHAR(20)  NULL,
    avatar_url    VARCHAR(500) NULL,
    date_of_birth DATE         NULL,
    gender        VARCHAR(20)  NULL,
    address       VARCHAR(255) NULL,
    auth_provider VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    provider_id   VARCHAR(150) NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users       PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. roles
CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    CONSTRAINT pk_roles      PRIMARY KEY (id),
    CONSTRAINT uk_roles_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. user_roles (Multi-Role RBAC - 2NF)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id     BIGINT      NOT NULL,
    role_id     BIGINT      NOT NULL,
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_roles      PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. student_profiles
CREATE TABLE IF NOT EXISTS student_profiles (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    user_id        BIGINT       NOT NULL,
    student_code   VARCHAR(30)  NOT NULL,
    height_cm      DECIMAL(5,2) NULL,
    weight_kg      DECIMAL(5,2) NULL,
    medical_notes  TEXT         NULL,
    guardian_name  VARCHAR(120) NULL,
    guardian_phone VARCHAR(20)  NULL,
    joined_date    DATE         NOT NULL,
    CONSTRAINT pk_student_profiles      PRIMARY KEY (id),
    CONSTRAINT uk_student_profiles_user UNIQUE (user_id),
    CONSTRAINT uk_student_profiles_code UNIQUE (student_code),
    CONSTRAINT fk_student_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. instructor_profiles (không lưu certifications TEXT, average_rating, total_reviews - chuẩn 1NF/3NF)
CREATE TABLE IF NOT EXISTS instructor_profiles (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    user_id              BIGINT        NOT NULL,
    instructor_code      VARCHAR(30)   NOT NULL,
    bio                  TEXT          NULL,
    portrait_url         VARCHAR(500)  NULL,
    years_of_experience  INT           NOT NULL DEFAULT 0,
    private_hourly_rate  DECIMAL(12,2) NULL,
    is_accepting_private TINYINT(1)    NOT NULL DEFAULT 1,
    CONSTRAINT pk_instructor_profiles      PRIMARY KEY (id),
    CONSTRAINT uk_instructor_profiles_user UNIQUE (user_id),
    CONSTRAINT uk_instructor_profiles_code UNIQUE (instructor_code),
    CONSTRAINT fk_instructor_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. staff_profiles
CREATE TABLE IF NOT EXISTS staff_profiles (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    staff_code VARCHAR(30) NOT NULL,
    position   VARCHAR(50) NOT NULL,
    hire_date  DATE        NOT NULL,
    work_shift VARCHAR(50) NULL,
    CONSTRAINT pk_staff_profiles      PRIMARY KEY (id),
    CONSTRAINT uk_staff_profiles_user UNIQUE (user_id),
    CONSTRAINT uk_staff_profiles_code UNIQUE (staff_code),
    CONSTRAINT fk_staff_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- CỤM 2: DANH MỤC VÕ THUẬT, ĐAI, CHỨNG CHỈ & PHÒNG TẬP (5 BẢNG)
-- -----------------------------------------------------------------------------

-- 7. martial_arts (hỗ trợ cả môn có đai và không có đai qua has_belt_system)
CREATE TABLE IF NOT EXISTS martial_arts (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    code            VARCHAR(30)  NOT NULL,
    name            VARCHAR(100) NOT NULL,
    has_belt_system TINYINT(1)   NOT NULL DEFAULT 1,
    description     TEXT         NULL,
    image_url       VARCHAR(500) NULL,
    is_active       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_martial_arts      PRIMARY KEY (id),
    CONSTRAINT uk_martial_arts_code UNIQUE (code),
    CONSTRAINT uk_martial_arts_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. belt_ranks (chỉ áp dụng khi martial_art.has_belt_system = 1)
CREATE TABLE IF NOT EXISTS belt_ranks (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    martial_art_id        BIGINT       NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    color_hex             VARCHAR(20)  NULL,
    level_order           INT          NOT NULL,
    min_sessions_required INT          NOT NULL DEFAULT 0,
    min_months_required   INT          NOT NULL DEFAULT 0,
    description           VARCHAR(500) NULL,
    CONSTRAINT pk_belt_ranks             PRIMARY KEY (id),
    CONSTRAINT uk_belt_ranks_art_level   UNIQUE (martial_art_id, level_order),
    CONSTRAINT fk_belt_ranks_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. instructor_specialties
CREATE TABLE IF NOT EXISTS instructor_specialties (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    instructor_profile_id BIGINT       NOT NULL,
    martial_art_id        BIGINT       NOT NULL,
    can_teach_group       TINYINT(1)   NOT NULL DEFAULT 1,
    can_teach_private     TINYINT(1)   NOT NULL DEFAULT 1,
    qualification_note    VARCHAR(255) NULL,
    CONSTRAINT pk_instructor_specialties             PRIMARY KEY (id),
    CONSTRAINT uk_instructor_specialty               UNIQUE (instructor_profile_id, martial_art_id),
    CONSTRAINT fk_instructor_specialties_instructor  FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_instructor_specialties_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. instructor_certifications (chuẩn 1NF)
CREATE TABLE IF NOT EXISTS instructor_certifications (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    instructor_profile_id BIGINT       NOT NULL,
    martial_art_id        BIGINT       NULL,
    title                 VARCHAR(200) NOT NULL,
    issuing_organization  VARCHAR(150) NOT NULL,
    certificate_code      VARCHAR(80)  NULL,
    issued_date           DATE         NULL,
    expiry_date           DATE         NULL,
    file_url              VARCHAR(500) NULL,
    created_at            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_instructor_certifications             PRIMARY KEY (id),
    CONSTRAINT fk_instructor_certifications_instructor  FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_instructor_certifications_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. training_rooms
CREATE TABLE IF NOT EXISTS training_rooms (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    code            VARCHAR(30)  NOT NULL,
    name            VARCHAR(100) NOT NULL,
    room_type       VARCHAR(30)  NOT NULL,
    max_capacity    INT          NOT NULL,
    equipment_notes VARCHAR(500) NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_training_rooms      PRIMARY KEY (id),
    CONSTRAINT uk_training_rooms_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- CỤM 3: LỚP HỌC, THỜI KHÓA BIỂU & ĐIỂM DANH (4 BẢNG ĐẦU)
-- -----------------------------------------------------------------------------

-- 12. martial_classes (không có current_students - chuẩn 3NF; có version cho Optimistic/Pessimistic Lock)
CREATE TABLE IF NOT EXISTS martial_classes (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    class_code            VARCHAR(30)  NOT NULL,
    name                  VARCHAR(150) NOT NULL,
    martial_art_id        BIGINT       NOT NULL,
    instructor_profile_id BIGINT       NOT NULL,
    room_id               BIGINT       NOT NULL,
    skill_level           VARCHAR(20)  NOT NULL DEFAULT 'ALL_LEVELS',
    min_belt_rank_id      BIGINT       NULL,
    max_belt_rank_id      BIGINT       NULL,
    max_students          INT          NOT NULL,
    start_date            DATE         NOT NULL,
    end_date              DATE         NULL,
    status                VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    description           TEXT         NULL,
    version               BIGINT       NOT NULL DEFAULT 0,
    created_at            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_martial_classes             PRIMARY KEY (id),
    CONSTRAINT uk_martial_classes_code        UNIQUE (class_code),
    CONSTRAINT fk_martial_classes_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id),
    CONSTRAINT fk_martial_classes_instructor  FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_martial_classes_room        FOREIGN KEY (room_id) REFERENCES training_rooms (id),
    CONSTRAINT fk_martial_classes_min_belt    FOREIGN KEY (min_belt_rank_id) REFERENCES belt_ranks (id),
    CONSTRAINT fk_martial_classes_max_belt    FOREIGN KEY (max_belt_rank_id) REFERENCES belt_ranks (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. class_schedules
CREATE TABLE IF NOT EXISTS class_schedules (
    id               BIGINT  NOT NULL AUTO_INCREMENT,
    martial_class_id BIGINT  NOT NULL,
    day_of_week      TINYINT NOT NULL,
    start_time       TIME    NOT NULL,
    end_time         TIME    NOT NULL,
    room_id          BIGINT  NULL,
    CONSTRAINT pk_class_schedules       PRIMARY KEY (id),
    CONSTRAINT fk_class_schedules_class FOREIGN KEY (martial_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_class_schedules_room  FOREIGN KEY (room_id) REFERENCES training_rooms (id),
    CONSTRAINT chk_class_schedules_dow  CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT chk_class_schedules_time CHECK (start_time < end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. class_sessions
CREATE TABLE IF NOT EXISTS class_sessions (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    martial_class_id      BIGINT       NOT NULL,
    instructor_profile_id BIGINT       NOT NULL,
    room_id               BIGINT       NOT NULL,
    session_date          DATE         NOT NULL,
    start_time            TIME         NOT NULL,
    end_time              TIME         NOT NULL,
    topic                 VARCHAR(200) NULL,
    status                VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    notes                 VARCHAR(500) NULL,
    CONSTRAINT pk_class_sessions            PRIMARY KEY (id),
    CONSTRAINT fk_class_sessions_class      FOREIGN KEY (martial_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_class_sessions_instructor FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_class_sessions_room       FOREIGN KEY (room_id) REFERENCES training_rooms (id),
    CONSTRAINT chk_class_sessions_time      CHECK (start_time < end_time),
    INDEX idx_class_sessions_instructor_date (instructor_profile_id, session_date, start_time, end_time),
    INDEX idx_class_sessions_room_date       (room_id, session_date, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. attendances
CREATE TABLE IF NOT EXISTS attendances (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    class_session_id   BIGINT       NOT NULL,
    student_profile_id BIGINT       NOT NULL,
    status             VARCHAR(25)  NOT NULL,
    check_in_time      DATETIME(6)  NULL,
    instructor_note    VARCHAR(500) NULL,
    marked_by_user_id  BIGINT       NOT NULL,
    CONSTRAINT pk_attendances                PRIMARY KEY (id),
    CONSTRAINT uk_attendance_session_student UNIQUE (class_session_id, student_profile_id),
    CONSTRAINT fk_attendances_session        FOREIGN KEY (class_session_id) REFERENCES class_sessions (id),
    CONSTRAINT fk_attendances_student        FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_attendances_marked_by      FOREIGN KEY (marked_by_user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- CỤM 5 (PHẦN ĐẦU): GÓI HỌC, GHI DANH & CHUYỂN LỚP (3 BẢNG)
-- -----------------------------------------------------------------------------

-- 16. tuition_packages
CREATE TABLE IF NOT EXISTS tuition_packages (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    code           VARCHAR(30)   NOT NULL,
    name           VARCHAR(150)  NOT NULL,
    martial_art_id BIGINT        NULL,
    package_type   VARCHAR(30)   NOT NULL,
    duration_days  INT           NULL,
    total_sessions INT           NULL,
    price          DECIMAL(12,2) NOT NULL,
    description    TEXT          NULL,
    is_active      TINYINT(1)    NOT NULL DEFAULT 1,
    CONSTRAINT pk_tuition_packages             PRIMARY KEY (id),
    CONSTRAINT uk_tuition_packages_code        UNIQUE (code),
    CONSTRAINT fk_tuition_packages_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. enrollments (1 gói lớp nhóm = 1 lớp cố định)
CREATE TABLE IF NOT EXISTS enrollments (
    id                      BIGINT      NOT NULL AUTO_INCREMENT,
    student_profile_id      BIGINT      NOT NULL,
    tuition_package_id      BIGINT      NOT NULL,
    martial_class_id        BIGINT      NULL,
    preferred_instructor_id BIGINT      NULL,
    start_date              DATE        NOT NULL,
    end_date                DATE        NOT NULL,
    total_sessions          INT         NULL,
    remaining_sessions      INT         NULL,
    status                  VARCHAR(25) NOT NULL DEFAULT 'PENDING_PAYMENT',
    pause_start_date        DATE        NULL,
    pause_end_date          DATE        NULL,
    pause_count             INT         NOT NULL DEFAULT 0,
    created_by_user_id      BIGINT      NOT NULL,
    created_at              DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_enrollments            PRIMARY KEY (id),
    CONSTRAINT fk_enrollments_student    FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_enrollments_package    FOREIGN KEY (tuition_package_id) REFERENCES tuition_packages (id),
    CONSTRAINT fk_enrollments_class      FOREIGN KEY (martial_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_enrollments_instructor FOREIGN KEY (preferred_instructor_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_enrollments_created_by FOREIGN KEY (created_by_user_id) REFERENCES users (id),
    INDEX idx_enrollments_class_status (martial_class_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 18. class_transfers (lưu vết bắt buộc khi chuyển lớp - ADR-013)
CREATE TABLE IF NOT EXISTS class_transfers (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    enrollment_id          BIGINT       NOT NULL,
    from_class_id          BIGINT       NOT NULL,
    to_class_id            BIGINT       NOT NULL,
    reason                 VARCHAR(300) NULL,
    transferred_by_user_id BIGINT       NOT NULL,
    transferred_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_class_transfers            PRIMARY KEY (id),
    CONSTRAINT fk_class_transfers_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_class_transfers_from_class FOREIGN KEY (from_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_class_transfers_to_class   FOREIGN KEY (to_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_class_transfers_by_user    FOREIGN KEY (transferred_by_user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- CỤM 4: KẾT NỐI HỌC VIÊN - THẦY KÈM RIÊNG 1-1 (2 BẢNG)
-- -----------------------------------------------------------------------------

-- 19. instructor_availabilities
CREATE TABLE IF NOT EXISTS instructor_availabilities (
    id                    BIGINT     NOT NULL AUTO_INCREMENT,
    instructor_profile_id BIGINT     NOT NULL,
    is_recurring          TINYINT(1) NOT NULL DEFAULT 1,
    day_of_week           TINYINT    NULL,
    specific_date         DATE       NULL,
    start_time            TIME       NOT NULL,
    end_time              TIME       NOT NULL,
    is_active             TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT pk_instructor_availabilities            PRIMARY KEY (id),
    CONSTRAINT fk_instructor_availabilities_instructor FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT chk_instructor_availabilities_time      CHECK (start_time < end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 20. private_sessions
CREATE TABLE IF NOT EXISTS private_sessions (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    student_profile_id    BIGINT       NOT NULL,
    instructor_profile_id BIGINT       NOT NULL,
    martial_art_id        BIGINT       NOT NULL,
    enrollment_id         BIGINT       NULL,
    room_id               BIGINT       NULL,
    session_date          DATE         NOT NULL,
    start_time            TIME         NOT NULL,
    end_time              TIME         NOT NULL,
    goal_note             VARCHAR(500) NULL,
    status                VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    cancel_reason         VARCHAR(300) NULL,
    instructor_feedback   TEXT         NULL,
    version               BIGINT       NOT NULL DEFAULT 0,
    created_at            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_private_sessions             PRIMARY KEY (id),
    CONSTRAINT fk_private_sessions_student     FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_private_sessions_instructor  FOREIGN KEY (instructor_profile_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_private_sessions_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id),
    CONSTRAINT fk_private_sessions_enrollment  FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_private_sessions_room        FOREIGN KEY (room_id) REFERENCES training_rooms (id),
    CONSTRAINT chk_private_sessions_time       CHECK (start_time < end_time),
    INDEX idx_private_sessions_instructor_date (instructor_profile_id, session_date, start_time, end_time),
    INDEX idx_private_sessions_room_date       (room_id, session_date, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- CỤM 5 (PHẦN SAU): HÓA ĐƠN & THANH TOÁN (2 BẢNG — TIỀN MẶT & CHUYỂN KHOẢN KÈM BIÊN LAI)
-- -----------------------------------------------------------------------------

-- 21. invoices (thu đủ 1 lần, FK tường minh XOR enrollment_id / private_session_id)
CREATE TABLE IF NOT EXISTS invoices (
    id                 BIGINT        NOT NULL AUTO_INCREMENT,
    invoice_code       VARCHAR(40)   NOT NULL,
    student_profile_id BIGINT        NOT NULL,
    enrollment_id      BIGINT        NULL,
    private_session_id BIGINT        NULL,
    subtotal_amount    DECIMAL(12,2) NOT NULL,
    discount_amount    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_amount       DECIMAL(12,2) NOT NULL,
    status             VARCHAR(25)   NOT NULL DEFAULT 'UNPAID',
    due_date           DATETIME(6)   NOT NULL,
    issued_by_user_id  BIGINT        NULL,
    notes              VARCHAR(500)  NULL,
    created_at         DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_invoices                 PRIMARY KEY (id),
    CONSTRAINT uk_invoices_code            UNIQUE (invoice_code),
    CONSTRAINT uk_invoices_private_session UNIQUE (private_session_id),
    CONSTRAINT fk_invoices_student         FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_invoices_enrollment      FOREIGN KEY (enrollment_id) REFERENCES enrollments (id),
    CONSTRAINT fk_invoices_private_session FOREIGN KEY (private_session_id) REFERENCES private_sessions (id),
    CONSTRAINT fk_invoices_issued_by       FOREIGN KEY (issued_by_user_id) REFERENCES users (id),
    CONSTRAINT chk_invoices_source_xor     CHECK ((enrollment_id IS NOT NULL) <> (private_session_id IS NOT NULL)),
    INDEX idx_invoices_student_status (student_profile_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 22. payments (2 phương thức thực tế CASH & BANK_TRANSFER, hỗ trợ ảnh biên lai proof_image_url)
CREATE TABLE IF NOT EXISTS payments (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    invoice_id          BIGINT        NOT NULL,
    amount              DECIMAL(12,2) NOT NULL,
    payment_method      VARCHAR(30)   NOT NULL,
    transaction_ref     VARCHAR(100)  NULL,
    paid_at             DATETIME(6)   NULL,
    received_by_user_id BIGINT        NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    note                VARCHAR(300)  NULL,
    proof_image_url     VARCHAR(500)  NULL,
    created_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_payments             PRIMARY KEY (id),
    CONSTRAINT fk_payments_invoice     FOREIGN KEY (invoice_id) REFERENCES invoices (id),
    CONSTRAINT fk_payments_received_by FOREIGN KEY (received_by_user_id) REFERENCES users (id),
    INDEX idx_payments_transaction_ref (transaction_ref)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Đảm bảo cột payments.proof_image_url tồn tại nếu chạy lại Ctrl+Shift+Enter trên DB đã tạo trước 2026-12-08
SET @has_proof_col = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'payments'
      AND COLUMN_NAME = 'proof_image_url'
);
SET @sql_add_proof = IF(
    @has_proof_col = 0,
    'ALTER TABLE payments ADD COLUMN proof_image_url VARCHAR(500) NULL AFTER note',
    'SELECT 1'
);
PREPARE stmt_add_proof FROM @sql_add_proof;
EXECUTE stmt_add_proof;
DEALLOCATE PREPARE stmt_add_proof;

-- 27. refund_requests (yêu cầu hoàn tiền 2 cấp: Student/Staff gửi -> Admin duyệt/từ chối)
CREATE TABLE IF NOT EXISTS refund_requests (
    id                   BIGINT         NOT NULL AUTO_INCREMENT,
    request_code         VARCHAR(40)    NOT NULL,
    invoice_id           BIGINT         NOT NULL,
    requested_by_user_id BIGINT         NOT NULL,
    refund_method        VARCHAR(30)    NOT NULL,
    bank_account_info    VARCHAR(255)   NULL,
    reason               VARCHAR(500)   NOT NULL,
    refund_amount        DECIMAL(12,2)  NOT NULL,
    status               VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    reviewed_by_user_id  BIGINT         NULL,
    reviewed_at          DATETIME(6)    NULL,
    review_note          VARCHAR(500)   NULL,
    created_at           DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at           DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_refund_requests              PRIMARY KEY (id),
    CONSTRAINT uk_refund_requests_code         UNIQUE (request_code),
    CONSTRAINT fk_refund_requests_invoice      FOREIGN KEY (invoice_id) REFERENCES invoices (id),
    CONSTRAINT fk_refund_requests_requested_by FOREIGN KEY (requested_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_refund_requests_reviewed_by  FOREIGN KEY (reviewed_by_user_id) REFERENCES users (id),
    INDEX idx_refund_requests_invoice_status (invoice_id, status),
    INDEX idx_refund_requests_status_created (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Đảm bảo created_at/updated_at của refund_requests có DEFAULT (nếu bảng từng được Hibernate ddl-auto=update tạo trước đó)
-- và tự sửa các bản ghi từng bị INSERT IGNORE ghi zero-date '0000-00-00' gây lỗi 500 khi Hibernate đọc
ALTER TABLE refund_requests
    MODIFY COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    MODIFY COLUMN updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6);

SET @PREV_SAFE_RR = @@SQL_SAFE_UPDATES;
SET @PREV_SQL_MODE_RR = @@SESSION.sql_mode;
SET SQL_SAFE_UPDATES = 0;
SET SESSION sql_mode = REPLACE(REPLACE(@@SESSION.sql_mode, 'NO_ZERO_DATE', ''), 'NO_ZERO_IN_DATE', '');

UPDATE refund_requests
SET created_at = NOW()
WHERE CAST(created_at AS CHAR) LIKE '0000-%';

UPDATE refund_requests
SET updated_at = COALESCE(NULLIF(created_at, '0000-00-00 00:00:00.000000'), NOW())
WHERE CAST(updated_at AS CHAR) LIKE '0000-%';

SET SESSION sql_mode = @PREV_SQL_MODE_RR;
SET SQL_SAFE_UPDATES = @PREV_SAFE_RR;

-- -----------------------------------------------------------------------------
-- CỤM 6: LÊN ĐAI, ĐAI HỢP NHẤT, ĐÁNH GIÁ & HỌC THỬ (4 BẢNG)
-- -----------------------------------------------------------------------------

-- 23. belt_promotions (lên đai cuối buổi tập, miễn phí, 2 cấp duyệt - chuẩn 3NF)
CREATE TABLE IF NOT EXISTS belt_promotions (
    id                         BIGINT       NOT NULL AUTO_INCREMENT,
    student_profile_id         BIGINT       NOT NULL,
    current_belt_rank_id       BIGINT       NOT NULL,
    target_belt_rank_id        BIGINT       NOT NULL,
    class_session_id           BIGINT       NULL,
    private_session_id         BIGINT       NULL,
    nominated_by_instructor_id BIGINT       NOT NULL,
    status                     VARCHAR(25)  NOT NULL DEFAULT 'NOMINATED',
    technique_score            DECIMAL(4,2) NULL,
    sparring_score             DECIMAL(4,2) NULL,
    theory_score               DECIMAL(4,2) NULL,
    examiner_comment           TEXT         NULL,
    approved_by_admin_id       BIGINT       NULL,
    approved_at                DATETIME(6)  NULL,
    admin_note                 VARCHAR(300) NULL,
    created_at                 DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at                 DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_belt_promotions                 PRIMARY KEY (id),
    CONSTRAINT fk_belt_promotions_student         FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_belt_promotions_current_belt    FOREIGN KEY (current_belt_rank_id) REFERENCES belt_ranks (id),
    CONSTRAINT fk_belt_promotions_target_belt     FOREIGN KEY (target_belt_rank_id) REFERENCES belt_ranks (id),
    CONSTRAINT fk_belt_promotions_class_session   FOREIGN KEY (class_session_id) REFERENCES class_sessions (id),
    CONSTRAINT fk_belt_promotions_private_session FOREIGN KEY (private_session_id) REFERENCES private_sessions (id),
    CONSTRAINT fk_belt_promotions_instructor      FOREIGN KEY (nominated_by_instructor_id) REFERENCES instructor_profiles (id),
    CONSTRAINT fk_belt_promotions_admin           FOREIGN KEY (approved_by_admin_id) REFERENCES users (id),
    CONSTRAINT chk_belt_promotions_session_xor    CHECK (NOT (class_session_id IS NOT NULL AND private_session_id IS NOT NULL)),
    INDEX idx_belt_promotions_status (status, student_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 24. user_belts (bảng đai hợp nhất Học viên & HLV - chuẩn 3NF)
CREATE TABLE IF NOT EXISTS user_belts (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    user_id           BIGINT       NOT NULL,
    belt_rank_id      BIGINT       NOT NULL,
    achieved_date     DATE         NOT NULL,
    certificate_code  VARCHAR(50)  NULL,
    belt_promotion_id BIGINT       NULL,
    is_current        TINYINT(1)   NOT NULL DEFAULT 1,
    notes             VARCHAR(300) NULL,
    created_at        DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_belts           PRIMARY KEY (id),
    CONSTRAINT uk_user_belts_cert_code UNIQUE (certificate_code),
    CONSTRAINT uk_user_belts_promotion UNIQUE (belt_promotion_id),
    CONSTRAINT fk_user_belts_user      FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_belts_belt_rank FOREIGN KEY (belt_rank_id) REFERENCES belt_ranks (id),
    CONSTRAINT fk_user_belts_promotion FOREIGN KEY (belt_promotion_id) REFERENCES belt_promotions (id),
    INDEX idx_user_belts_current (user_id, is_current)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 25. reviews (chuẩn 3NF, không lưu instructor_profile_id; XOR lớp nhóm / buổi 1-1)
CREATE TABLE IF NOT EXISTS reviews (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    student_profile_id BIGINT      NOT NULL,
    martial_class_id   BIGINT      NULL,
    private_session_id BIGINT      NULL,
    rating             TINYINT     NOT NULL,
    comment            TEXT        NULL,
    is_visible         TINYINT(1)  NOT NULL DEFAULT 1,
    created_at         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_reviews                 PRIMARY KEY (id),
    CONSTRAINT uk_reviews_private_session UNIQUE (private_session_id),
    CONSTRAINT fk_reviews_student         FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id),
    CONSTRAINT fk_reviews_class           FOREIGN KEY (martial_class_id) REFERENCES martial_classes (id),
    CONSTRAINT fk_reviews_private_session FOREIGN KEY (private_session_id) REFERENCES private_sessions (id),
    CONSTRAINT chk_reviews_target_xor     CHECK ((martial_class_id IS NOT NULL) <> (private_session_id IS NOT NULL)),
    CONSTRAINT chk_reviews_rating_range   CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 26. trial_requests
CREATE TABLE IF NOT EXISTS trial_requests (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    full_name               VARCHAR(120) NOT NULL,
    phone                   VARCHAR(20)  NOT NULL,
    email                   VARCHAR(150) NULL,
    martial_art_id          BIGINT       NOT NULL,
    scheduled_session_id    BIGINT       NULL,
    preferred_schedule_note VARCHAR(300) NULL,
    status                  VARCHAR(20)  NOT NULL DEFAULT 'NEW',
    assigned_staff_id       BIGINT       NULL,
    note                    VARCHAR(500) NULL,
    created_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_trial_requests             PRIMARY KEY (id),
    CONSTRAINT fk_trial_requests_martial_art FOREIGN KEY (martial_art_id) REFERENCES martial_arts (id),
    CONSTRAINT fk_trial_requests_session     FOREIGN KEY (scheduled_session_id) REFERENCES class_sessions (id),
    CONSTRAINT fk_trial_requests_staff       FOREIGN KEY (assigned_staff_id) REFERENCES staff_profiles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- PHẦN 3: NẠP DỮ LIỆU MẪU PHÁT TRIỂN (SEED DATA - IDEMPOTENT VỚI INSERT IGNORE)
-- Mật khẩu chung cho toàn bộ tài khoản DEV mẫu: Password@123
-- (BCrypt hash đã kiểm chứng khớp với Spring Security BCryptPasswordEncoder)
-- =============================================================================

SET @DEV_PWD_HASH = '$2a$10$WY/k8sU.jnYosXf2Yzg9gujKRKVQLSLVZmilE4af7bks0dlD0LqQ6';

-- 3.1. 4 Vai trò chuẩn (roles)
INSERT IGNORE INTO roles (code, name, description) VALUES
    ('ROLE_ADMIN',      'Quản trị viên',        'Toàn quyền quản trị danh mục, nhân sự, phê duyệt lên đai và báo cáo'),
    ('ROLE_STAFF',      'Nhân viên / Lễ tân',   'Tiếp nhận học thử, ghi danh tại quầy, thu học phí, bảo lưu và chuyển lớp'),
    ('ROLE_INSTRUCTOR', 'Huấn luyện viên',      'Quản lý lịch rảnh 1-1, điểm danh, đề xuất và chấm kiểm tra lên đai'),
    ('ROLE_STUDENT',    'Học viên',             'Ghi danh lớp học, đặt lịch 1-1, thanh toán, theo dõi tiến độ đai và đánh giá');

-- 3.1b. Xóa toàn bộ tài khoản mẫu cũ có đuôi @dojo.vn (và dữ liệu phụ thuộc theo đúng thứ tự khóa ngoại)
-- An toàn với MySQL Workbench Safe Update Mode và không ảnh hưởng tới tài khoản đuôi @lacviet.vn hoặc email khác
SET @PREV_SQL_SAFE_UPDATES = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

DELETE FROM reviews
WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   OR private_session_id IN (
       SELECT id FROM private_sessions
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   );

DELETE FROM user_belts
WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR belt_promotion_id IN (
       SELECT id FROM belt_promotions
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR nominated_by_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR approved_by_admin_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   );

DELETE FROM belt_promotions
WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR nominated_by_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR approved_by_admin_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn');

DELETE FROM trial_requests
WHERE email LIKE '%@dojo.vn'
   OR assigned_staff_id IN (SELECT id FROM staff_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR scheduled_session_id IN (
       SELECT id FROM class_sessions
       WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   );

DELETE FROM refund_requests
WHERE requested_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR reviewed_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR invoice_id IN (
       SELECT id FROM invoices
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR issued_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
          OR enrollment_id IN (
              SELECT id FROM enrollments
              WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
                 OR preferred_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
          )
          OR private_session_id IN (
              SELECT id FROM private_sessions
              WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          )
   );

DELETE FROM payments
WHERE received_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR invoice_id IN (
       SELECT id FROM invoices
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR issued_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
          OR enrollment_id IN (
              SELECT id FROM enrollments
              WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
                 OR preferred_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
          )
          OR private_session_id IN (
              SELECT id FROM private_sessions
              WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
                 OR instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          )
   );

DELETE FROM invoices
WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR issued_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR enrollment_id IN (
       SELECT id FROM enrollments
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
          OR preferred_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   )
   OR private_session_id IN (
       SELECT id FROM private_sessions
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   );

DELETE FROM class_transfers
WHERE transferred_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR from_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   OR to_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   OR enrollment_id IN (
       SELECT id FROM enrollments
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
          OR preferred_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   );

DELETE FROM attendances
WHERE marked_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR class_session_id IN (
       SELECT id FROM class_sessions
       WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')))
   );

DELETE FROM private_sessions
WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR enrollment_id IN (
       SELECT id FROM enrollments
       WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
          OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   );

DELETE FROM enrollments
WHERE student_profile_id IN (SELECT id FROM student_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR created_by_user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')
   OR preferred_instructor_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')));

DELETE FROM class_sessions
WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'))
   OR martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')));

DELETE FROM class_schedules
WHERE martial_class_id IN (SELECT id FROM martial_classes WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn')));

DELETE FROM martial_classes
WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'));

DELETE FROM instructor_availabilities
WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'));

DELETE FROM instructor_certifications
WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'));

DELETE FROM instructor_specialties
WHERE instructor_profile_id IN (SELECT id FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn'));

DELETE FROM staff_profiles      WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn');
DELETE FROM instructor_profiles WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn');
DELETE FROM student_profiles    WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn');
DELETE FROM user_roles          WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@dojo.vn');
DELETE FROM users               WHERE email LIKE '%@dojo.vn';

SET SQL_SAFE_UPDATES = @PREV_SQL_SAFE_UPDATES;

-- 3.2. 9 Tài khoản mẫu (users — đuôi @lacviet.vn, gồm 6 HLV HLV001..HLV006)
INSERT IGNORE INTO users (email, password_hash, full_name, phone, date_of_birth, gender, address, auth_provider, status) VALUES
    ('admin@lacviet.vn',      @DEV_PWD_HASH, 'Phạm Phi Long',    '0901000001', '1986-04-12', 'MALE',   'Quận 1, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('staff@lacviet.vn',      @DEV_PWD_HASH, 'Lê Thị Lan Anh',   '0901000002', '1997-08-25', 'FEMALE', 'Quận 3, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('hlv.tkd@lacviet.vn',    @DEV_PWD_HASH, 'Nguyễn Ngọc Hưng', '0901000003', '1991-02-18', 'MALE',   'Quận Bình Thạnh, TP. HCM',  'LOCAL', 'ACTIVE'),
    ('hlv.boxing@lacviet.vn', @DEV_PWD_HASH, 'Phan Văn Luân',    '0901000004', '1993-11-05', 'MALE',   'Quận Tân Bình, TP. HCM',    'LOCAL', 'ACTIVE'),
    ('anhct@lacviet.vn',      @DEV_PWD_HASH, 'Cấn Tuấn Anh',     '0901000005', '1984-09-14', 'MALE',   'Quận 10, TP. Hồ Chí Minh',  'LOCAL', 'ACTIVE'),
    ('nangtm@lacviet.vn',     @DEV_PWD_HASH, 'Trần Mạnh Năng',   '0901000006', '1982-06-07', 'MALE',   'Quận Cầu Giấy, Hà Nội',     'LOCAL', 'ACTIVE'),
    ('nhatdx@lacviet.vn',     @DEV_PWD_HASH, 'Đậu Xuân Nhật',    '0901000007', '1995-06-07', 'MALE',   'Quận Gò Vấp, TP. HCM',      'LOCAL', 'ACTIVE'),
    ('student1@lacviet.vn',   @DEV_PWD_HASH, 'Đặng Minh Khôi',   '0902000001', '2004-06-15', 'MALE',   'TP. Thủ Đức, TP. HCM',      'LOCAL', 'ACTIVE'),
    ('student2@lacviet.vn',   @DEV_PWD_HASH, 'Vũ Ngọc Hân',      '0902000002', '2003-09-20', 'FEMALE', 'Quận 7, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE');

-- 3.3. Gán vai trò (user_roles) - admin@lacviet.vn mang 2 role (ADMIN + INSTRUCTOR) để test Multi-Role RBAC
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r
WHERE (u.email = 'admin@lacviet.vn'      AND r.code IN ('ROLE_ADMIN', 'ROLE_INSTRUCTOR'))
   OR (u.email = 'staff@lacviet.vn'      AND r.code = 'ROLE_STAFF')
   OR (u.email = 'hlv.tkd@lacviet.vn'    AND r.code = 'ROLE_INSTRUCTOR')
   OR (u.email = 'hlv.boxing@lacviet.vn' AND r.code = 'ROLE_INSTRUCTOR')
   OR (u.email = 'anhct@lacviet.vn'      AND r.code = 'ROLE_INSTRUCTOR')
   OR (u.email = 'nangtm@lacviet.vn'     AND r.code = 'ROLE_INSTRUCTOR')
   OR (u.email = 'nhatdx@lacviet.vn'     AND r.code = 'ROLE_INSTRUCTOR')
   OR (u.email = 'student1@lacviet.vn'   AND r.code = 'ROLE_STUDENT')
   OR (u.email = 'student2@lacviet.vn'   AND r.code = 'ROLE_STUDENT');

-- 3.4. Hồ sơ nhân sự, HLV và học viên
INSERT IGNORE INTO staff_profiles (user_id, staff_code, position, hire_date, work_shift)
SELECT id, 'NV001', 'RECEPTIONIST', '2025-03-01', 'Ca chiều - tối (13:30 - 21:00)'
FROM users WHERE email = 'staff@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV001', 'Võ sư sáng lập trung tâm, hơn 15 năm kinh nghiệm huấn luyện Taekwondo đỉnh cao và điều hành võ đường.', 15, 600000.00, 1
FROM users WHERE email = 'admin@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV002', 'Huấn luyện viên chuyên sâu quyền pháp & đối kháng Taekwondo, Vovinam; từng đạt huy chương toàn quốc.', 9, 450000.00, 0
FROM users WHERE email = 'hlv.tkd@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV003', 'Huấn luyện viên Boxing & MMA thực chiến, chuyên cải thiện kỹ thuật đấm, di chuyển và thể lực đối kháng.', 7, 500000.00, 1
FROM users WHERE email = 'hlv.boxing@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV004', 'Huấn luyện viên chuyên sâu kết hợp giữa quyền pháp & đối kháng Vovinam và MMA hiện đại; từng đạt huy chương toàn quốc.', 16, 400000.00, 1
FROM users WHERE email = 'anhct@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV005', 'Võ sư gốc Việt dày dặn kinh nghiệm Wushu và Tán thủ Sanda, từng đạt nhiều giải vô địch đối kháng.', 20, 450000.00, 1
FROM users WHERE email = 'nangtm@lacviet.vn';

INSERT IGNORE INTO instructor_profiles (user_id, instructor_code, bio, years_of_experience, private_hourly_rate, is_accepting_private)
SELECT id, 'HLV006', 'Huấn luyện viên chuyên sâu quyền pháp & đối kháng Vovinam; từng đạt huy chương toàn quốc.', 5, 350000.00, 0
FROM users WHERE email = 'nhatdx@lacviet.vn';

INSERT IGNORE INTO student_profiles (user_id, student_code, height_cm, weight_kg, medical_notes, guardian_name, guardian_phone, joined_date)
SELECT id, 'HV20260001', 172.00, 64.50, 'Không có tiền sử chấn thương', NULL, NULL, '2026-01-15'
FROM users WHERE email = 'student1@lacviet.vn';

INSERT IGNORE INTO student_profiles (user_id, student_code, height_cm, weight_kg, medical_notes, guardian_name, guardian_phone, joined_date)
SELECT id, 'HV20260002', 161.00, 52.00, 'Cần khởi động kỹ cổ tay trước khi tập bao cát', NULL, NULL, '2026-02-10'
FROM users WHERE email = 'student2@lacviet.vn';

-- 3.5. 5 Bộ môn võ (có đai & không có đai)
INSERT IGNORE INTO martial_arts (code, name, has_belt_system, description, image_url, is_active) VALUES
    ('TKD',    'Taekwondo', 1, 'Võ thuật truyền thống Hàn Quốc nổi bật với kỹ thuật đá linh hoạt, tốc độ và hệ thống thang đai chuẩn quốc tế.', '/images/martial-arts/tkd.png', 1),
    ('VVN',    'Vovinam',   1, 'Việt Võ Đạo — tinh hoa võ thuật Việt Nam kết hợp cương nhu phối triển, đòn chân tấn công và tự vệ thực tế.', '/images/martial-arts/vvn.png', 1),
    ('BOXING', 'Boxing',    0, 'Quyền Anh hiện đại rèn luyện phản xạ, footwork, sức bền tim mạch và kỹ thuật đấm chuẩn xác (không dùng thang đai).', '/images/martial-arts/boxing.png', 1),
    ('MMA',    'MMA',       0, 'Võ thuật tổng hợp kết hợp đánh đứng (striking) và địa chiến (grappling), phân lớp theo trình độ kỹ năng.', '/images/martial-arts/mma.png', 1),
    ('SANDA',  'Sanda',     0, 'Tán thủ đối kháng toàn diện kết hợp đấm, đá và vật quật ngã, phù hợp rèn bản lĩnh thi đấu (không dùng thang đai).', '/images/martial-arts/sanda.png', 1);

-- 3.6. Thang đai mẫu (chỉ tạo cho môn has_belt_system = 1: Taekwondo & Vovinam)
INSERT IGNORE INTO belt_ranks (martial_art_id, name, color_hex, level_order, min_sessions_required, min_months_required, description)
SELECT id, 'Đai Trắng', '#F8FAFC', 1, 0, 0, 'Cấp nhập môn — làm quen tư thế đứng, kỹ thuật cơ bản và lễ nghi võ đường' FROM martial_arts WHERE code = 'TKD'
UNION ALL
SELECT id, 'Đai Vàng',  '#EAB308', 2, 24, 3, 'Nắm vững bài quyền số 1-2 và các đòn đá cơ bản' FROM martial_arts WHERE code = 'TKD'
UNION ALL
SELECT id, 'Đai Xanh',  '#16A34A', 3, 36, 4, 'Thành thạo tổ hợp đá xoay, phòng thủ và đối kháng cơ bản' FROM martial_arts WHERE code = 'TKD'
UNION ALL
SELECT id, 'Đai Đỏ',    '#DC2626', 4, 48, 6, 'Kỹ thuật nâng cao, đối kháng tự do và tự vệ đa tình huống' FROM martial_arts WHERE code = 'TKD'
UNION ALL
SELECT id, 'Đai Đen 1 Đẳng', '#111827', 5, 60, 12, 'Chuẩn võ sinh đẳng cấp, đủ nền tảng thi đấu và hỗ trợ huấn luyện' FROM martial_arts WHERE code = 'TKD';

INSERT IGNORE INTO belt_ranks (martial_art_id, name, color_hex, level_order, min_sessions_required, min_months_required, description)
SELECT id, 'Lam đai tự vệ', '#38BDF8', 1, 0, 0, 'Cấp tự vệ nhập môn Vovinam — chiến lược cơ bản và khóa gỡ' FROM martial_arts WHERE code = 'VVN'
UNION ALL
SELECT id, 'Lam đai',       '#2563EB', 2, 30, 4, 'Thành thạo nhập môn quyền, chiến lược phản đòn và ngã an toàn' FROM martial_arts WHERE code = 'VVN'
UNION ALL
SELECT id, 'Hoàng đai',     '#FACC15', 3, 48, 6, 'Trình độ trung đẳng — đòn chân tấn công và đối luyện bài bản' FROM martial_arts WHERE code = 'VVN'
UNION ALL
SELECT id, 'Hồng đai',      '#DC2626', 4, 72, 12, 'Trình độ cao đẳng — huấn luyện và truyền đạt tinh thần Việt Võ Đạo' FROM martial_arts WHERE code = 'VVN';

-- 3.7. Chuyên môn giảng dạy của 6 HLV (instructor_specialties)
INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 1, 'Chưởng môn / Võ sư phụ trách chuyên môn Taekwondo'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'TKD'
WHERE ip.instructor_code = 'HLV001';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 1, 'Võ sư phụ trách chuyên môn'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'SANDA'
WHERE ip.instructor_code = 'HLV001';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 0, 'HLV chính lớp nhóm'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code IN ('TKD', 'VVN')
WHERE ip.instructor_code = 'HLV002';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 1, 'HLV đối kháng Boxing & MMA thực chiến'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code IN ('BOXING', 'MMA')
WHERE ip.instructor_code = 'HLV003';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 1, 'HLV đối kháng MMA & địa chiến thực chiến'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'MMA'
WHERE ip.instructor_code = 'HLV004';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 0, 'HLV chính lớp nhóm'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'VVN'
WHERE ip.instructor_code = 'HLV004';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 1, 'Võ sư phụ trách chuyên môn'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'SANDA'
WHERE ip.instructor_code = 'HLV005';

INSERT IGNORE INTO instructor_specialties (instructor_profile_id, martial_art_id, can_teach_group, can_teach_private, qualification_note)
SELECT ip.id, ma.id, 1, 0, 'HLV chính lớp nhóm Vovinam'
FROM instructor_profiles ip JOIN martial_arts ma ON ma.code = 'VVN'
WHERE ip.instructor_code = 'HLV006';

-- 3.8. Chứng chỉ chuyên môn HLV (instructor_certifications - chuẩn 1NF)
INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Huấn luyện viên Quốc gia Taekwondo', 'Liên đoàn Taekwondo Việt Nam', 'VTF-HLV-2018-042', '2018-06-15'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'TKD'
WHERE ip.instructor_code = 'HLV001'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VTF-HLV-2018-042');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Huấn luyện viên Quốc gia Wushu cấp II', 'Liên đoàn Wushu Việt Nam', 'VWSF-HLV-2017-008', '2017-11-05'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'SANDA'
WHERE ip.instructor_code = 'HLV001'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VWSF-HLV-2017-008');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Trọng tài & HLV Taekwondo Cấp III', 'Liên đoàn Taekwondo Việt Nam', 'VTF-2021-008', '2021-06-08'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'TKD'
WHERE ip.instructor_code = 'HLV002'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VTF-2021-008');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Trọng tài & HLV Vovinam Cấp II', 'Liên đoàn Vovinam Việt Nam', 'VVF-2019-052', '2019-06-07'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'VVN'
WHERE ip.instructor_code = 'HLV002'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VVF-2019-052');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Huấn luyện viên Boxing Cấp I', 'Liên đoàn Quyền Anh Việt Nam', 'VBF-2022-075', '2022-04-10'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'BOXING'
WHERE ip.instructor_code = 'HLV003'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VBF-2022-075');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Huấn luyện viên MMA Cấp II', 'Liên đoàn Võ Thuật Tổng Hợp Việt Nam', 'VMMAF-2025-075', '2025-06-12'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'MMA'
WHERE ip.instructor_code = 'HLV004'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VMMAF-2025-075');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Trọng tài & HLV Vovinam Cấp I', 'Liên đoàn Vovinam Việt Nam', 'VVF-2020-055', '2020-06-13'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'VVN'
WHERE ip.instructor_code = 'HLV004'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VVF-2020-055');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Huấn luyện viên Quốc gia Wushu cấp I', 'Liên đoàn Wushu Việt Nam', 'VWSF-HLV-2006-001', '2006-07-07'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'SANDA'
WHERE ip.instructor_code = 'HLV005'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VWSF-HLV-2006-001');

INSERT INTO instructor_certifications (instructor_profile_id, martial_art_id, title, issuing_organization, certificate_code, issued_date)
SELECT ip.id, ma.id, 'Chứng chỉ Trọng tài & HLV Vovinam Cấp II', 'Liên đoàn Vovinam Việt Nam', 'VVF-2021-118', '2021-06-07'
FROM instructor_profiles ip
JOIN martial_arts ma ON ma.code = 'VVN'
WHERE ip.instructor_code = 'HLV006'
  AND NOT EXISTS (SELECT 1 FROM instructor_certifications WHERE certificate_code = 'VVF-2021-118');

-- 3.9. Lịch sử đai hợp nhất (user_belts - dùng chung cho cả HLV và Học viên)
INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2016-05-10', 'CERT-TKD-HLV001-01', 1, 'Cấp đẳng Kukkiwon quy đổi'
FROM users u
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 5
WHERE u.email = 'admin@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2019-10-12', 'CERT-TKD-HLV002-01', 1, 'Đai Đen 1 Đẳng Taekwondo'
FROM users u
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 5
WHERE u.email = 'hlv.tkd@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2021-08-18', 'CERT-VVN-HLV002-01', 1, 'Hoàng đai Vovinam'
FROM users u
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 3
WHERE u.email = 'hlv.tkd@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2020-01-07', 'CERT-VVN-HLV004-01', 1, 'Hoàng đai Vovinam'
FROM users u
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 3
WHERE u.email = 'anhct@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2022-05-15', 'CERT-VVN-HLV006-01', 1, 'Hoàng đai Vovinam'
FROM users u
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 3
WHERE u.email = 'nhatdx@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2026-01-15', 'CERT-TKD-HV01-01', 0, 'Khởi tạo đai nhập môn'
FROM users u
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student1@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2026-05-15', 'CERT-TKD-HV01-02', 1, 'Đạt kiểm tra lên Đai Vàng'
FROM users u
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 2
WHERE u.email = 'student1@lacviet.vn';

INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2026-02-10', 'CERT-VVN-HV02-01', 1, 'Khởi tạo Lam đai tự vệ'
FROM users u
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student2@lacviet.vn';

-- 3.10. 3 Phòng / Sàn tập (training_rooms)
INSERT IGNORE INTO training_rooms (code, name, room_type, max_capacity, equipment_notes, status) VALUES
    ('FLOOR-A',   'Sàn Tatami A',      'TATAMI',       30, 'Thảm EVA 4cm chuẩn thi đấu, gương toàn tường, đích đá cầm tay', 'ACTIVE'),
    ('RING-01',   'Đài Boxing / MMA 1','BOXING_RING',  20, 'Đài 6x6m, 10 bao cát hạng nặng, găng sparring & giáp bảo hộ',   'ACTIVE'),
    ('ZONE-1ON1', 'Khu Kèm Riêng 1-1', 'PRIVATE_ZONE',  4, 'Không gian riêng tư, lăm-pơ, đồng hồ bấm giờ hiệp đấu',         'ACTIVE');

-- 3.11. 4 Gói học phí mẫu (tuition_packages)
INSERT IGNORE INTO tuition_packages (code, name, martial_art_id, package_type, duration_days, total_sessions, price, description, is_active) VALUES
    ('PKG-GRP-1M', 'Gói Lớp Nhóm 1 Tháng (Mọi môn)', NULL, 'GROUP_MONTHLY', 30, NULL,  850000.00, 'Gắn cố định với 1 lớp nhóm (3 buổi/tuần), hỗ trợ chuyển lớp khi cần.', 1),
    ('PKG-GRP-3M', 'Gói Lớp Nhóm 3 Tháng (Tiết kiệm)', NULL, 'GROUP_MONTHLY', 90, NULL, 2250000.00, 'Tiết kiệm 12%, hỗ trợ bảo lưu 1 lần (7-30 ngày) trong kỳ hạn.', 1),
    ('PKG-PT-10',  'Gói Kèm Riêng 1-1 (10 Buổi)',    NULL, 'PRIVATE_1ON1',  90,   10, 4500000.00, 'Linh hoạt đặt lịch theo khung giờ rảnh HLV, kèm giáo án cá nhân hóa.', 1);

INSERT IGNORE INTO tuition_packages (code, name, martial_art_id, package_type, duration_days, total_sessions, price, description, is_active)
SELECT 'PKG-TKD-BASIC', 'Khóa Taekwondo Nhập Môn (2 Tháng)', id, 'GROUP_COURSE', 60, NULL, 1600000.00,
       'Khóa nền tảng dành riêng cho người mới bắt đầu Taekwondo, đủ điều kiện xét lên Đai Vàng.', 1
FROM martial_arts WHERE code = 'TKD';

-- =============================================================================
-- PHẦN 3B: NẠP DỮ LIỆU MẪU SPRINT 2 (9 BẢNG VẬN HÀNH LỚP HỌC, HỌC THỬ & TÀI CHÍNH)
-- Hoàn toàn idempotent (INSERT IGNORE / WHERE NOT EXISTS) — chạy lại nhiều lần không trùng lặp
-- =============================================================================

-- 3.12. Bổ sung 15 Học viên mẫu (tổng 17 HV), 1 Phòng đa năng & Đai nhập môn để dữ liệu Sprint 2–3 phong phú
INSERT IGNORE INTO users (email, password_hash, full_name, phone, date_of_birth, gender, address, auth_provider, status) VALUES
    ('student3@lacviet.vn',  @DEV_PWD_HASH, 'Nguyễn Thành Đạt',  '0902000003', '2001-03-14', 'MALE',   'Quận 10, TP. Hồ Chí Minh',  'LOCAL', 'ACTIVE'),
    ('student4@lacviet.vn',  @DEV_PWD_HASH, 'Trần Thảo Vy',      '0902000004', '2005-07-22', 'FEMALE', 'Quận Phú Nhuận, TP. HCM',   'LOCAL', 'ACTIVE'),
    ('student5@lacviet.vn',  @DEV_PWD_HASH, 'Lê Hoàng Phúc',     '0902000005', '1999-11-30', 'MALE',   'Quận 5, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('student6@lacviet.vn',  @DEV_PWD_HASH, 'Phạm Gia Huy',      '0902000006', '2002-01-19', 'MALE',   'Quận Gò Vấp, TP. HCM',      'LOCAL', 'ACTIVE'),
    ('student7@lacviet.vn',  @DEV_PWD_HASH, 'Bùi Minh Anh',      '0902000007', '1998-05-08', 'FEMALE', 'Quận 4, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('student8@lacviet.vn',  @DEV_PWD_HASH, 'Đỗ Quang Vinh',     '0902000008', '1996-12-02', 'MALE',   'Quận Tân Phú, TP. HCM',     'LOCAL', 'ACTIVE'),
    ('student9@lacviet.vn',  @DEV_PWD_HASH, 'Hoàng Khánh Linh',  '0902000009', '2000-08-17', 'FEMALE', 'Quận Bình Thạnh, TP. HCM',  'LOCAL', 'ACTIVE'),
    ('student10@lacviet.vn', @DEV_PWD_HASH, 'Võ Tuấn Kiệt',      '0902000010', '2003-04-28', 'MALE',   'TP. Thủ Đức, TP. HCM',      'LOCAL', 'ACTIVE'),
    ('student11@lacviet.vn', @DEV_PWD_HASH, 'Mai Quốc Trung',    '0902000011', '2001-05-11', 'MALE',   'Quận 1, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('student12@lacviet.vn', @DEV_PWD_HASH, 'Đặng Thùy Dương',   '0902000012', '2002-10-03', 'FEMALE', 'Quận 3, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('student13@lacviet.vn', @DEV_PWD_HASH, 'Trịnh Minh Quân',   '0902000013', '2000-02-19', 'MALE',   'Quận Phú Nhuận, TP. HCM',   'LOCAL', 'ACTIVE'),
    ('student14@lacviet.vn', @DEV_PWD_HASH, 'Nguyễn Bảo Lâm',    '0902000014', '2014-05-10', 'MALE',   'Quận 7, TP. Hồ Chí Minh',   'LOCAL', 'ACTIVE'),
    ('student15@lacviet.vn', @DEV_PWD_HASH, 'Lê Minh Thư',       '0902000015', '2001-08-19', 'FEMALE', 'Quận 10, TP. Hồ Chí Minh',  'LOCAL', 'ACTIVE'),
    ('student16@lacviet.vn', @DEV_PWD_HASH, 'Phạm Đức Thắng',    '0902000016', '1997-03-22', 'MALE',   'Quận Tân Bình, TP. HCM',    'LOCAL', 'ACTIVE'),
    ('student17@lacviet.vn', @DEV_PWD_HASH, 'Trần Khải Minh',    '0902000017', '2000-12-04', 'MALE',   'Quận Bình Thạnh, TP. HCM',  'LOCAL', 'ACTIVE');

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.code = 'ROLE_STUDENT'
WHERE u.email IN (
    'student3@lacviet.vn','student4@lacviet.vn','student5@lacviet.vn','student6@lacviet.vn',
    'student7@lacviet.vn','student8@lacviet.vn','student9@lacviet.vn','student10@lacviet.vn',
    'student11@lacviet.vn','student12@lacviet.vn','student13@lacviet.vn','student14@lacviet.vn',
    'student15@lacviet.vn','student16@lacviet.vn','student17@lacviet.vn'
);

INSERT IGNORE INTO student_profiles (user_id, student_code, height_cm, weight_kg, medical_notes, guardian_name, guardian_phone, joined_date)
SELECT id, 'HV20260003', 175.00, 68.00, 'Thể lực tốt', NULL, NULL, '2026-09-01' FROM users WHERE email = 'student3@lacviet.vn'
UNION ALL SELECT id, 'HV20260004', 158.00, 49.00, NULL, NULL, NULL, '2026-09-10' FROM users WHERE email = 'student4@lacviet.vn'
UNION ALL SELECT id, 'HV20260005', 178.00, 73.50, 'Từng tập Taekwondo cấp 3', NULL, NULL, '2026-04-12' FROM users WHERE email = 'student5@lacviet.vn'
UNION ALL SELECT id, 'HV20260006', 170.00, 62.00, NULL, NULL, NULL, '2026-08-20' FROM users WHERE email = 'student6@lacviet.vn'
UNION ALL SELECT id, 'HV20260007', 165.00, 56.00, 'Tập Boxing giảm cân & phản xạ', NULL, NULL, '2026-09-15' FROM users WHERE email = 'student7@lacviet.vn'
UNION ALL SELECT id, 'HV20260008', 180.00, 79.00, NULL, NULL, NULL, '2026-10-01' FROM users WHERE email = 'student8@lacviet.vn'
UNION ALL SELECT id, 'HV20260009', 163.00, 53.00, NULL, NULL, NULL, '2026-11-20' FROM users WHERE email = 'student9@lacviet.vn'
UNION ALL SELECT id, 'HV20260010', 174.00, 69.00, NULL, NULL, NULL, '2026-11-28' FROM users WHERE email = 'student10@lacviet.vn'
UNION ALL SELECT id, 'HV20260011', 176.00, 70.00, 'Thể lực ổn định, chuyên cần cao', NULL, NULL, '2026-02-01' FROM users WHERE email = 'student11@lacviet.vn'
UNION ALL SELECT id, 'HV20260012', 162.00, 51.50, NULL, NULL, NULL, '2026-08-15' FROM users WHERE email = 'student12@lacviet.vn'
UNION ALL SELECT id, 'HV20260013', 171.00, 65.00, NULL, NULL, NULL, '2026-07-01' FROM users WHERE email = 'student13@lacviet.vn'
UNION ALL SELECT id, 'HV20260014', 142.00, 36.00, 'Học viên thiếu nhi — tập trung rèn phản xạ & kỷ luật', 'Nguyễn Văn Hùng', '0912345678', '2026-11-01' FROM users WHERE email = 'student14@lacviet.vn'
UNION ALL SELECT id, 'HV20260015', 164.00, 54.00, NULL, NULL, NULL, '2026-06-15' FROM users WHERE email = 'student15@lacviet.vn'
UNION ALL SELECT id, 'HV20260016', 177.00, 74.00, 'Thể lực tốt, tập đối kháng Sanda & Boxing', NULL, NULL, '2026-10-15' FROM users WHERE email = 'student16@lacviet.vn'
UNION ALL SELECT id, 'HV20260017', 173.00, 67.00, NULL, NULL, NULL, '2026-11-20' FROM users WHERE email = 'student17@lacviet.vn';

INSERT IGNORE INTO training_rooms (code, name, room_type, max_capacity, equipment_notes, status) VALUES
    ('FLOOR-B', 'Sàn Đa Năng B', 'MULTIPURPOSE', 25, 'Thảm tập chuyên dụng Vovinam & Sanda, gương đôi, đích đấm đá', 'ACTIVE');

-- Đai khởi tạo & lịch sử đai cho các học viên học môn có hệ thống đai (TKD & VVN)
INSERT IGNORE INTO user_belts (user_id, belt_rank_id, achieved_date, certificate_code, is_current, notes)
SELECT u.id, br.id, '2026-09-01', 'CERT-TKD-HV03-01', 1, 'Khởi tạo Đai Trắng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student3@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-09-10', 'CERT-TKD-HV04-01', 1, 'Khởi tạo Đai Trắng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student4@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-04-12', 'CERT-TKD-HV05-00', 0, 'Khởi tạo Đai Trắng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student5@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-07-15', 'CERT-TKD-HV05-01', 1, 'Đạt Đai Vàng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 2
WHERE u.email = 'student5@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-08-20', 'CERT-VVN-HV06-01', 1, 'Khởi tạo Lam đai tự vệ Vovinam'
FROM users u JOIN martial_arts ma ON ma.code = 'VVN' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student6@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-02-01', 'CERT-TKD-HV11-01', 0, 'Khởi tạo Đai Trắng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student11@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-06-10', 'CERT-TKD-HV11-02', 1, 'Đạt Đai Vàng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 2
WHERE u.email = 'student11@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-08-15', 'CERT-TKD-HV12-01', 1, 'Khởi tạo Đai Trắng Taekwondo'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student12@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-07-01', 'CERT-VVN-HV13-01', 1, 'Khởi tạo Lam đai tự vệ Vovinam'
FROM users u JOIN martial_arts ma ON ma.code = 'VVN' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student13@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-11-01', 'CERT-TKD-HV14-01', 1, 'Khởi tạo Đai Trắng Taekwondo thiếu nhi'
FROM users u JOIN martial_arts ma ON ma.code = 'TKD' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student14@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-06-15', 'CERT-VVN-HV15-01', 0, 'Khởi tạo Lam đai tự vệ Vovinam'
FROM users u JOIN martial_arts ma ON ma.code = 'VVN' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 1
WHERE u.email = 'student15@lacviet.vn'
UNION ALL
SELECT u.id, br.id, '2026-09-28', 'CERT-VVN-HV15-02', 1, 'Đạt Lam đai Vovinam trước khi lên lớp Chiến lược'
FROM users u JOIN martial_arts ma ON ma.code = 'VVN' JOIN belt_ranks br ON br.martial_art_id = ma.id AND br.level_order = 2
WHERE u.email = 'student15@lacviet.vn';

-- -----------------------------------------------------------------------------
-- 3.13. 11 Lớp học cố định (martial_classes — 10 lớp mở/đang học + 1 bản nháp, chuẩn 3NF)
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'TKD-CB-T246', 'Taekwondo Cơ Bản Tối 2-4-6', ma.id, ip.id, rm.id,
       'BEGINNER', minb.id, maxb.id, 25, '2026-01-15', '2027-03-31', 'IN_PROGRESS',
       'Lớp nền tảng Taekwondo dành cho người mới nhập môn, rèn tấn pháp, đòn đá cơ bản và bài quyền số 1-2.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
JOIN training_rooms rm ON rm.code = 'FLOOR-A'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 1
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 2
WHERE ma.code = 'TKD';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'TKD-NC-T357', 'Taekwondo Nâng Cao Tối 3-5-7', ma.id, ip.id, rm.id,
       'INTERMEDIATE', minb.id, maxb.id, 20, '2026-10-01', '2027-03-31', 'IN_PROGRESS',
       'Lớp nâng cao đòn đá xoay, đối kháng tốc độ và luyện thi lên Đai Xanh / Đai Đỏ cùng Võ sư sáng lập.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV001'
JOIN training_rooms rm ON rm.code = 'FLOOR-A'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 2
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 4
WHERE ma.code = 'TKD';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'TKD-SN-T7CN', 'Taekwondo Thiếu Nhi Sáng Cuối Tuần', ma.id, ip.id, rm.id,
       'BEGINNER', minb.id, maxb.id, 20, '2026-10-01', '2027-04-30', 'OPEN',
       'Rèn thể lực, kỷ luật võ đạo và phản xạ linh hoạt vào sáng Thứ 7 & Chủ Nhật.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
JOIN training_rooms rm ON rm.code = 'FLOOR-A'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 1
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 3
WHERE ma.code = 'TKD';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'VVN-CB-T357', 'Vovinam Tự Vệ Tối 3-5-7', ma.id, ip.id, rm.id,
       'BEGINNER', minb.id, maxb.id, 25, '2026-08-01', '2027-03-31', 'IN_PROGRESS',
       'Nhập môn Việt Võ Đạo: khóa gỡ tự vệ, té ngã an toàn và nhập môn quyền.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
JOIN training_rooms rm ON rm.code = 'FLOOR-B'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 1
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 2
WHERE ma.code = 'VVN';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'VVN-NC-T246', 'Vovinam Chiến Lược Tối 2-4', ma.id, ip.id, rm.id,
       'INTERMEDIATE', minb.id, maxb.id, 20, '2026-10-01', '2027-04-30', 'OPEN',
       'Nâng cao chiến lược phản đòn, đòn chân tấn công và đối luyện bài bản.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV006'
JOIN training_rooms rm ON rm.code = 'FLOOR-B'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 2
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 3
WHERE ma.code = 'VVN';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'BOX-CB-T246', 'Boxing Nền Tảng Tối 2-4-6', ma.id, ip.id, rm.id,
       'BEGINNER', NULL, NULL, 16, '2026-09-01', '2027-03-31', 'IN_PROGRESS',
       'Chuẩn hóa kỹ thuật Jab-Cross-Hook-Uppercut, di chuyển footwork và rèn thể lực bao cát (không dùng thang đai).'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV003'
JOIN training_rooms rm ON rm.code = 'RING-01'
WHERE ma.code = 'BOXING';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'BOX-SP-T357', 'Boxing Đối Kháng Tối 3-5', ma.id, ip.id, rm.id,
       'ADVANCED', NULL, NULL, 12, '2026-10-01', '2027-04-30', 'OPEN',
       'Luyện tập sparring có bảo hộ, né đòn phản công và chiến thuật thi đấu trên đài 6x6m.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV003'
JOIN training_rooms rm ON rm.code = 'RING-01'
WHERE ma.code = 'BOXING';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'MMA-ALL-T246', 'MMA Tổng Hợp Thực Chiến Tối 2-4', ma.id, ip.id, rm.id,
       'ALL_LEVELS', NULL, NULL, 16, '2026-10-15', '2027-05-15', 'OPEN',
       'Kết hợp đánh đứng (striking), vật kiểm soát và thoát khóa địa chiến phù hợp nhiều thể trạng.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV003'
JOIN training_rooms rm ON rm.code = 'RING-01'
WHERE ma.code = 'MMA';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'SAN-CB-T246', 'Sanda Tán Thủ Tối 2-4-6', ma.id, ip.id, rm.id,
       'BEGINNER', NULL, NULL, 18, '2026-11-15', '2027-05-15', 'OPEN',
       'Lớp Tán thủ Sanda tối trong tuần: kỹ thuật đấm đá phối hợp, bắt chân quật ngã và thể lực thực chiến.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV005'
JOIN training_rooms rm ON rm.code = 'FLOOR-B'
WHERE ma.code = 'SANDA';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'SAN-CB-T7CN', 'Sanda Tán Thủ Sáng Cuối Tuần', ma.id, ip.id, rm.id,
       'BEGINNER', NULL, NULL, 18, '2026-11-15', '2027-05-15', 'OPEN',
       'Tán thủ đối kháng hiện đại kết hợp đấm, đá và kỹ thuật bắt chân quật ngã.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV005'
JOIN training_rooms rm ON rm.code = 'FLOOR-B'
WHERE ma.code = 'SANDA';

INSERT IGNORE INTO martial_classes (
    class_code, name, martial_art_id, instructor_profile_id, room_id,
    skill_level, min_belt_rank_id, max_belt_rank_id, max_students,
    start_date, end_date, status, description
)
SELECT 'TKD-DRAFT-01', 'Taekwondo Khóa Mùa Xuân (Bản nháp)', ma.id, ip.id, rm.id,
       'ALL_LEVELS', minb.id, maxb.id, 20, '2027-01-05', '2027-06-30', 'DRAFT',
       'Lớp dự kiến mở đầu năm mới — dùng để Admin kiểm thử cấu hình lịch tuần và sinh buổi học.'
FROM martial_arts ma
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV001'
JOIN training_rooms rm ON rm.code = 'FLOOR-B'
JOIN belt_ranks minb ON minb.martial_art_id = ma.id AND minb.level_order = 1
JOIN belt_ranks maxb ON maxb.martial_art_id = ma.id AND maxb.level_order = 5
WHERE ma.code = 'TKD';

-- -----------------------------------------------------------------------------
-- 3.14. 25 Khung lịch học cố định tuần (class_schedules — 10 lớp mở, 0 trùng lịch BR-002)
-- -----------------------------------------------------------------------------
INSERT INTO class_schedules (martial_class_id, day_of_week, start_time, end_time, room_id)
SELECT mc.id, v.dow, v.st, v.et, NULL
FROM martial_classes mc
JOIN (
    SELECT 'TKD-CB-T246' AS code, 1 AS dow, '18:00:00' AS st, '19:30:00' AS et
    UNION ALL SELECT 'TKD-CB-T246', 3, '18:00:00', '19:30:00'
    UNION ALL SELECT 'TKD-CB-T246', 5, '18:00:00', '19:30:00'
    UNION ALL SELECT 'TKD-NC-T357', 2, '18:00:00', '19:30:00'
    UNION ALL SELECT 'TKD-NC-T357', 4, '18:00:00', '19:30:00'
    UNION ALL SELECT 'TKD-NC-T357', 6, '18:00:00', '19:30:00'
    UNION ALL SELECT 'TKD-SN-T7CN', 6, '08:30:00', '10:00:00'
    UNION ALL SELECT 'TKD-SN-T7CN', 7, '08:30:00', '10:00:00'
    UNION ALL SELECT 'VVN-CB-T357', 2, '18:00:00', '19:30:00'
    UNION ALL SELECT 'VVN-CB-T357', 4, '18:00:00', '19:30:00'
    UNION ALL SELECT 'VVN-CB-T357', 6, '18:00:00', '19:30:00'
    UNION ALL SELECT 'VVN-NC-T246', 1, '19:45:00', '21:15:00'
    UNION ALL SELECT 'VVN-NC-T246', 3, '19:45:00', '21:15:00'
    UNION ALL SELECT 'BOX-CB-T246', 1, '18:00:00', '19:30:00'
    UNION ALL SELECT 'BOX-CB-T246', 3, '18:00:00', '19:30:00'
    UNION ALL SELECT 'BOX-CB-T246', 5, '18:00:00', '19:30:00'
    UNION ALL SELECT 'BOX-SP-T357', 2, '18:00:00', '19:30:00'
    UNION ALL SELECT 'BOX-SP-T357', 4, '18:00:00', '19:30:00'
    UNION ALL SELECT 'MMA-ALL-T246', 1, '19:45:00', '21:15:00'
    UNION ALL SELECT 'MMA-ALL-T246', 3, '19:45:00', '21:15:00'
    UNION ALL SELECT 'SAN-CB-T246', 1, '18:00:00', '19:30:00'
    UNION ALL SELECT 'SAN-CB-T246', 3, '18:00:00', '19:30:00'
    UNION ALL SELECT 'SAN-CB-T246', 5, '18:00:00', '19:30:00'
    UNION ALL SELECT 'SAN-CB-T7CN', 6, '09:00:00', '10:30:00'
    UNION ALL SELECT 'SAN-CB-T7CN', 7, '09:00:00', '10:30:00'
) v ON mc.class_code = v.code
WHERE NOT EXISTS (
    SELECT 1 FROM class_schedules cs
    WHERE cs.martial_class_id = mc.id
      AND cs.day_of_week = v.dow
      AND cs.start_time = v.st
);

-- -----------------------------------------------------------------------------
-- 3.15. Buổi học thực tế (class_sessions — đã kiểm chứng 0 xung đột BR-002)
-- (a) Các buổi trọng điểm có chủ đề, dạy thay (HLV001) & buổi bảo trì CANCELLED
-- -----------------------------------------------------------------------------
INSERT INTO class_sessions (
    martial_class_id, instructor_profile_id, room_id,
    session_date, start_time, end_time, topic, status, notes
)
SELECT mc.id, ip.id, mc.room_id, v.sdate, v.st, v.et, v.topic, v.status, v.notes
FROM (
    SELECT 'TKD-CB-T246' AS code, 'HLV002' AS hlv, '2026-08-31' AS sdate, '18:00:00' AS st, '19:30:00' AS et,
           'Buổi nhập môn & tập thử Taekwondo cuối tháng 8' AS topic, 'COMPLETED' AS status, NULL AS notes
    UNION ALL SELECT 'BOX-CB-T246', 'HLV003', '2026-09-14', '18:00:00', '19:30:00',
           'Làm quen tư thế thủ & bước chân Boxing cơ bản', 'COMPLETED', NULL
    UNION ALL SELECT 'TKD-CB-T246', 'HLV002', '2026-12-02', '18:00:00', '19:30:00',
           'Tấn pháp cơ bản & đá thẳng trước', 'COMPLETED', NULL
    UNION ALL SELECT 'TKD-CB-T246', 'HLV002', '2026-12-04', '18:00:00', '19:30:00',
           'Bài quyền số 1 (Taegeuk Il Jang)', 'COMPLETED', 'Lớp tập trung tốt'
    UNION ALL SELECT 'TKD-CB-T246', 'HLV001', '2026-12-07', '18:00:00', '19:30:00',
           'Đá vòng cầu & phản xạ mục tiêu', 'COMPLETED', 'Võ sư Phạm Phi Long dạy thay buổi Thứ 2'
    UNION ALL SELECT 'TKD-CB-T246', 'HLV002', '2026-12-09', '18:00:00', '19:30:00',
           'Phối hợp đòn tay - chân cơ bản', 'SCHEDULED', NULL
    UNION ALL SELECT 'TKD-CB-T246', 'HLV002', '2026-12-11', '18:00:00', '19:30:00',
           'Ôn tập cuối tuần & thể lực', 'SCHEDULED', NULL

    UNION ALL SELECT 'TKD-NC-T357', 'HLV001', '2026-12-03', '18:00:00', '19:30:00',
           'Đá xoay 360 độ, kiểm tra lên Đai Xanh cuối buổi', 'COMPLETED', NULL
    UNION ALL SELECT 'TKD-NC-T357', 'HLV001', '2026-12-05', '18:00:00', '19:30:00',
           'Đối kháng kỹ thuật có giáp điện tử', 'COMPLETED', NULL
    UNION ALL SELECT 'TKD-NC-T357', 'HLV001', '2026-12-08', '18:00:00', '19:30:00',
           'Bài quyền số 4 & ứng dụng tự vệ', 'SCHEDULED', NULL
    UNION ALL SELECT 'TKD-NC-T357', 'HLV001', '2026-12-10', '18:00:00', '19:30:00',
           'Chiến thuật đánh điểm đối kháng', 'SCHEDULED', NULL

    UNION ALL SELECT 'VVN-CB-T357', 'HLV002', '2026-12-03', '18:00:00', '19:30:00',
           'Kỹ thuật té ngã an toàn & khóa gỡ nắm cổ tay', 'COMPLETED', NULL
    UNION ALL SELECT 'VVN-CB-T357', 'HLV002', '2026-12-05', '18:00:00', '19:30:00',
           'Chiến lược phản đòn số 1-3', 'COMPLETED', NULL
    UNION ALL SELECT 'VVN-CB-T357', 'HLV002', '2026-12-08', '18:00:00', '19:30:00',
           'Nhập môn quyền Vovinam phần 1', 'SCHEDULED', NULL
    UNION ALL SELECT 'VVN-CB-T357', 'HLV002', '2026-12-10', '18:00:00', '19:30:00',
           'Bảo trì hệ thống chiếu sáng sàn B', 'CANCELLED', 'Hủy buổi do bảo trì điện định kỳ'

    UNION ALL SELECT 'BOX-CB-T246', 'HLV003', '2026-12-02', '18:00:00', '19:30:00',
           'Tư thế thủ, Jab-Cross & di chuyển tiến lùi', 'COMPLETED', NULL
    UNION ALL SELECT 'BOX-CB-T246', 'HLV003', '2026-12-04', '18:00:00', '19:30:00',
           'Combo Hook-Uppercut trên bao cát nặng', 'COMPLETED', NULL
    UNION ALL SELECT 'BOX-CB-T246', 'HLV003', '2026-12-07', '18:00:00', '19:30:00',
           'Kỹ thuật Slip & Roll né đòn', 'COMPLETED', NULL
    UNION ALL SELECT 'BOX-CB-T246', 'HLV003', '2026-12-09', '18:00:00', '19:30:00',
           'Đánh đích Padwork 5 hiệp cường độ cao', 'SCHEDULED', NULL

    UNION ALL SELECT 'MMA-ALL-T246', 'HLV003', '2026-12-07', '19:45:00', '21:15:00',
           'Chuyển trạng thái Striking sang Takedown', 'COMPLETED', NULL
    UNION ALL SELECT 'MMA-ALL-T246', 'HLV003', '2026-12-09', '19:45:00', '21:15:00',
           'Kiểm soát vị trí Guard & thoát khóa', 'SCHEDULED', NULL

    UNION ALL SELECT 'SAN-CB-T7CN', 'HLV005', '2026-12-06', '09:00:00', '10:30:00',
           'Đấm đá kết hợp & bắt chân quật ngã cơ bản', 'COMPLETED', NULL
) v
JOIN martial_classes mc ON mc.class_code = v.code
JOIN instructor_profiles ip ON ip.instructor_code = v.hlv
WHERE NOT EXISTS (
    SELECT 1 FROM class_sessions s
    WHERE s.martial_class_id = mc.id
      AND s.session_date = v.sdate
      AND s.start_time = v.st
);

-- (b) Lịch sử buổi học COMPLETED của TKD-CB-T246, TKD-NC-T357, VVN-CB-T357, BOX-CB-T246, VVN-NC-T246, SAN-CB-T246 & TKD-SN-T7CN
-- Bảo đảm đầy đủ lịch sử tích lũy điểm danh cho học viên đủ điều kiện lên đai (BR-009) & đánh giá lớp nhóm >= 3 buổi (BR-011)
INSERT INTO class_sessions (
    martial_class_id, instructor_profile_id, room_id,
    session_date, start_time, end_time, topic, status, notes
)
WITH RECURSIVE hist_dates AS (
    SELECT DATE('2026-07-20') AS dt
    UNION ALL
    SELECT DATE_ADD(dt, INTERVAL 1 DAY) FROM hist_dates WHERE dt < DATE('2026-12-06')
)
SELECT mc.id, mc.instructor_profile_id, COALESCE(csch.room_id, mc.room_id),
       hd.dt, csch.start_time, csch.end_time,
       CONCAT('Buổi rèn luyện định kỳ — ', mc.name), 'COMPLETED', NULL
FROM hist_dates hd
JOIN class_schedules csch ON csch.day_of_week = WEEKDAY(hd.dt) + 1
JOIN martial_classes mc ON mc.id = csch.martial_class_id
WHERE (
        (mc.class_code = 'TKD-CB-T246' AND hd.dt BETWEEN '2026-07-20' AND '2026-11-30')
     OR (mc.class_code = 'TKD-NC-T357' AND hd.dt BETWEEN '2026-11-10' AND '2026-12-05')
     OR (mc.class_code = 'VVN-CB-T357' AND hd.dt BETWEEN '2026-09-15' AND '2026-12-01')
     OR (mc.class_code = 'BOX-CB-T246' AND hd.dt BETWEEN '2026-11-02' AND '2026-11-30')
     OR (mc.class_code = 'VVN-NC-T246' AND hd.dt BETWEEN '2026-11-02' AND '2026-12-02')
     OR (mc.class_code = 'SAN-CB-T246' AND hd.dt BETWEEN '2026-11-16' AND '2026-12-04')
     OR (mc.class_code = 'TKD-SN-T7CN' AND hd.dt BETWEEN '2026-11-07' AND '2026-12-06')
)
  AND NOT EXISTS (
      SELECT 1 FROM class_sessions s
      WHERE s.martial_class_id = mc.id
        AND s.session_date = hd.dt
        AND s.start_time = csch.start_time
  );

-- (c) Sinh đầy đủ lịch SCHEDULED sắp tới (08/12/2026–10/01/2027) cho toàn bộ 10 lớp mở (đủ 5 bộ môn, 0 xung đột)
INSERT INTO class_sessions (
    martial_class_id, instructor_profile_id, room_id,
    session_date, start_time, end_time, topic, status, notes
)
WITH RECURSIVE dec_dates AS (
    SELECT DATE('2026-12-08') AS dt
    UNION ALL
    SELECT DATE_ADD(dt, INTERVAL 1 DAY) FROM dec_dates WHERE dt < DATE('2027-01-10')
)
SELECT mc.id, mc.instructor_profile_id, COALESCE(csch.room_id, mc.room_id),
       dd.dt, csch.start_time, csch.end_time,
       CONCAT('Buổi tập theo giáo án — ', mc.name), 'SCHEDULED', NULL
FROM dec_dates dd
JOIN class_schedules csch ON csch.day_of_week = WEEKDAY(dd.dt) + 1
JOIN martial_classes mc ON mc.id = csch.martial_class_id
WHERE mc.status IN ('OPEN', 'IN_PROGRESS')
  AND NOT EXISTS (
      SELECT 1 FROM class_sessions s
      WHERE s.martial_class_id = mc.id
        AND s.session_date = dd.dt
        AND s.start_time = csch.start_time
  );

-- -----------------------------------------------------------------------------
-- 3.16. 27 Ghi danh học viên (enrollments — đủ 6 trạng thái & phủ đủ 10 lớp mở + gói 1-1)
-- -----------------------------------------------------------------------------
INSERT INTO enrollments (
    student_profile_id, tuition_package_id, martial_class_id, preferred_instructor_id,
    start_date, end_date, total_sessions, remaining_sessions,
    status, pause_start_date, pause_end_date, pause_count, created_by_user_id
)
SELECT sp.id, tp.id, mc.id, pi.id,
       v.sdate, v.edate, v.tot_s, v.rem_s,
       v.st, v.pstart, v.pend, v.pcnt, u.id
FROM (
    SELECT 'HV20260001' AS scode, 'PKG-GRP-3M' AS pcode, 'TKD-NC-T357' AS ccode, NULL AS hlv,
           '2026-10-01' AS sdate, '2026-12-30' AS edate, NULL AS tot_s, NULL AS rem_s,
           'ACTIVE' AS st, NULL AS pstart, NULL AS pend, 0 AS pcnt, 'staff@lacviet.vn' AS actor
    UNION ALL SELECT 'HV20260001', 'PKG-PT-10', NULL, 'HLV001',
           '2026-11-01', '2027-01-30', 10, 8, 'ACTIVE', NULL, NULL, 0, 'student1@lacviet.vn'
    UNION ALL SELECT 'HV20260002', 'PKG-GRP-3M', 'VVN-CB-T357', NULL,
           '2026-10-01', '2026-12-30', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260003', 'PKG-TKD-BASIC', 'TKD-CB-T246', NULL,
           '2026-10-15', '2026-12-14', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260004', 'PKG-GRP-1M', 'TKD-CB-T246', NULL,
           '2026-11-20', '2026-12-20', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'student4@lacviet.vn'
    UNION ALL SELECT 'HV20260005', 'PKG-GRP-1M', 'TKD-NC-T357', NULL,
           '2026-11-15', '2026-12-15', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260006', 'PKG-GRP-3M', 'VVN-CB-T357', NULL,
           '2026-10-01', '2026-12-30', NULL, NULL, 'PAUSED', '2026-12-01', '2026-12-15', 1, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260007', 'PKG-GRP-3M', 'BOX-CB-T246', NULL,
           '2026-10-01', '2026-12-30', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260008', 'PKG-GRP-1M', 'BOX-CB-T246', NULL,
           '2026-11-20', '2026-12-20', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'student8@lacviet.vn'
    UNION ALL SELECT 'HV20260007', 'PKG-GRP-1M', 'MMA-ALL-T246', NULL,
           '2026-11-25', '2026-12-25', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260009', 'PKG-GRP-1M', 'MMA-ALL-T246', NULL,
           '2026-12-05', '2027-01-04', NULL, NULL, 'PENDING_PAYMENT', NULL, NULL, 0, 'student9@lacviet.vn'
    UNION ALL SELECT 'HV20260010', 'PKG-GRP-1M', 'SAN-CB-T7CN', NULL,
           '2026-12-05', '2027-01-04', NULL, NULL, 'PENDING_PAYMENT', NULL, NULL, 0, 'student10@lacviet.vn'
    UNION ALL SELECT 'HV20260003', 'PKG-PT-10', NULL, 'HLV001',
           '2026-12-05', '2027-03-05', 10, 10, 'PENDING_PAYMENT', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260004', 'PKG-GRP-1M', 'BOX-CB-T246', NULL,
           '2026-11-01', '2026-12-01', NULL, NULL, 'CANCELLED', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260011', 'PKG-GRP-3M', 'TKD-NC-T357', NULL,
           '2026-10-01', '2026-12-30', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260012', 'PKG-TKD-BASIC', 'TKD-CB-T246', NULL,
           '2026-10-20', '2026-12-20', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260013', 'PKG-GRP-3M', 'VVN-CB-T357', NULL,
           '2026-10-01', '2026-12-30', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260001', 'PKG-GRP-1M', 'SAN-CB-T246', NULL,
           '2026-12-07', '2027-01-06', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'student1@lacviet.vn'
    UNION ALL SELECT 'HV20260017', 'PKG-GRP-3M', 'SAN-CB-T7CN', NULL,
           '2026-12-06', '2027-03-06', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'student17@lacviet.vn'
    UNION ALL SELECT 'HV20260016', 'PKG-GRP-1M', 'BOX-SP-T357', NULL,
           '2026-12-07', '2027-01-06', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'student16@lacviet.vn'
    UNION ALL SELECT 'HV20260014', 'PKG-TKD-BASIC', 'TKD-SN-T7CN', NULL,
           '2026-11-01', '2026-12-31', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260015', 'PKG-GRP-3M', 'VVN-NC-T246', NULL,
           '2026-10-05', '2027-01-03', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260016', 'PKG-GRP-3M', 'SAN-CB-T246', NULL,
           '2026-11-16', '2027-02-14', NULL, NULL, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260017', 'PKG-PT-10', NULL, 'HLV004',
           '2026-10-10', '2027-01-08', 10, 7, 'ACTIVE', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260015', 'PKG-GRP-1M', 'VVN-CB-T357', NULL,
           '2026-09-01', '2026-10-01', NULL, NULL, 'EXPIRED', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260008', 'PKG-PT-10', NULL, 'HLV003',
           '2026-09-10', '2026-12-09', 10, 0, 'COMPLETED', NULL, NULL, 0, 'staff@lacviet.vn'
    UNION ALL SELECT 'HV20260012', 'PKG-GRP-1M', 'TKD-SN-T7CN', NULL,
           '2026-11-28', '2026-12-28', NULL, NULL, 'CANCELLED', NULL, NULL, 0, 'staff@lacviet.vn'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN tuition_packages tp ON tp.code = v.pcode
LEFT JOIN martial_classes mc ON mc.class_code = v.ccode
LEFT JOIN instructor_profiles pi ON pi.instructor_code = v.hlv
JOIN users u ON u.email = v.actor
WHERE NOT EXISTS (
    SELECT 1 FROM enrollments e
    WHERE e.student_profile_id = sp.id
      AND e.tuition_package_id = tp.id
      AND e.start_date = v.sdate
      AND ((e.martial_class_id IS NULL AND mc.id IS NULL) OR e.martial_class_id = mc.id)
);

-- -----------------------------------------------------------------------------
-- 3.17. 27 Hóa đơn ghi danh thu 1 lần (invoices — gắn 1-1 với 27 enrollments, chuẩn XOR BR-014)
-- Có created_at tường minh để biểu đồ doanh thu theo tháng & quy tắc hoàn tiền 7 ngày (BR-015) chạy chính xác
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO invoices (
    invoice_code, student_profile_id, enrollment_id, private_session_id,
    subtotal_amount, discount_amount, total_amount, status, due_date, issued_by_user_id, notes, created_at, updated_at
)
SELECT v.inv_code, e.student_profile_id, e.id, NULL,
       tp.price, v.disc, (tp.price - v.disc), v.inv_status, v.due_dt, issuer.id, v.notes, v.cat, v.cat
FROM (
    SELECT 'INV-202612-0001' AS inv_code, 'HV20260001' AS scode, 'PKG-GRP-3M' AS pcode, 'TKD-NC-T357' AS ccode, '2026-10-01' AS sdate,
           0.00 AS disc, 'PAID' AS inv_status, '2026-10-04 23:59:59' AS due_dt, 'staff@lacviet.vn' AS iss, 'Thu học phí quý IV' AS notes, '2026-10-01 17:35:00' AS cat
    UNION ALL SELECT 'INV-202612-0002', 'HV20260001', 'PKG-PT-10', NULL, '2026-11-01',
           200000.00, 'PAID', '2026-11-04 23:59:59', 'staff@lacviet.vn', 'Ưu đãi học viên cũ 200k', '2026-11-01 14:10:00'
    UNION ALL SELECT 'INV-202612-0003', 'HV20260002', 'PKG-GRP-3M', 'VVN-CB-T357', '2026-10-01',
           0.00, 'PAID', '2026-10-04 23:59:59', 'staff@lacviet.vn', NULL, '2026-10-01 18:00:00'
    UNION ALL SELECT 'INV-202612-0004', 'HV20260003', 'PKG-TKD-BASIC', 'TKD-CB-T246', '2026-10-15',
           100000.00, 'PAID', '2026-10-18 23:59:59', 'staff@lacviet.vn', 'Ưu đãi đăng ký sớm', '2026-10-15 16:25:00'
    UNION ALL SELECT 'INV-202612-0005', 'HV20260004', 'PKG-GRP-1M', 'TKD-CB-T246', '2026-11-20',
           0.00, 'PAID', '2026-11-23 23:59:59', 'student4@lacviet.vn', 'Đăng ký trực tuyến', '2026-11-20 19:50:00'
    UNION ALL SELECT 'INV-202612-0006', 'HV20260005', 'PKG-GRP-1M', 'TKD-NC-T357', '2026-11-15',
           0.00, 'PAID', '2026-11-18 23:59:59', 'staff@lacviet.vn', NULL, '2026-11-15 18:55:00'
    UNION ALL SELECT 'INV-202612-0007', 'HV20260006', 'PKG-GRP-3M', 'VVN-CB-T357', '2026-10-01',
           0.00, 'PAID', '2026-10-04 23:59:59', 'staff@lacviet.vn', 'Đang bảo lưu 14 ngày', '2026-10-01 15:15:00'
    UNION ALL SELECT 'INV-202612-0008', 'HV20260007', 'PKG-GRP-3M', 'BOX-CB-T246', '2026-10-01',
           150000.00, 'PAID', '2026-10-04 23:59:59', 'staff@lacviet.vn', 'Ưu đãi học viên mới', '2026-10-01 17:50:00'
    UNION ALL SELECT 'INV-202612-0009', 'HV20260008', 'PKG-GRP-1M', 'BOX-CB-T246', '2026-11-20',
           0.00, 'PAID', '2026-11-23 23:59:59', 'student8@lacviet.vn', NULL, '2026-11-20 11:40:00'
    UNION ALL SELECT 'INV-202612-0010', 'HV20260007', 'PKG-GRP-1M', 'MMA-ALL-T246', '2026-11-25',
           50000.00, 'PAID', '2026-11-28 23:59:59', 'staff@lacviet.vn', 'Ưu đãi đăng ký môn thứ 2', '2026-11-25 18:15:00'
    UNION ALL SELECT 'INV-202612-0011', 'HV20260009', 'PKG-GRP-1M', 'MMA-ALL-T246', '2026-12-05',
           0.00, 'UNPAID', '2026-12-15 23:59:59', 'student9@lacviet.vn', 'Chờ đối soát chuyển khoản', '2026-12-05 16:00:00'
    UNION ALL SELECT 'INV-202612-0012', 'HV20260010', 'PKG-GRP-1M', 'SAN-CB-T7CN', '2026-12-05',
           0.00, 'UNPAID', '2026-12-15 23:59:59', 'student10@lacviet.vn', 'Chờ thanh toán học phí', '2026-12-05 17:15:00'
    UNION ALL SELECT 'INV-202612-0013', 'HV20260003', 'PKG-PT-10', NULL, '2026-12-05',
           0.00, 'UNPAID', '2026-12-15 23:59:59', 'staff@lacviet.vn', 'Ghi danh tại quầy — hẹn đóng tuần này', '2026-12-05 18:30:00'
    UNION ALL SELECT 'INV-202612-0014', 'HV20260004', 'PKG-GRP-1M', 'BOX-CB-T246', '2026-11-01',
           0.00, 'REFUNDED', '2026-11-04 23:59:59', 'staff@lacviet.vn', 'Hoàn tiền (595,000 đ): Học viên chuyển hẳn sang Taekwondo', '2026-11-01 17:05:00'
    UNION ALL SELECT 'INV-202612-0015', 'HV20260011', 'PKG-GRP-3M', 'TKD-NC-T357', '2026-10-01',
           0.00, 'PAID', '2026-10-04 23:59:59', 'staff@lacviet.vn', 'Thu học phí quý IV — lớp Taekwondo Nâng Cao', '2026-10-01 18:05:00'
    UNION ALL SELECT 'INV-202612-0016', 'HV20260012', 'PKG-TKD-BASIC', 'TKD-CB-T246', '2026-10-20',
           0.00, 'PAID', '2026-10-23 23:59:59', 'staff@lacviet.vn', 'Thu học phí khóa Taekwondo Nhập Môn', '2026-10-20 17:40:00'
    UNION ALL SELECT 'INV-202612-0017', 'HV20260013', 'PKG-GRP-3M', 'VVN-CB-T357', '2026-10-01',
           0.00, 'PAID', '2026-10-04 23:59:59', 'staff@lacviet.vn', 'Thu học phí quý IV — lớp Vovinam Tự Vệ', '2026-10-01 18:10:00'
    UNION ALL SELECT 'INV-202612-0018', 'HV20260001', 'PKG-GRP-1M', 'SAN-CB-T246', '2026-12-07',
           0.00, 'PAID', DATE_ADD(NOW(), INTERVAL 1 DAY), 'student1@lacviet.vn', 'Đăng ký mới lớp Sanda tối 2-4-6 (chưa tham gia điểm danh — đủ điều kiện demo hoàn tiền 70%)', DATE_SUB(NOW(), INTERVAL 2 DAY)
    UNION ALL SELECT 'INV-202612-0019', 'HV20260017', 'PKG-GRP-3M', 'SAN-CB-T7CN', '2026-12-06',
           0.00, 'PAID', NOW(), 'student17@lacviet.vn', 'Đăng ký mới gói 3 tháng Sanda cuối tuần (chưa điểm danh — đủ điều kiện demo hoàn tiền 70%)', DATE_SUB(NOW(), INTERVAL 3 DAY)
    UNION ALL SELECT 'INV-202612-0020', 'HV20260016', 'PKG-GRP-1M', 'BOX-SP-T357', '2026-12-07',
           0.00, 'PAID', DATE_ADD(NOW(), INTERVAL 1 DAY), 'student16@lacviet.vn', 'Đăng ký mới lớp Boxing Đối Kháng (đang có yêu cầu hoàn tiền chờ duyệt)', DATE_SUB(NOW(), INTERVAL 2 DAY)
    UNION ALL SELECT 'INV-202612-0021', 'HV20260014', 'PKG-TKD-BASIC', 'TKD-SN-T7CN', '2026-11-01',
           0.00, 'PAID', '2026-11-04 23:59:59', 'staff@lacviet.vn', 'Thu học phí lớp Taekwondo Thiếu Nhi', '2026-11-01 09:00:00'
    UNION ALL SELECT 'INV-202612-0022', 'HV20260015', 'PKG-GRP-3M', 'VVN-NC-T246', '2026-10-05',
           0.00, 'PAID', '2026-10-08 23:59:59', 'staff@lacviet.vn', 'Thu học phí quý IV — lớp Vovinam Chiến Lược', '2026-10-05 19:20:00'
    UNION ALL SELECT 'INV-202612-0023', 'HV20260016', 'PKG-GRP-3M', 'SAN-CB-T246', '2026-11-16',
           0.00, 'PAID', '2026-11-19 23:59:59', 'staff@lacviet.vn', 'Thu học phí 3 tháng lớp Sanda Tán Thủ', '2026-11-16 17:45:00'
    UNION ALL SELECT 'INV-202612-0024', 'HV20260017', 'PKG-PT-10', NULL, '2026-10-10',
           0.00, 'PAID', '2026-10-13 23:59:59', 'staff@lacviet.vn', 'Gói kèm riêng 1-1 MMA (10 buổi — HLV Cấn Tuấn Anh)', '2026-10-10 10:15:00'
    UNION ALL SELECT 'INV-202612-0025', 'HV20260015', 'PKG-GRP-1M', 'VVN-CB-T357', '2026-09-01',
           0.00, 'PAID', '2026-09-04 23:59:59', 'staff@lacviet.vn', 'Gói 1 tháng Vovinam tháng 9 (đã hết hạn)', '2026-09-01 18:00:00'
    UNION ALL SELECT 'INV-202612-0026', 'HV20260008', 'PKG-PT-10', NULL, '2026-09-10',
           0.00, 'PAID', '2026-09-13 23:59:59', 'staff@lacviet.vn', 'Gói kèm riêng 1-1 Boxing (đã hoàn tất 10/10 buổi)', '2026-09-10 14:30:00'
    UNION ALL SELECT 'INV-202612-0027', 'HV20260012', 'PKG-GRP-1M', 'TKD-SN-T7CN', '2026-11-28',
           0.00, 'CANCELLED', '2026-12-01 23:59:59', 'staff@lacviet.vn', 'Hủy do đăng ký nhầm lớp thiếu nhi', '2026-11-28 09:00:00'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN tuition_packages tp ON tp.code = v.pcode
LEFT JOIN martial_classes mc ON mc.class_code = v.ccode
JOIN enrollments e ON e.student_profile_id = sp.id
                  AND e.tuition_package_id = tp.id
                  AND e.start_date = v.sdate
                  AND ((e.martial_class_id IS NULL AND mc.id IS NULL) OR e.martial_class_id = mc.id)
JOIN users issuer ON issuer.email = v.iss;

-- Đồng bộ created_at cho các hóa đơn cũ nếu script chạy lại trên DB đã seed trước đó
SET @PREV_SAFE_INV = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE invoices SET created_at = '2026-10-01 17:35:00' WHERE invoice_code = 'INV-202612-0001' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-01 14:10:00' WHERE invoice_code = 'INV-202612-0002' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-01 18:00:00' WHERE invoice_code = 'INV-202612-0003' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-15 16:25:00' WHERE invoice_code = 'INV-202612-0004' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-20 19:50:00' WHERE invoice_code = 'INV-202612-0005' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-15 18:55:00' WHERE invoice_code = 'INV-202612-0006' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-01 15:15:00' WHERE invoice_code = 'INV-202612-0007' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-01 17:50:00' WHERE invoice_code = 'INV-202612-0008' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-20 11:40:00' WHERE invoice_code = 'INV-202612-0009' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-25 18:15:00' WHERE invoice_code = 'INV-202612-0010' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-12-05 16:00:00' WHERE invoice_code = 'INV-202612-0011' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-12-05 17:15:00' WHERE invoice_code = 'INV-202612-0012' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-12-05 18:30:00' WHERE invoice_code = 'INV-202612-0013' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-11-01 17:05:00' WHERE invoice_code = 'INV-202612-0014' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-01 18:05:00' WHERE invoice_code = 'INV-202612-0015' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-20 17:40:00' WHERE invoice_code = 'INV-202612-0016' AND created_at > '2026-12-08 00:00:00';
UPDATE invoices SET created_at = '2026-10-01 18:10:00' WHERE invoice_code = 'INV-202612-0017' AND created_at > '2026-12-08 00:00:00';

-- Giữ hóa đơn demo hoàn tiền nhóm luôn trong cửa sổ < 7 ngày nếu chưa xử lý hoàn tiền
UPDATE invoices SET created_at = DATE_SUB(NOW(), INTERVAL 2 DAY) WHERE invoice_code IN ('INV-202612-0018', 'INV-202612-0020') AND status = 'PAID';
UPDATE invoices SET created_at = DATE_SUB(NOW(), INTERVAL 3 DAY) WHERE invoice_code = 'INV-202612-0019' AND status = 'PAID';

SET SQL_SAFE_UPDATES = @PREV_SAFE_INV;

-- -----------------------------------------------------------------------------
-- 3.18. Giao dịch thanh toán (payments — CASH, BANK_TRANSFER)
-- -----------------------------------------------------------------------------
INSERT INTO payments (
    invoice_id, amount, payment_method, transaction_ref, paid_at, received_by_user_id, status, note
)
SELECT i.id, i.total_amount, v.pmethod, v.tref, v.paid_dt, recv.id, v.pstatus, v.pnote
FROM (
    SELECT 'INV-202612-0001' AS inv_code, 'CASH' AS pmethod, 'TXN-SEED-0001' AS tref, '2026-10-01 17:40:00' AS paid_dt, 'staff@lacviet.vn' AS recv, 'SUCCESS' AS pstatus, 'Thu đủ tiền mặt tại quầy' AS pnote
    UNION ALL SELECT 'INV-202612-0002', 'BANK_TRANSFER', 'TXN-SEED-0002', '2026-11-01 14:15:00', 'staff@lacviet.vn', 'SUCCESS', 'Chuyển khoản VCB đã đối soát'
    UNION ALL SELECT 'INV-202612-0003', 'BANK_TRANSFER', 'TXN-SEED-0003', '2026-10-01 18:05:00', 'staff@lacviet.vn', 'SUCCESS', 'Chuyển khoản đã đối soát tại bàn lễ tân'
    UNION ALL SELECT 'INV-202612-0004', 'CASH',          'TXN-SEED-0004', '2026-10-15 16:30:00', 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt'
    UNION ALL SELECT 'INV-202612-0005', 'BANK_TRANSFER', 'TXN-SEED-0005-FAIL', NULL,             NULL,            'FAILED',  'Giao dịch chuyển khoản lần 1 không khớp nội dung'
    UNION ALL SELECT 'INV-202612-0005', 'BANK_TRANSFER', 'TXN-SEED-0005-OK', '2026-11-20 20:10:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0006', 'BANK_TRANSFER', 'TXN-SEED-0006', '2026-11-15 19:00:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0007', 'BANK_TRANSFER', 'TXN-SEED-0007', '2026-10-01 15:20:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã nhận chuyển khoản'
    UNION ALL SELECT 'INV-202612-0008', 'CASH',          'TXN-SEED-0008', '2026-10-01 17:55:00', 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt tại quầy'
    UNION ALL SELECT 'INV-202612-0009', 'BANK_TRANSFER', 'TXN-SEED-0009', '2026-11-20 11:45:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0010', 'BANK_TRANSFER', 'TXN-SEED-0010', '2026-11-25 18:20:00', 'staff@lacviet.vn', 'SUCCESS', 'Xác nhận chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0011', 'BANK_TRANSFER', 'TXN-SEED-0011', NULL,                  NULL,            'PENDING', 'Học viên chuyển khoản — chờ đối soát'
    UNION ALL SELECT 'INV-202612-0014', 'CASH',          'TXN-SEED-0014', '2026-11-01 17:10:00', 'staff@lacviet.vn', 'REFUNDED','Đã hoàn 595,000 đ theo phê duyệt Admin'
    UNION ALL SELECT 'INV-202612-0015', 'BANK_TRANSFER', 'TXN-SEED-0015', '2026-10-01 18:10:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0016', 'CASH',          'TXN-SEED-0016', '2026-10-20 17:45:00', 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt tại quầy'
    UNION ALL SELECT 'INV-202612-0017', 'BANK_TRANSFER', 'TXN-SEED-0017', '2026-10-01 18:15:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0018', 'BANK_TRANSFER', 'TXN-SEED-0018', DATE_SUB(NOW(), INTERVAL 2 DAY), 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản lớp Sanda T246'
    UNION ALL SELECT 'INV-202612-0019', 'CASH',          'TXN-SEED-0019', DATE_SUB(NOW(), INTERVAL 3 DAY), 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt gói 3 tháng Sanda cuối tuần'
    UNION ALL SELECT 'INV-202612-0020', 'BANK_TRANSFER', 'TXN-SEED-0020', DATE_SUB(NOW(), INTERVAL 2 DAY), 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản lớp Boxing Đối Kháng'
    UNION ALL SELECT 'INV-202612-0021', 'CASH',          'TXN-SEED-0021', '2026-11-01 09:10:00', 'staff@lacviet.vn', 'SUCCESS', 'Phụ huynh đóng tiền mặt tại quầy'
    UNION ALL SELECT 'INV-202612-0022', 'BANK_TRANSFER', 'TXN-SEED-0022', '2026-10-05 19:25:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0023', 'BANK_TRANSFER', 'TXN-SEED-0023', '2026-11-16 17:50:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản thành công'
    UNION ALL SELECT 'INV-202612-0024', 'CASH',          'TXN-SEED-0024', '2026-10-10 10:20:00', 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt gói kèm 1-1 MMA'
    UNION ALL SELECT 'INV-202612-0025', 'CASH',          'TXN-SEED-0025', '2026-09-01 18:05:00', 'staff@lacviet.vn', 'SUCCESS', 'Thu đủ tiền mặt gói tháng 9'
    UNION ALL SELECT 'INV-202612-0026', 'BANK_TRANSFER', 'TXN-SEED-0026', '2026-09-10 14:35:00', 'staff@lacviet.vn', 'SUCCESS', 'Đã đối soát chuyển khoản gói 1-1 Boxing'
) v
JOIN invoices i ON i.invoice_code = v.inv_code
LEFT JOIN users recv ON recv.email = v.recv
WHERE NOT EXISTS (
    SELECT 1 FROM payments p WHERE p.transaction_ref = v.tref
);

-- Đồng bộ dữ liệu payments & invoices cũ nếu chạy lại Ctrl+Shift+Enter trên DB dev đã tồn tại từ trước
-- (Rút gọn PaymentMethod về 2 phương thức CASH / BANK_TRANSFER theo ADR-012)
SET @PREV_SAFE_PAY = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE payments
SET payment_method = 'BANK_TRANSFER'
WHERE payment_method NOT IN ('CASH', 'BANK_TRANSFER');

UPDATE payments
SET note = 'Chuyển khoản đã đối soát tại bàn lễ tân'
WHERE transaction_ref = 'TXN-SEED-0003' AND note LIKE '%VietQR%';

UPDATE payments
SET note = 'Giao dịch chuyển khoản lần 1 không khớp nội dung'
WHERE transaction_ref = 'TXN-SEED-0005-FAIL' AND (note LIKE '%VNPay%' OR note LIKE '%cổng%');

UPDATE payments
SET note = 'Đã đối soát chuyển khoản thành công'
WHERE transaction_ref IN ('TXN-SEED-0005-OK', 'TXN-SEED-0006', 'TXN-SEED-0009')
  AND (note LIKE '%VNPay%' OR note LIKE '%MoMo%' OR note LIKE '%VietQR%');

UPDATE payments
SET note = 'Xác nhận chuyển khoản thành công'
WHERE transaction_ref = 'TXN-SEED-0010' AND (note LIKE '%ZaloPay%' OR note LIKE '%MoMo%');

UPDATE payments
SET note = 'Học viên chuyển khoản — chờ đối soát'
WHERE transaction_ref = 'TXN-SEED-0011' AND note LIKE '%VietQR%';

UPDATE invoices
SET notes = 'Chờ đối soát chuyển khoản'
WHERE invoice_code = 'INV-202612-0011' AND notes LIKE '%VietQR%';

SET SQL_SAFE_UPDATES = @PREV_SAFE_PAY;

-- -----------------------------------------------------------------------------
-- 3.19. Bản ghi điểm danh (attendances — cho các buổi COMPLETED, chỉ điểm danh học viên ACTIVE)
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, v.astatus, v.checkin, v.anote, marker.id
FROM (
    SELECT 'TKD-CB-T246' AS ccode, '2026-12-02' AS sdate, 'HV20260003' AS scode, 'PRESENT' AS astatus, '2026-12-02 17:55:00' AS checkin, 'Đá thẳng dứt khoát, tấn đứng vững' AS anote, 'hlv.tkd@lacviet.vn' AS mk
    UNION ALL SELECT 'TKD-CB-T246', '2026-12-02', 'HV20260004', 'LATE',             '2026-12-02 18:12:00', 'Đi trễ 12 phút do kẹt xe, bù khởi động đầy đủ', 'hlv.tkd@lacviet.vn'
    UNION ALL SELECT 'TKD-CB-T246', '2026-12-04', 'HV20260003', 'PRESENT',          '2026-12-04 17:58:00', 'Thuộc bài quyền số 1 nhanh', 'hlv.tkd@lacviet.vn'
    UNION ALL SELECT 'TKD-CB-T246', '2026-12-04', 'HV20260004', 'PRESENT',          '2026-12-04 17:56:00', 'Cần giữ thăng bằng tốt hơn khi xoay người', 'hlv.tkd@lacviet.vn'
    UNION ALL SELECT 'TKD-NC-T357', '2026-12-03', 'HV20260001', 'PRESENT',          '2026-12-03 17:50:00', 'Tốc độ đá xoay tiến bộ rõ rệt, hoàn thành bài kiểm tra Đai Xanh cuối giờ', 'admin@lacviet.vn'
    UNION ALL SELECT 'TKD-NC-T357', '2026-12-03', 'HV20260005', 'ABSENT_EXCUSED',   NULL,                  'Xin phép nghỉ do lịch thi đại học', 'admin@lacviet.vn'
    UNION ALL SELECT 'VVN-CB-T357', '2026-12-03', 'HV20260002', 'PRESENT',          '2026-12-03 17:54:00', 'Kỹ thuật té ngã chuẩn, tâm lý tự tin', 'hlv.tkd@lacviet.vn'
    UNION ALL SELECT 'BOX-CB-T246', '2026-12-02', 'HV20260007', 'PRESENT',          '2026-12-02 17:55:00', 'Nhịp chân linh hoạt, cần khép cằm khi ra đòn', 'hlv.boxing@lacviet.vn'
    UNION ALL SELECT 'BOX-CB-T246', '2026-12-02', 'HV20260008', 'PRESENT',          '2026-12-02 17:59:00', 'Lực đấm Cross tốt', 'hlv.boxing@lacviet.vn'
    UNION ALL SELECT 'BOX-CB-T246', '2026-12-04', 'HV20260007', 'PRESENT',          '2026-12-04 17:53:00', 'Hoàn thành tốt 5 hiệp bao cát', 'hlv.boxing@lacviet.vn'
    UNION ALL SELECT 'BOX-CB-T246', '2026-12-04', 'HV20260008', 'ABSENT_UNEXCUSED', NULL,                  'Nghỉ không báo trước — Lễ tân cần hỏi thăm', 'hlv.boxing@lacviet.vn'
) v
JOIN martial_classes mc ON mc.class_code = v.ccode
JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = v.sdate
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN users marker ON marker.email = v.mk;

-- Lịch sử tích lũy điểm danh cho Đặng Minh Khôi (HV20260001):
-- 24 buổi lớp TKD-CB-T246 (03/08–25/09/2026) + 12 buổi lớp TKD-NC-T357 (10/11–05/12/2026)
-- Cộng 2 buổi kèm 1-1 COMPLETED = 38 buổi Taekwondo (>= 36 buổi BR-009, và 12 buổi TKD-NC-T357 >= 3 buổi BR-011)
INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       CASE
           WHEN mc.class_code = 'TKD-CB-T246' THEN 'Rèn nền tảng quyền pháp và sức bền ổn định'
           ELSE 'Đá xoay và đối kháng tiến bộ đều qua từng tuần'
       END,
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON sp.student_code = 'HV20260001'
WHERE cs.status = 'COMPLETED'
  AND (
        (mc.class_code = 'TKD-CB-T246' AND cs.session_date BETWEEN '2026-08-03' AND '2026-09-25')
     OR (mc.class_code = 'TKD-NC-T357' AND cs.session_date BETWEEN '2026-11-10' AND '2026-12-05')
  );

-- Lịch sử điểm danh tích lũy cho các học viên đủ điều kiện lên đai (demo HLV đề xuất & đầy đủ trạng thái thăng đai):
-- 1) HV20260005 (Lê Hoàng Phúc — TKD, HLV001): 30 buổi TKD-CB + 11 buổi TKD-NC = 41 buổi (>= 36), chưa có hồ sơ mở
-- 2) HV20260002 (Vũ Ngọc Hân — VVN, HLV002): 34+ buổi VVN-CB (>= 30), chưa có hồ sơ mở
-- 3) HV20260003 (Nguyễn Thành Đạt — TKD, HLV002): 38+ buổi TKD-CB (>= 24), chưa có hồ sơ mở
-- 4) HV20260011 (Mai Quốc Trung — TKD, HLV001): 42 buổi TKD (>= 36), hồ sơ PENDING_APPROVAL
-- 5) HV20260012 (Đặng Thùy Dương — TKD, HLV002): 28 buổi TKD (>= 24), hồ sơ SCHEDULED
-- 6) HV20260013 (Trịnh Minh Quân — VVN, HLV002): 34+ buổi VVN (>= 30), hồ sơ NOMINATED
INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       'Rèn luyện đều đặn, kỹ thuật tiến bộ ổn định',
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON sp.student_code IN ('HV20260005', 'HV20260011')
WHERE cs.status = 'COMPLETED'
  AND (
        (mc.class_code = 'TKD-CB-T246' AND cs.session_date BETWEEN '2026-07-20' AND '2026-09-25')
     OR (mc.class_code = 'TKD-NC-T357' AND cs.session_date BETWEEN '2026-11-10' AND '2026-12-05')
  );

INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       'Hoàn thành giáo án tấn pháp, đá thẳng và bài quyền cơ bản',
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON (
    (sp.student_code = 'HV20260003' AND cs.session_date BETWEEN '2026-09-02' AND '2026-11-30')
 OR (sp.student_code = 'HV20260012' AND cs.session_date BETWEEN '2026-09-28' AND '2026-12-04')
)
WHERE cs.status = 'COMPLETED'
  AND mc.class_code = 'TKD-CB-T246';

INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       'Thực hành khóa gỡ tự vệ và nhập môn quyền Vovinam tốt',
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON sp.student_code IN ('HV20260002', 'HV20260013')
WHERE cs.status = 'COMPLETED'
  AND mc.class_code = 'VVN-CB-T357'
  AND cs.session_date BETWEEN '2026-09-15' AND '2026-12-05';

-- Điểm danh tháng 11–đầu 12 cho BOX-CB-T246, VVN-NC-T246, SAN-CB-T246 & TKD-SN-T7CN (đạt >= 3 buổi theo BR-011)
-- Lưu ý: Tuyệt đối không tạo điểm danh cho HV20260001 ở SAN-CB-T246, HV20260017 ở SAN-CB-T7CN, HV20260016 ở BOX-SP-T357 (để giữ điều kiện hoàn tiền BR-015)
INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       'Rèn kỹ thuật di chuyển footwork và bao cát đúng giáo án',
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON (
    (sp.student_code = 'HV20260007' AND cs.session_date BETWEEN '2026-11-02' AND '2026-11-30')
 OR (sp.student_code = 'HV20260008' AND cs.session_date BETWEEN '2026-11-20' AND '2026-11-30')
)
WHERE cs.status = 'COMPLETED'
  AND mc.class_code = 'BOX-CB-T246';

INSERT IGNORE INTO attendances (
    class_session_id, student_profile_id, status, check_in_time, instructor_note, marked_by_user_id
)
SELECT cs.id, sp.id, 'PRESENT',
       TIMESTAMP(cs.session_date, SUBTIME(cs.start_time, '00:05:00')),
       'Nắm vững tổ hợp đòn đặc thù của lớp',
       ip.user_id
FROM class_sessions cs
JOIN martial_classes mc ON mc.id = cs.martial_class_id
JOIN instructor_profiles ip ON ip.id = cs.instructor_profile_id
JOIN student_profiles sp ON (
    (mc.class_code = 'VVN-NC-T246' AND sp.student_code = 'HV20260015' AND cs.session_date BETWEEN '2026-11-02' AND '2026-12-02')
 OR (mc.class_code = 'SAN-CB-T246' AND sp.student_code = 'HV20260016' AND cs.session_date BETWEEN '2026-11-16' AND '2026-12-04')
 OR (mc.class_code = 'TKD-SN-T7CN' AND sp.student_code = 'HV20260014' AND cs.session_date BETWEEN '2026-11-07' AND '2026-12-06')
)
WHERE cs.status = 'COMPLETED';

-- -----------------------------------------------------------------------------
-- 3.20. 8 Bản ghi nhật ký chuyển lớp hợp lệ (class_transfers — chuẩn BR-004, BR-006, ADR-013)
-- -----------------------------------------------------------------------------
INSERT INTO class_transfers (
    enrollment_id, from_class_id, to_class_id, reason, transferred_by_user_id, transferred_at
)
SELECT e.id, fc.id, tc.id, v.reason, u.id, v.trf_dt
FROM (
    SELECT 'HV20260001' AS scode, 'PKG-GRP-3M' AS pcode, 'TKD-NC-T357' AS curr_c, '2026-10-01' AS sdate,
           'TKD-CB-T246' AS from_c, 'TKD-NC-T357' AS to_c, 'Lên lớp nâng cao sau khi đạt Đai Vàng' AS reason, 'staff@lacviet.vn' AS actor, '2026-10-05 18:10:00' AS trf_dt
    UNION ALL SELECT 'HV20260003', 'PKG-TKD-BASIC', 'TKD-CB-T246', '2026-10-15',
           'TKD-SN-T7CN', 'TKD-CB-T246', 'Chuyển từ lớp cuối tuần sang lớp tối trong tuần', 'staff@lacviet.vn', '2026-10-20 19:00:00'
    UNION ALL SELECT 'HV20260004', 'PKG-GRP-1M', 'TKD-CB-T246', '2026-11-20',
           'TKD-SN-T7CN', 'TKD-CB-T246', 'Trùng lịch học thêm sáng Thứ 7', 'staff@lacviet.vn', '2026-11-22 10:15:00'
    UNION ALL SELECT 'HV20260005', 'PKG-GRP-1M', 'TKD-NC-T357', '2026-11-15',
           'TKD-CB-T246', 'TKD-NC-T357', 'HLV đánh giá đủ trình độ theo lớp nâng cao', 'admin@lacviet.vn', '2026-11-18 18:45:00'
    UNION ALL SELECT 'HV20260007', 'PKG-GRP-3M', 'BOX-CB-T246', '2026-10-01',
           'BOX-SP-T357', 'BOX-CB-T246', 'Chuyển về lớp nền tảng hoàn thiện footwork', 'staff@lacviet.vn', '2026-10-14 18:05:00'
    UNION ALL SELECT 'HV20260008', 'PKG-GRP-1M', 'BOX-CB-T246', '2026-11-20',
           'BOX-SP-T357', 'BOX-CB-T246', 'Đổi ca làm tối 3-5 sang 2-4-6', 'staff@lacviet.vn', '2026-11-24 15:50:00'
    UNION ALL SELECT 'HV20260007', 'PKG-GRP-1M', 'MMA-ALL-T246', '2026-11-25',
           'SAN-CB-T7CN', 'MMA-ALL-T246', 'Muốn tập ghép ca tối 2-4 ngay sau lớp Boxing', 'admin@lacviet.vn', '2026-11-27 19:40:00'
    UNION ALL SELECT 'HV20260004', 'PKG-GRP-1M', 'BOX-CB-T246', '2026-11-01',
           'MMA-ALL-T246', 'BOX-CB-T246', 'Tập thử lớp Boxing trước khi quyết định chuyển môn', 'staff@lacviet.vn', '2026-11-03 17:15:00'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN tuition_packages tp ON tp.code = v.pcode
JOIN martial_classes curr_mc ON curr_mc.class_code = v.curr_c
JOIN enrollments e ON e.student_profile_id = sp.id
                  AND e.tuition_package_id = tp.id
                  AND e.martial_class_id = curr_mc.id
                  AND e.start_date = v.sdate
JOIN martial_classes fc ON fc.class_code = v.from_c
JOIN martial_classes tc ON tc.class_code = v.to_c
JOIN users u ON u.email = v.actor
WHERE NOT EXISTS (
    SELECT 1 FROM class_transfers ct
    WHERE ct.enrollment_id = e.id
      AND ct.from_class_id = fc.id
      AND ct.to_class_id = tc.id
      AND ct.transferred_at = v.trf_dt
);

-- -----------------------------------------------------------------------------
-- 3.21. 12 Yêu cầu học thử miễn phí (trial_requests — đủ 5 trạng thái, đúng mốc thời gian)
-- -----------------------------------------------------------------------------
INSERT INTO trial_requests (
    full_name, phone, email, martial_art_id, scheduled_session_id,
    preferred_schedule_note, status, assigned_staff_id, note
)
SELECT v.fname, v.phone, v.email, ma.id, cs.id,
       v.pref, v.tstatus, stf.id, v.tnote
FROM (
    SELECT 'Ngô Minh Triết' AS fname, '0931000001' AS phone, 'triet.ngo@example.com' AS email, 'TKD' AS art,
           NULL AS ccode, NULL AS sdate, 'Tối thứ 2 hoặc thứ 4 sau 18h' AS pref, 'NEW' AS tstatus, NULL AS scode, NULL AS tnote
    UNION ALL SELECT 'Phan Ngọc Bảo Trâm', '0931000002', 'tram.phan@example.com', 'VVN',
           NULL, NULL, 'Muốn học tự vệ nữ các buổi tối 3-5-7', 'NEW', NULL, NULL
    UNION ALL SELECT 'Trịnh Văn Hải', '0931000003', 'hai.trinh@example.com', 'BOXING',
           NULL, NULL, 'Chưa từng tập Boxing, muốn tập giảm cân buổi tối', 'NEW', NULL, NULL
    UNION ALL SELECT 'Lý Gia Bảo', '0931000004', 'bao.ly@example.com', 'MMA',
           NULL, NULL, 'Đang cân nhắc lớp MMA 19h45 tối 2-4', 'CONTACTED', 'NV001', 'Đã gọi tư vấn, khách hẹn chốt ngày mai'
    UNION ALL SELECT 'Đinh Phương Thảo', '0931000005', 'thao.dinh@example.com', 'SANDA',
           NULL, NULL, 'Rảnh tối 2-4-6 hoặc sáng cuối tuần', 'CONTACTED', 'NV001', 'Đã gửi bảng học phí qua Zalo'
    UNION ALL SELECT 'Cao Hữu Nghĩa', '0931000006', 'nghia.cao@example.com', 'TKD',
           'TKD-CB-T246', '2026-12-09', 'Tối thứ 4 tuần này', 'SCHEDULED', 'NV001', 'Đã xếp buổi học thử Thứ 4 cùng lớp TKD-CB-T246'
    UNION ALL SELECT 'Dương Thanh Trúc', '0931000007', 'truc.duong@example.com', 'VVN',
           'VVN-CB-T357', '2026-12-12', 'Tối thứ 7', 'SCHEDULED', 'NV001', 'Khách xác nhận mang đồ thể thao thoải mái'
    UNION ALL SELECT 'Vương Quốc Huy', '0931000008', 'huy.vuong@example.com', 'BOXING',
           'BOX-CB-T246', '2026-12-09', 'Tối thứ 4 sau giờ làm', 'SCHEDULED', 'NV001', 'Đã chuẩn bị găng tập thử size 12oz'
    UNION ALL SELECT 'Lâm Gia Khánh', '0931000009', 'khanh.lam@example.com', 'MMA',
           'MMA-ALL-T246', '2026-12-09', 'Tối thứ 4 ca muộn 19h45', 'SCHEDULED', 'NV001', 'Đã gửi địa chỉ & hướng dẫn gửi xe'
    UNION ALL SELECT 'Nguyễn Thành Đạt', '0902000003', 'student3@lacviet.vn', 'TKD',
           'TKD-CB-T246', '2026-08-31', 'Tập thử lớp cơ bản tối 2-4-6', 'CONVERTED', 'NV001', 'Đã đăng ký chính thức khóa Taekwondo Nhập Môn'
    UNION ALL SELECT 'Bùi Minh Anh', '0902000007', 'student7@lacviet.vn', 'BOXING',
           'BOX-CB-T246', '2026-09-14', 'Tập thử Boxing giảm cân', 'CONVERTED', 'NV001', 'Đã chuyển đổi thành Học viên HV20260007'
    UNION ALL SELECT 'Tạ Hoàng Long', '0931000012', 'long.ta@example.com', 'BOXING',
           NULL, NULL, 'Hỏi lịch buổi sáng trong tuần', 'CANCELLED', 'NV001', 'Khách đi công tác xa 2 tháng, hủy lịch hẹn'
) v
JOIN martial_arts ma ON ma.code = v.art
LEFT JOIN martial_classes mc ON mc.class_code = v.ccode
LEFT JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = v.sdate
LEFT JOIN staff_profiles stf ON stf.staff_code = v.scode
WHERE NOT EXISTS (
    SELECT 1 FROM trial_requests tr
    WHERE tr.phone = v.phone AND tr.martial_art_id = ma.id
);

-- Cập nhật lịch học thử của Dương Thanh Trúc nếu DB cũ đang giữ ngày quá khứ 2026-12-08
SET @PREV_SAFE_TR = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE trial_requests tr
JOIN martial_classes mc ON mc.class_code = 'VVN-CB-T357'
JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = '2026-12-12'
SET tr.scheduled_session_id = cs.id,
    tr.preferred_schedule_note = 'Tối thứ 7'
WHERE tr.phone = '0931000007'
  AND tr.status = 'SCHEDULED';

SET SQL_SAFE_UPDATES = @PREV_SAFE_TR;

-- =============================================================================
-- PHẦN 3C: DỮ LIỆU MẪU SPRINT 3A (LỊCH RẢNH HLV & KÈM RIÊNG 1-1)
-- =============================================================================

-- 3.22. Khung giờ rảnh kèm riêng 1-1 của các HLV nhận kèm 1-1 (instructor_availabilities — 0 trùng lớp nhóm)
INSERT INTO instructor_availabilities (
    instructor_profile_id, is_recurring, day_of_week, specific_date, start_time, end_time, is_active
)
SELECT ip.id, v.rec, v.dow, v.sdate, v.st, v.et, 1
FROM (
    SELECT 'HLV001' AS icode, 1 AS rec, 2 AS dow, CAST(NULL AS DATE) AS sdate, '08:00:00' AS st, '11:00:00' AS et
    UNION ALL SELECT 'HLV001', 1, 4, NULL, '08:00:00', '11:00:00'
    UNION ALL SELECT 'HLV001', 1, 6, NULL, '14:00:00', '17:00:00'
    UNION ALL SELECT 'HLV003', 1, 2, NULL, '14:00:00', '17:30:00'
    UNION ALL SELECT 'HLV003', 1, 4, NULL, '14:00:00', '17:30:00'
    UNION ALL SELECT 'HLV003', 1, 6, NULL, '09:00:00', '12:00:00'
    UNION ALL SELECT 'HLV003', 0, NULL, '2026-12-20', '15:00:00', '17:00:00'
    UNION ALL SELECT 'HLV004', 1, 2, NULL, '09:00:00', '11:30:00'
    UNION ALL SELECT 'HLV004', 1, 4, NULL, '09:00:00', '11:30:00'
    UNION ALL SELECT 'HLV004', 1, 6, NULL, '14:00:00', '17:00:00'
    UNION ALL SELECT 'HLV005', 1, 1, NULL, '14:00:00', '17:00:00'
    UNION ALL SELECT 'HLV005', 1, 3, NULL, '14:00:00', '17:00:00'
    UNION ALL SELECT 'HLV005', 1, 7, NULL, '14:00:00', '17:00:00'
) v
JOIN instructor_profiles ip ON ip.instructor_code = v.icode
WHERE NOT EXISTS (
    SELECT 1 FROM instructor_availabilities ia
    WHERE ia.instructor_profile_id = ip.id
      AND ia.is_recurring = v.rec
      AND ((ia.day_of_week = v.dow) OR (ia.day_of_week IS NULL AND v.dow IS NULL))
      AND ((ia.specific_date = v.sdate) OR (ia.specific_date IS NULL AND v.sdate IS NULL))
      AND ia.start_time = v.st
      AND ia.end_time = v.et
);

-- 3.23. Dữ liệu mẫu buổi kèm riêng 1-1 (private_sessions — đủ 8 trạng thái, đúng lịch rảnh, đúng ZONE-1ON1, 0 trùng lịch)
INSERT INTO private_sessions (
    student_profile_id, instructor_profile_id, martial_art_id, enrollment_id, room_id,
    session_date, start_time, end_time, goal_note, status, cancel_reason, instructor_feedback
)
SELECT sp.id, ip.id, ma.id, e.id, tr.id,
       v.sdate, v.st, v.et, v.goal, v.pstatus, v.creason, v.fb
FROM (
    SELECT 'HV20260001' AS scode, 'HLV001' AS icode, 'TKD' AS art, 1 AS use_pkg, 'ZONE-1ON1' AS rcode,
           '2026-11-28' AS sdate, '14:00:00' AS st, '15:00:00' AS et,
           'Chỉnh kỹ thuật đá vòng cầu và giữ thăng bằng' AS goal, 'COMPLETED' AS pstatus,
           NULL AS creason, 'Học viên tiếp thu nhanh, độ ổn định trụ chân cải thiện rõ rệt.' AS fb
    UNION ALL SELECT 'HV20260001', 'HLV001', 'TKD', 1, 'ZONE-1ON1',
           '2026-12-05', '14:00:00', '15:00:00',
           'Ôn tổ hợp đá xoay 360 độ và chiến thuật đối kháng', 'COMPLETED',
           NULL, 'Tốc độ ra đòn và phản xạ phòng thủ đạt chuẩn Đai Xanh.'
    UNION ALL SELECT 'HV20260001', 'HLV001', 'TKD', 1, 'ZONE-1ON1',
           '2026-12-12', '14:00:00', '15:00:00',
           'Hoàn thiện bài quyền số 4 & đối kháng chuẩn bị lên Đai Xanh', 'CONFIRMED', NULL, NULL
    UNION ALL SELECT 'HV20260002', 'HLV003', 'BOXING', 0, 'ZONE-1ON1',
           '2026-12-12', '09:30:00', '10:30:00',
           'Luyện footwork và combo Jab-Cross-Hook trên bao cát', 'AWAITING_PAYMENT', NULL, NULL
    UNION ALL SELECT 'HV20260002', 'HLV003', 'BOXING', 0, NULL,
           '2026-12-15', '15:00:00', '16:00:00',
           'Phản xạ né đòn cự ly gần', 'PENDING', NULL, NULL
    UNION ALL SELECT 'HV20260017', 'HLV004', 'MMA', 1, 'ZONE-1ON1',
           '2026-11-24', '09:30:00', '10:30:00',
           'Kiểm soát tư thế mount & chuyển tiếp striking sang takedown', 'COMPLETED',
           NULL, 'Giữ trọng tâm tốt khi vào áp sát.'
    UNION ALL SELECT 'HV20260017', 'HLV004', 'MMA', 1, 'ZONE-1ON1',
           '2026-12-01', '09:30:00', '10:30:00',
           'Thoát khóa tay armbar & phòng thủ takedown áp lồng', 'COMPLETED',
           NULL, 'Phản xạ sprawl nhanh, cải thiện rõ thể lực địa chiến.'
    UNION ALL SELECT 'HV20260017', 'HLV004', 'MMA', 1, 'ZONE-1ON1',
           '2026-12-03', '09:30:00', '10:30:00',
           'Phối hợp combo đấm đá tầm trung & vật kiểm soát hông', 'COMPLETED',
           NULL, 'Đạt độ chính xác cao trong các tình huống chuyển pha.'
    UNION ALL SELECT 'HV20260017', 'HLV004', 'MMA', 1, 'ZONE-1ON1',
           '2026-12-12', '15:30:00', '16:30:00',
           'Ôn chiến thuật đánh đứng và khóa siết cuối hiệp', 'CONFIRMED', NULL, NULL
    UNION ALL SELECT 'HV20260016', 'HLV005', 'SANDA', 0, 'ZONE-1ON1',
           '2026-12-06', '14:00:00', '15:00:00',
           'Bắt chân đá ngang & kỹ thuật quật ngã Sanda chuẩn thi đấu', 'COMPLETED',
           NULL, 'Lực tay kéo tốt, giữ thăng bằng vững khi xoay người quật.'
    UNION ALL SELECT 'HV20260016', 'HLV005', 'SANDA', 0, NULL,
           '2026-12-13', '14:00:00', '15:00:00',
           'Rèn phản công đòn đá thấp và bốc ngã cự ly gần', 'CANCELLED_BY_INSTRUCTOR',
           'HLV đi công tác hội nghị chuyên môn đột xuất', NULL
    UNION ALL SELECT 'HV20260007', 'HLV003', 'BOXING', 0, 'ZONE-1ON1',
           '2026-12-03', '14:30:00', '15:30:00',
           'Tăng tốc độ phản xạ né đòn trên dây', 'NO_SHOW',
           NULL, 'Học viên vắng mặt không báo trước.'
    UNION ALL SELECT 'HV20260008', 'HLV003', 'MMA', 0, NULL,
           '2026-12-17', '14:30:00', '15:30:00',
           'Kỹ thuật striking kết hợp lên gối tầm gần', 'REJECTED',
           'Khung giờ trùng lịch kiểm tra chuyên môn nội bộ', NULL
    UNION ALL SELECT 'HV20260007', 'HLV003', 'BOXING', 0, NULL,
           '2026-12-19', '10:00:00', '11:00:00',
           'Đánh đích Padwork cường độ cao', 'CANCELLED_BY_STUDENT',
           'Học viên báo hủy trước hơn 12 giờ do lịch công tác', NULL
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN instructor_profiles ip ON ip.instructor_code = v.icode
JOIN martial_arts ma ON ma.code = v.art
LEFT JOIN training_rooms tr ON tr.code = v.rcode
LEFT JOIN enrollments e ON v.use_pkg = 1
    AND e.student_profile_id = sp.id
    AND e.status = 'ACTIVE'
    AND e.martial_class_id IS NULL
    AND (e.preferred_instructor_id IS NULL OR e.preferred_instructor_id = ip.id)
WHERE NOT EXISTS (
    SELECT 1 FROM private_sessions ps
    WHERE ps.student_profile_id = sp.id
      AND ps.instructor_profile_id = ip.id
      AND ps.session_date = v.sdate
      AND ps.start_time = v.st
);

-- Đồng bộ buổi kèm riêng 1-1 đã xác nhận/chờ thanh toán/hoàn thành về Phòng kèm riêng 1-1 (PRIVATE_ZONE — ADR-019)
SET @PREV_SAFE_PS = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE private_sessions ps
LEFT JOIN training_rooms cur_rm ON cur_rm.id = ps.room_id
JOIN training_rooms priv_rm ON priv_rm.code = 'ZONE-1ON1'
SET ps.room_id = priv_rm.id
WHERE ps.status IN ('AWAITING_PAYMENT', 'CONFIRMED', 'COMPLETED')
  AND (ps.room_id IS NULL OR cur_rm.room_type <> 'PRIVATE_ZONE');

SET SQL_SAFE_UPDATES = @PREV_SAFE_PS;

-- 3.24. Hóa đơn & thanh toán đặt lẻ 1-1 (BR-014 XOR: enrollment_id = NULL, private_session_id != NULL)
INSERT IGNORE INTO invoices (
    invoice_code, student_profile_id, enrollment_id, private_session_id,
    subtotal_amount, discount_amount, total_amount, status, due_date, issued_by_user_id, notes, created_at, updated_at
)
SELECT v.inv_code, ps.student_profile_id, NULL, ps.id,
       v.amt, 0.00, v.amt, v.inv_status, v.due_dt, ip.user_id, v.notes, v.cat, v.cat
FROM (
    SELECT 'INV-202612-P001' AS inv_code, 'HV20260002' AS scode, 'HLV003' AS icode, '2026-12-12' AS sdate, '09:30:00' AS st,
           500000.00 AS amt, 'UNPAID' AS inv_status, '2026-12-11 23:59:00' AS due_dt,
           'Hóa đơn buổi kèm riêng 1-1 đặt lẻ — Boxing (HLV Phan Văn Luân)' AS notes, '2026-12-07 10:00:00' AS cat
    UNION ALL SELECT 'INV-202612-P002', 'HV20260016', 'HLV005', '2026-12-06', '14:00:00',
           450000.00, 'PAID', '2026-12-05 23:59:00',
           'Hóa đơn buổi kèm riêng 1-1 đặt lẻ — Sanda (HLV Trần Mạnh Năng)', '2026-12-04 15:00:00'
    UNION ALL SELECT 'INV-202612-P003', 'HV20260016', 'HLV005', '2026-12-13', '14:00:00',
           450000.00, 'PAID', '2026-12-12 23:59:00',
           'Hóa đơn đặt lẻ Sanda 13/12 — HLV báo bận đột xuất (đủ điều kiện hoàn 100%)', DATE_SUB(NOW(), INTERVAL 2 DAY)
    UNION ALL SELECT 'INV-202612-P004', 'HV20260007', 'HLV003', '2026-12-03', '14:30:00',
           500000.00, 'PAID', '2026-12-02 23:59:00',
           'Hóa đơn đặt lẻ Boxing 03/12 (học viên vắng mặt — không hoàn tiền)', '2026-12-01 14:00:00'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN instructor_profiles ip ON ip.instructor_code = v.icode
JOIN private_sessions ps ON ps.student_profile_id = sp.id
                          AND ps.instructor_profile_id = ip.id
                          AND ps.session_date = v.sdate
                          AND ps.start_time = v.st
WHERE NOT EXISTS (
    SELECT 1 FROM invoices i WHERE i.private_session_id = ps.id
);

INSERT INTO payments (
    invoice_id, amount, payment_method, transaction_ref, paid_at, received_by_user_id, status, note
)
SELECT i.id, i.total_amount, v.pmethod, v.tref, v.paid_dt, recv.id, 'SUCCESS', v.pnote
FROM (
    SELECT 'INV-202612-P002' AS inv_code, 'BANK_TRANSFER' AS pmethod, 'TXN-SEED-P002' AS tref, '2026-12-04 16:00:00' AS paid_dt, 'staff@lacviet.vn' AS recv, 'Chuyển khoản buổi đặt lẻ Sanda 06/12' AS pnote
    UNION ALL SELECT 'INV-202612-P003', 'CASH',          'TXN-SEED-P003', DATE_SUB(NOW(), INTERVAL 2 DAY), 'staff@lacviet.vn', 'Thu tiền mặt đặt lẻ Sanda 13/12'
    UNION ALL SELECT 'INV-202612-P004', 'BANK_TRANSFER', 'TXN-SEED-P004', '2026-12-01 15:10:00', 'staff@lacviet.vn', 'Chuyển khoản buổi đặt lẻ Boxing 03/12'
) v
JOIN invoices i ON i.invoice_code = v.inv_code
JOIN users recv ON recv.email = v.recv
WHERE NOT EXISTS (
    SELECT 1 FROM payments p WHERE p.transaction_ref = v.tref
);

-- 3.24b. Yêu cầu hoàn tiền 2 cấp (refund_requests — đủ 4 trạng thái APPROVED, PENDING, REJECTED, CANCELLED theo BR-015)
-- Lưu ý: INV-202612-0018 (HV20260001) và INV-202612-0019 (HV20260017) cố ý để trống chưa tạo yêu cầu để demo thao tác gửi mới!
INSERT IGNORE INTO refund_requests (
    request_code, invoice_id, requested_by_user_id, refund_method, bank_account_info,
    reason, refund_amount, status, reviewed_by_user_id, reviewed_at, review_note, created_at, updated_at
)
SELECT v.rcode, i.id, req_u.id, v.rmethod, v.bank_info,
       v.reason, v.ramt, v.rstatus, rev_u.id, v.rev_at, v.rev_note, v.cat, COALESCE(v.rev_at, v.cat)
FROM (
    SELECT 'REF-202612-0001' AS rcode, 'INV-202612-0014' AS inv_code, 'staff@lacviet.vn' AS req_email,
           'CASH' AS rmethod, NULL AS bank_info,
           'Học viên chuyển hẳn sang học lớp Taekwondo' AS reason, 595000.00 AS ramt,
           'APPROVED' AS rstatus, 'admin@lacviet.vn' AS rev_email, '2026-11-03 17:20:00' AS rev_at,
           'Đã duyệt hoàn 70% học phí bằng tiền mặt tại quầy' AS rev_note, '2026-11-03 16:45:00' AS cat
    UNION ALL SELECT 'REF-202612-0002', 'INV-202612-0020', 'student16@lacviet.vn',
           'BANK_TRANSFER', 'Techcombank - 19031234567890 - PHAM DUC THANG',
           'Đổi lịch làm việc ca tối nên không theo học được lớp Boxing Đối Kháng', 595000.00,
           'PENDING', NULL, NULL,
           NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)
    UNION ALL SELECT 'REF-202612-0003', 'INV-202612-P003', 'staff@lacviet.vn',
           'CASH', NULL,
           'HLV Trần Mạnh Năng báo bận đột xuất buổi kèm riêng ngày 13/12 — đề nghị hoàn 100%', 450000.00,
           'PENDING', NULL, NULL,
           NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)
    UNION ALL SELECT 'REF-202612-0004', 'INV-202612-0002', 'student1@lacviet.vn',
           'BANK_TRANSFER', 'Vietcombank - 0011223344 - NGUYEN VAN X',
           'Xin hoàn phần buổi còn lại do bận lịch thi cuối kỳ', 2408000.00,
           'REJECTED', 'admin@lacviet.vn', '2026-11-29 10:00:00',
           'Thông tin tài khoản nhận không trùng tên học viên, vui lòng gửi lại yêu cầu mới', '2026-11-28 19:00:00'
    UNION ALL SELECT 'REF-202612-0005', 'INV-202612-0024', 'student17@lacviet.vn',
           'CASH', NULL,
           'Dự kiến đi công tác tháng 12 nên xin hoàn gói 1-1', 2205000.00,
           'CANCELLED', NULL, NULL,
           'Học viên chủ động hủy yêu cầu hoàn tiền', '2026-11-26 11:00:00'
) v
JOIN invoices i ON i.invoice_code = v.inv_code
JOIN users req_u ON req_u.email = v.req_email
LEFT JOIN users rev_u ON rev_u.email = v.rev_email;

-- =============================================================================
-- PHẦN 3D: DỮ LIỆU MẪU SPRINT 3B & 3C (LÊN ĐAI CUỐI BUỔI TẬP & ĐÁNH GIÁ 3NF)
-- =============================================================================

-- 3.25. Hồ sơ đề xuất & kiểm tra lên đai mẫu (belt_promotions — đủ 7 trạng thái, khớp 100% với user_belts & attendances)
-- 1) APPROVED (Đã phê duyệt — đồng bộ lịch sử lên Đai Vàng của HV20260001, HV20260005, HV20260011)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status, technique_score, sparring_score, theory_score, examiner_comment,
    approved_by_admin_id, approved_at, admin_note
)
SELECT sp.id, cb.id, tb.id, NULL, NULL, ip.id,
       'APPROVED', v.t_sc, v.s_sc, v.th_sc, v.ex_cmt,
       adm.id, v.app_at, v.adm_note
FROM (
    SELECT 'HV20260001' AS scode, 'TKD' AS art, 1 AS cur_lv, 2 AS tgt_lv, 'HLV002' AS hlv,
           8.50 AS t_sc, 8.00 AS s_sc, 8.50 AS th_sc,
           'Thuộc bài quyền số 1-2, kỹ thuật đá chuẩn xác, đủ điều kiện lên Đai Vàng.' AS ex_cmt,
           '2026-05-15 20:30:00' AS app_at, 'Phê duyệt thăng Đai Vàng & cấp chứng chỉ CERT-TKD-HV01-02' AS adm_note
    UNION ALL
    SELECT 'HV20260005', 'TKD', 1, 2, 'HLV002',
           8.00, 7.50, 8.00,
           'Nền tảng thể lực và tấn pháp tốt, hoàn thành đầy đủ phần kiểm tra cuối buổi.',
           '2026-07-15 20:15:00', 'Phê duyệt thăng Đai Vàng & cấp chứng chỉ CERT-TKD-HV05-01'
    UNION ALL
    SELECT 'HV20260011', 'TKD', 1, 2, 'HLV002',
           8.25, 8.00, 8.50,
           'Học viên chuyên cần, động tác gọn và có lực, đề nghị cấp Đai Vàng.',
           '2026-06-10 20:20:00', 'Phê duyệt thăng Đai Vàng & cấp chứng chỉ CERT-TKD-HV11-02'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN martial_arts ma ON ma.code = v.art
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = v.cur_lv
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = v.tgt_lv
JOIN instructor_profiles ip ON ip.instructor_code = v.hlv
JOIN users adm ON adm.email = 'admin@lacviet.vn'
WHERE NOT EXISTS (
    SELECT 1 FROM belt_promotions bp
    WHERE bp.student_profile_id = sp.id
      AND bp.target_belt_rank_id = tb.id
      AND bp.status = 'APPROVED'
);

-- Nối khóa ngoại user_belts.belt_promotion_id cho các cấp đai Đai Vàng đã được phê duyệt chính thức
SET @PREV_SAFE_UB = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE martial_classes
SET start_date = '2026-01-15'
WHERE class_code = 'TKD-CB-T246' AND start_date > '2026-01-15';

UPDATE martial_classes
SET start_date = '2026-08-01'
WHERE class_code = 'VVN-CB-T357' AND start_date > '2026-08-01';

UPDATE user_belts ub
JOIN student_profiles sp ON sp.user_id = ub.user_id
JOIN belt_promotions bp ON bp.student_profile_id = sp.id
                       AND bp.target_belt_rank_id = ub.belt_rank_id
                       AND bp.status = 'APPROVED'
SET ub.belt_promotion_id = bp.id
WHERE ub.belt_promotion_id IS NULL
  AND ub.certificate_code IN ('CERT-TKD-HV01-02', 'CERT-TKD-HV05-01', 'CERT-TKD-HV11-02');

SET SQL_SAFE_UPDATES = @PREV_SAFE_UB;

-- 2) PENDING_APPROVAL (Chờ Quản trị viên duyệt — 2 hồ sơ để demo cả Phê duyệt & Từ chối trên dropdown)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status, technique_score, sparring_score, theory_score, examiner_comment
)
SELECT sp.id, cb.id, tb.id, cs.id, NULL, ip.id,
       'PENDING_APPROVAL', v.t_sc, v.s_sc, v.th_sc, v.ex_cmt
FROM (
    SELECT 'HV20260001' AS scode, 'TKD' AS art, 2 AS cur_lv, 3 AS tgt_lv, 'HLV001' AS hlv,
           'TKD-NC-T357' AS ccode, '2026-12-03' AS sdate,
           8.50 AS t_sc, 8.00 AS s_sc, 9.00 AS th_sc,
           'Kỹ thuật đá chắc chắn, thuộc tốt bài quyền và tinh thần võ đạo chuẩn mực. Đề nghị Quản trị viên phê duyệt.' AS ex_cmt
    UNION ALL
    SELECT 'HV20260011', 'TKD', 2, 3, 'HLV001',
           'TKD-NC-T357', '2026-12-05',
           8.25, 7.75, 8.50,
           'Thực hiện tốt bài quyền số 4 và đòn đá xoay, thể lực bền bỉ trong hiệp đối kháng cuối buổi.'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN martial_arts ma ON ma.code = v.art
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = v.cur_lv
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = v.tgt_lv
JOIN instructor_profiles ip ON ip.instructor_code = v.hlv
LEFT JOIN martial_classes mc ON mc.class_code = v.ccode
LEFT JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = v.sdate
WHERE NOT EXISTS (
    SELECT 1 FROM belt_promotions bp
    WHERE bp.student_profile_id = sp.id
      AND bp.target_belt_rank_id = tb.id
      AND bp.status = 'PENDING_APPROVAL'
);

-- 3) SCHEDULED (Đã hẹn buổi kiểm tra cuối giờ — HV20260012 hẹn buổi 11/12/2026 lớp TKD-CB-T246)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status
)
SELECT sp.id, cb.id, tb.id, cs.id, NULL, ip.id, 'SCHEDULED'
FROM student_profiles sp
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = 1
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = 2
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
JOIN martial_classes mc ON mc.class_code = 'TKD-CB-T246'
JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = '2026-12-11'
WHERE sp.student_code = 'HV20260012'
  AND NOT EXISTS (
      SELECT 1 FROM belt_promotions bp
      WHERE bp.student_profile_id = sp.id
        AND bp.target_belt_rank_id = tb.id
        AND bp.status = 'SCHEDULED'
  );

-- 4) NOMINATED (HLV đề xuất, chưa chọn buổi kiểm tra — HV20260013 Vovinam)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status
)
SELECT sp.id, cb.id, tb.id, NULL, NULL, ip.id, 'NOMINATED'
FROM student_profiles sp
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = 1
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = 2
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
WHERE sp.student_code = 'HV20260013'
  AND NOT EXISTS (
      SELECT 1 FROM belt_promotions bp
      WHERE bp.student_profile_id = sp.id
        AND bp.target_belt_rank_id = tb.id
        AND bp.status = 'NOMINATED'
  );

-- 5) FAILED (Chưa đạt — HV20260005 trượt đối kháng < 5.00 cuối tháng 11; hiện đã đủ điều kiện để HLV001 đề xuất lại!)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status, technique_score, sparring_score, theory_score, examiner_comment
)
SELECT sp.id, cb.id, tb.id, cs.id, NULL, ip.id,
       'FAILED', 7.50, 4.50, 7.00,
       'Kỹ thuật bài quyền tốt nhưng tâm lý đối kháng chưa vững (dưới 5.00), cần rèn thêm phản xạ trước khi đề xuất lại.'
FROM student_profiles sp
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = 2
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = 3
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV001'
LEFT JOIN martial_classes mc ON mc.class_code = 'TKD-NC-T357'
LEFT JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = '2026-11-24'
WHERE sp.student_code = 'HV20260005'
  AND NOT EXISTS (
      SELECT 1 FROM belt_promotions bp
      WHERE bp.student_profile_id = sp.id
        AND bp.target_belt_rank_id = tb.id
        AND bp.status = 'FAILED'
  );

-- 6) REJECTED (Admin từ chối — HV20260002 đợt tháng 11; hiện đã ôn luyện đủ điều kiện để HLV002 đề xuất lại!)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status, technique_score, sparring_score, theory_score, examiner_comment,
    approved_by_admin_id, approved_at, admin_note
)
SELECT sp.id, cb.id, tb.id, cs.id, NULL, ip.id,
       'REJECTED', 7.00, 6.50, 6.50,
       'Hoàn thành bài nhập môn quyền và phản đòn cơ bản.',
       adm.id, '2026-11-16 19:00:00',
       'Cần bổ sung thêm kỹ thuật khóa gỡ thực chiến trước khi cấp Lam đai chính thức.'
FROM student_profiles sp
JOIN martial_arts ma ON ma.code = 'VVN'
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = 1
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = 2
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
JOIN users adm ON adm.email = 'admin@lacviet.vn'
LEFT JOIN martial_classes mc ON mc.class_code = 'VVN-CB-T357'
LEFT JOIN class_sessions cs ON cs.martial_class_id = mc.id AND cs.session_date = '2026-11-14'
WHERE sp.student_code = 'HV20260002'
  AND NOT EXISTS (
      SELECT 1 FROM belt_promotions bp
      WHERE bp.student_profile_id = sp.id
        AND bp.target_belt_rank_id = tb.id
        AND bp.status = 'REJECTED'
  );

-- 7) CANCELLED (Đã hủy — HV20260003 bận lịch thi cuối kỳ tháng 11; hiện đủ điều kiện để HLV002 đề xuất lại!)
INSERT INTO belt_promotions (
    student_profile_id, current_belt_rank_id, target_belt_rank_id,
    class_session_id, private_session_id, nominated_by_instructor_id,
    status, examiner_comment
)
SELECT sp.id, cb.id, tb.id, NULL, NULL, ip.id,
       'CANCELLED', 'Hủy đề xuất đợt tháng 11 do học viên bận lịch thi học kỳ.'
FROM student_profiles sp
JOIN martial_arts ma ON ma.code = 'TKD'
JOIN belt_ranks cb ON cb.martial_art_id = ma.id AND cb.level_order = 1
JOIN belt_ranks tb ON tb.martial_art_id = ma.id AND tb.level_order = 2
JOIN instructor_profiles ip ON ip.instructor_code = 'HLV002'
WHERE sp.student_code = 'HV20260003'
  AND NOT EXISTS (
      SELECT 1 FROM belt_promotions bp
      WHERE bp.student_profile_id = sp.id
        AND bp.target_belt_rank_id = tb.id
        AND bp.status = 'CANCELLED'
  );

-- 3.26. Đánh giá trung thực mẫu (reviews — chuẩn 3NF, XOR lớp nhóm / buổi 1-1, phủ đủ 6 HLV + 1 đánh giá ẩn)
INSERT INTO reviews (student_profile_id, martial_class_id, private_session_id, rating, comment, is_visible)
SELECT sp.id, mc.id, NULL, v.rating, v.cmt, v.vis
FROM (
    SELECT 'HV20260001' AS scode, 'TKD-NC-T357' AS ccode, 5 AS rating,
           'HLV hướng dẫn rất tận tâm, bài tập đi từ căn bản đến nâng cao giúp tiến bộ rõ rệt sau mỗi tuần.' AS cmt, 1 AS vis
    UNION ALL SELECT 'HV20260003', 'TKD-CB-T246', 5,
           'Lớp cơ bản có nhịp độ rất hợp lý, HLV chỉnh từng thế đứng và đòn đá thẳng rất kỹ.', 1
    UNION ALL SELECT 'HV20260002', 'VVN-CB-T357', 4,
           'Kỹ thuật khóa gỡ tự vệ thực tế dễ áp dụng, không khí lớp học nghiêm túc nhưng thân thiện.', 1
    UNION ALL SELECT 'HV20260007', 'BOX-CB-T246', 5,
           'Luyện footwork và bao cát cực kỳ đốt calo, HLV Phan Văn Luân hướng dẫn ra đòn chuẩn xác.', 1
    UNION ALL SELECT 'HV20260016', 'SAN-CB-T246', 5,
           'Võ sư Trần Mạnh Năng truyền đạt các đòn bắt chân quật ngã rất dễ hiểu và an toàn.', 1
    UNION ALL SELECT 'HV20260015', 'VVN-NC-T246', 4,
           'Các bài chiến lược phản đòn và đối luyện với HLV Đậu Xuân Nhật giúp cải thiện phản xạ rõ rệt.', 1
    UNION ALL SELECT 'HV20260012', 'TKD-CB-T246', 3,
           'Phòng tập buổi tối hơi đông vào thứ Hai nhưng chất lượng giảng dạy ổn.', 0
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN martial_classes mc ON mc.class_code = v.ccode
WHERE NOT EXISTS (
    SELECT 1 FROM reviews r WHERE r.student_profile_id = sp.id AND r.martial_class_id = mc.id
);

INSERT INTO reviews (student_profile_id, martial_class_id, private_session_id, rating, comment, is_visible)
SELECT ps.student_profile_id, NULL, ps.id, v.rating, v.cmt, 1
FROM (
    SELECT 'HV20260001' AS scode, 'HLV001' AS icode, '2026-12-05' AS sdate, '14:00:00' AS st, 5 AS rating,
           'Buổi kèm riêng 1-1 chỉnh từng góc chân và thăng bằng cực kỳ chi tiết, rất đáng giá!' AS cmt
    UNION ALL SELECT 'HV20260017', 'HLV004', '2026-12-03', '09:30:00', 5,
           'HLV Cấn Tuấn Anh chỉ rất kỹ phần chuyển pha đánh đứng sang kiểm soát địa chiến.'
    UNION ALL SELECT 'HV20260016', 'HLV005', '2026-12-06', '14:00:00', 5,
           'Buổi 1-1 Sanda tập bắt chân và giữ thăng bằng cực kỳ hiệu quả.'
) v
JOIN student_profiles sp ON sp.student_code = v.scode
JOIN instructor_profiles ip ON ip.instructor_code = v.icode
JOIN private_sessions ps ON ps.student_profile_id = sp.id
                          AND ps.instructor_profile_id = ip.id
                          AND ps.session_date = v.sdate
                          AND ps.start_time = v.st
WHERE ps.status = 'COMPLETED'
  AND NOT EXISTS (
      SELECT 1 FROM reviews r WHERE r.private_session_id = ps.id
  );

-- =============================================================================
-- PHẦN 4: KIỂM TRA NHANH SAU KHI CHẠY
-- =============================================================================
SHOW TABLES;

SELECT 'roles' AS bang, COUNT(*) AS so_dong FROM roles
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'user_roles', COUNT(*) FROM user_roles
UNION ALL SELECT 'student_profiles', COUNT(*) FROM student_profiles
UNION ALL SELECT 'instructor_profiles', COUNT(*) FROM instructor_profiles
UNION ALL SELECT 'staff_profiles', COUNT(*) FROM staff_profiles
UNION ALL SELECT 'martial_arts', COUNT(*) FROM martial_arts
UNION ALL SELECT 'belt_ranks', COUNT(*) FROM belt_ranks
UNION ALL SELECT 'instructor_specialties', COUNT(*) FROM instructor_specialties
UNION ALL SELECT 'instructor_certifications', COUNT(*) FROM instructor_certifications
UNION ALL SELECT 'user_belts', COUNT(*) FROM user_belts
UNION ALL SELECT 'training_rooms', COUNT(*) FROM training_rooms
UNION ALL SELECT 'tuition_packages', COUNT(*) FROM tuition_packages
UNION ALL SELECT 'martial_classes', COUNT(*) FROM martial_classes
UNION ALL SELECT 'class_schedules', COUNT(*) FROM class_schedules
UNION ALL SELECT 'class_sessions', COUNT(*) FROM class_sessions
UNION ALL SELECT 'enrollments', COUNT(*) FROM enrollments
UNION ALL SELECT 'invoices', COUNT(*) FROM invoices
UNION ALL SELECT 'payments', COUNT(*) FROM payments
UNION ALL SELECT 'attendances', COUNT(*) FROM attendances
UNION ALL SELECT 'class_transfers', COUNT(*) FROM class_transfers
UNION ALL SELECT 'trial_requests', COUNT(*) FROM trial_requests
UNION ALL SELECT 'instructor_availabilities', COUNT(*) FROM instructor_availabilities
UNION ALL SELECT 'private_sessions', COUNT(*) FROM private_sessions
UNION ALL SELECT 'belt_promotions', COUNT(*) FROM belt_promotions
UNION ALL SELECT 'reviews', COUNT(*) FROM reviews
UNION ALL SELECT 'refund_requests', COUNT(*) FROM refund_requests;
 select * from users;