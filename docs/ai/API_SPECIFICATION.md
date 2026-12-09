# API_SPECIFICATION — Đặc tả Endpoint (Web MVC & REST API)

> Cập nhật lần cuối: 2026-12-09  
> Trạng thái: **Đã chốt khung Endpoint v2.0 (ưu tiên triển khai Web MVC + Thymeleaf qua 3 Sprint; REST API `/api/v1/**` mở rộng sau)**

## 1. Quy ước chung
- **Web MVC (Thymeleaf):**
  - Trả về tên View Thymeleaf (`templates/**/*.html`), dùng mẫu **PRG (Post-Redirect-Get)** sau mọi thao tác tạo/sửa/đổi trạng thái thành công kết hợp `RedirectAttributes` (`successMessage`, `errorMessage`).
  - Mọi form `POST` tự động mang CSRF token qua Thymeleaf (`th:action`).
  - Xác thực bằng Session + Form Login (mở rộng OAuth2 Google).
- **REST API (mở rộng về sau):**
  - Prefix `/api/v1/...`, định dạng JSON UTF-8, múi giờ `Asia/Ho_Chi_Minh`.
  - Xác thực Stateless bằng JWT Bearer Token (`Authorization: Bearer <token>`), tài liệu hóa tự động bằng SpringDoc OpenAPI (`/swagger-ui.html` ở profile `dev`).

---

## 2. Danh sách Endpoint Web MVC (Thymeleaf)

### 2.1. Khu vực Công khai (Public / Guest)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | Trang chủ giới thiệu trung tâm, môn võ nổi bật, HLV tiêu biểu | `permitAll` | `public/home` |
| `GET` | `/martial-arts` | Danh sách bộ môn võ (có đai & không đai) | `permitAll` | `public/martial-arts` |
| `GET` | `/martial-arts/{id}` | Chi tiết môn võ, mô hình 3D, thư viện ảnh buổi tập thực tế (Lightbox inline), thang đai (nếu có), lớp đang mở | `permitAll` | `public/martial-art-detail` |
| `GET` | `/instructors` | Danh sách Thầy/HLV (lọc theo môn võ, nhận kèm 1-1) | `permitAll` | `public/instructors` |
| `GET` | `/instructors/{id}` | Hồ sơ Thầy (đai từ `user_belts`, chứng chỉ, rating động, review) | `permitAll` | `public/instructor-detail` |
| `GET` | `/classes` | Danh sách lớp học cố định đang mở (`OPEN`/`IN_PROGRESS`) | `permitAll` | `public/classes` |
| `GET` | `/classes/{id}` | Chi tiết lớp học, lịch cố định tuần, sĩ số còn trống, đánh giá | `permitAll` | `public/class-detail` |
| `GET` | `/packages` | Bảng giá gói học nhóm & gói kèm 1-1 (nút Đăng ký học: Guest → `/login`, Student → `/student/enrollments?packageId=...`, Staff/Admin → `/staff/enrollments/new?packageId=...`) | `permitAll` | `public/packages` |
| `GET` | `/trial-requests/new` | Form đăng ký học thử miễn phí (Guest để trống; User đã đăng nhập tự điền sẵn & khóa họ tên/email/SĐT tài khoản) | `permitAll` | `public/trial-request-form` |
| `POST` | `/trial-requests` | Gửi yêu cầu học thử (`trial_requests` = `NEW`, đồng bộ cưỡng bức từ DB nếu đã đăng nhập) | `permitAll` | `redirect:/trial-requests/new` |

### 2.2. Xác thực & Hồ sơ cá nhân (Auth)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/login` | Trang đăng nhập (Form + nút Google OAuth2) | `permitAll` | `auth/login` |
| `GET` / `POST` | `/register` | Đăng ký tài khoản Học viên (`ROLE_STUDENT` + `student_profiles`) | `permitAll` | `auth/register` / `redirect:/login` |
| `POST` | `/logout` | Đăng xuất (hủy session) | `authenticated` | `redirect:/login?logout` |
| `GET` | `/profile` | Xem hồ sơ cá nhân (Học viên thuần ở chế độ chỉ đọc; Nhân sự có form cập nhật) | `authenticated` | `auth/profile` |
| `POST` | `/profile` | Cập nhật thông tin cá nhân & tiểu sử HLV (chặn Học viên thuần trả `403`) | `ADMIN`, `STAFF`, `INSTRUCTOR` | `redirect:/profile` |
| `POST` | `/profile/avatar` | Tự cập nhật ảnh đại diện cá nhân (`users.avatar_url`, đa định dạng ảnh raster, tối đa 10 MB) | `authenticated` | `redirect:/profile` |
| `POST` | `/profile/change-password` | Đổi mật khẩu (tài khoản `LOCAL`) | `authenticated` | `redirect:/profile` |

### 2.3. Khu vực Học viên (`/student/**` — `ROLE_STUDENT`)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/student/dashboard` | Tổng quan lịch sắp tới, gói đang học, tiến độ đai, hóa đơn | `ROLE_STUDENT` | `student/dashboard` |
| `GET` | `/student/enrollments` | Danh sách gói học, lớp cố định đang học & lịch sử chuyển lớp (hỗ trợ `?packageId=...` chọn sẵn gói) | `ROLE_STUDENT` | `student/enrollments` |
| `POST` | `/student/enrollments/group` | Đăng ký ghi danh 1 lớp cố định + gói nhóm (tạo `enrollment` + `invoice`) | `ROLE_STUDENT` | `redirect:/student/invoices/{id}` |
| `POST` | `/student/enrollments/private-package` | Mua gói kèm 1-1 nhiều buổi (tạo `enrollment` + `invoice`) | `ROLE_STUDENT` | `redirect:/student/invoices/{id}` |
| `GET` | `/student/schedule` | Thời khóa biểu cá nhân (lớp nhóm + 1-1) & lịch sử điểm danh | `ROLE_STUDENT` | `student/schedule` |
| `GET` | `/student/private-sessions` | Danh sách buổi kèm 1-1 & đặt lịch mới theo slot rảnh Thầy | `ROLE_STUDENT` | `student/private-sessions` |
| `POST` | `/student/private-sessions` | Tạo yêu cầu đặt lịch 1-1 (`PENDING` — theo gói hoặc đặt lẻ) | `ROLE_STUDENT` | `redirect:/student/private-sessions` |
| `POST` | `/student/private-sessions/{id}/cancel` | Hủy buổi 1-1 (áp dụng chính sách mốc 12 giờ — BR-007) | `ROLE_STUDENT` | `redirect:/student/private-sessions` |
| `GET` | `/student/invoices` | Danh sách hóa đơn & lịch sử thanh toán | `ROLE_STUDENT` | `student/invoices` |
| `GET` | `/student/invoices/{id}` | Chi tiết hóa đơn, thông tin chuyển khoản/tại quầy, ảnh biên lai & điều kiện/trạng thái hoàn tiền | `ROLE_STUDENT` | `student/invoice-detail` |
| `POST` | `/student/invoices/{id}/bank-transfer-proof` | Tải ảnh biên lai chuyển khoản (`BANK_TRANSFER`, `PENDING`, lưu tại `uploads/payment-proofs/`, khóa gửi lặp khi đang chờ Staff duyệt) | `ROLE_STUDENT` | `redirect:/student/invoices/{id}` |
| `POST` | `/student/invoices/{id}/refund-request` | Gửi yêu cầu hoàn tiền (`refund_requests` = `PENDING`) theo BR-015 | `ROLE_STUDENT` | `redirect:/student/invoices/{id}` |
| `POST` | `/student/invoices/{id}/refund-requests/{requestId}/cancel` | Hủy yêu cầu hoàn tiền đang `PENDING` của chính mình | `ROLE_STUDENT` | `redirect:/student/invoices/{id}` |
| `GET` | `/student/belts` | Tiến độ đai hiện tại (`user_belts`), số buổi tích lũy & thông báo đề xuất lên đai | `ROLE_STUDENT` | `student/belts` |
| `POST` | `/student/reviews` | Gửi đánh giá lớp học / buổi 1-1 đủ điều kiện (BR-011) | `ROLE_STUDENT` | `redirect:/student/reviews` |

### 2.4. Khu vực Thầy / HLV (`/instructor/**` — `ROLE_INSTRUCTOR`)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/instructor/dashboard` | Tổng quan Cổng Huấn luyện viên (layout Portal, không vào Back-office Dashboard) | `ROLE_INSTRUCTOR` | `instructor/dashboard` |
| `GET` / `POST` | `/instructor/availabilities` | Xem, thêm, bật/tắt khung giờ rảnh kèm 1-1 | `ROLE_INSTRUCTOR` | `instructor/availabilities` |
| `GET` | `/instructor/sessions` | Danh sách buổi dạy lớp nhóm (lớp chính + dạy thay) | `ROLE_INSTRUCTOR` | `instructor/sessions` |
| `GET` / `POST` | `/instructor/sessions/{id}/attendance` | Điểm danh học viên & ghi nhận xét buổi tập (trong 48h — BR-008) | `ROLE_INSTRUCTOR` | `instructor/attendance` |
| `GET` | `/instructor/students` | Danh sách học viên thuộc lớp / kèm 1-1 do HLV phụ trách (lọc theo lớp, tìm kiếm, BMI động, cảnh báo y tế) | `ROLE_INSTRUCTOR` | `instructor/students` |
| `GET` | `/instructor/students/{studentProfileId}` | Chi tiết thể trạng, cấp đai, liên hệ phụ huynh & lịch sử nhận xét của học viên mình dạy (chống IDOR) | `ROLE_INSTRUCTOR` | `instructor/student-detail` |
| `POST` | `/instructor/students/{studentProfileId}/health` | HLV cập nhật trực tiếp 3 chỉ số thể trạng (`heightCm`, `weightKg`, `medicalNotes` — ADR-006) | `ROLE_INSTRUCTOR` | `redirect:/instructor/students/{id}` |
| `GET` | `/instructor/private-sessions` | Quản lý yêu cầu & lịch kèm 1-1 | `ROLE_INSTRUCTOR` | `instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/confirm` | Xác nhận lịch 1-1 (`CONFIRMED` nếu dùng gói; `AWAITING_PAYMENT` + sinh hóa đơn nếu đặt lẻ) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/reject` | Từ chối yêu cầu 1-1 (`REJECTED` + lý do) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/complete` | Hoàn thành buổi 1-1 (`COMPLETED` + nhận xét, trừ buổi gói — trong cửa sổ BR-008) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/no-show` | Đánh dấu HV vắng mặt (`NO_SHOW`, trừ buổi gói — trong cửa sổ BR-008) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/adjust-status` | HLV tự điều chỉnh trạng thái điểm danh 1-1 (`CONFIRMED` ↔ `COMPLETED` ↔ `NO_SHOW`, tự hoàn/trừ buổi gói) trong hạn 48h (BR-008) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `POST` | `/instructor/private-sessions/{id}/cancel` | Báo bận đột xuất (`CANCELLED_BY_INSTRUCTOR`, không trừ buổi) | `ROLE_INSTRUCTOR` | `redirect:/instructor/private-sessions` |
| `GET` | `/instructor/promotions` | Danh sách đề xuất lên đai (`belt_promotions`) & học viên đủ điều kiện | `ROLE_INSTRUCTOR` | `instructor/promotions` |
| `POST` | `/instructor/promotions/nominate` | Thầy chủ động đề xuất học viên lên đai (`NOMINATED`) | `ROLE_INSTRUCTOR` | `redirect:/instructor/promotions` |
| `POST` | `/instructor/promotions/{id}/schedule` | Chọn buổi tập cuối giờ kiểm tra (`SCHEDULED`) | `ROLE_INSTRUCTOR` | `redirect:/instructor/promotions` |
| `POST` | `/instructor/promotions/{id}/grade` | Nhập điểm 3 phần & nhận xét (`PENDING_APPROVAL` nếu đạt, `FAILED` nếu trượt) | `ROLE_INSTRUCTOR` | `redirect:/instructor/promotions` |

### 2.5. Khu vực Nhân viên / Lễ tân (`/staff/**` — `ROLE_STAFF`, `ROLE_ADMIN`)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/staff/dashboard` | Tổng quan học thử mới, hóa đơn chưa thu, buổi học hôm nay | `STAFF`, `ADMIN` | `staff/dashboard` |
| `GET` / `POST` | `/staff/students/**` | Tra cứu & cập nhật hồ sơ định danh / hồ sơ võ sinh cho Học viên (ADR-015, chặn sửa tài khoản Admin/Staff) | `STAFF`, `ADMIN` | `staff/students`, `staff/student-detail` |
| `GET` / `POST` | `/staff/trial-requests/**` | Tiếp nhận, xếp buổi tập thử (`scheduled_session_id`), chuyển đổi thành học viên | `STAFF`, `ADMIN` | `staff/trial-requests` |
| `GET` / `POST` | `/staff/enrollments/new` | Ghi danh lớp cố định / bán gói 1-1 trực tiếp tại quầy | `STAFF`, `ADMIN` | `staff/enrollment-form` |
| `GET` / `POST` | `/staff/enrollments/{id}/transfer` | Chuyển lớp cho học viên (lưu lịch sử `class_transfers`) | `STAFF`, `ADMIN` | `staff/transfer-form` |
| `POST` | `/staff/enrollments/{id}/pause` | Duyệt bảo lưu / mở lại gói lớp nhóm (7–30 ngày — BR-006) | `STAFF`, `ADMIN` | `redirect:/staff/enrollments` |
| `POST` | `/staff/sessions/{id}/substitute` | Gán Thầy dạy thay cho 1 buổi học cụ thể (check trùng lịch BR-002) | `STAFF`, `ADMIN` | `redirect:/staff/sessions` |
| `GET` | `/staff/invoices` | Danh sách hóa đơn & thu ngân tại quầy | `STAFF`, `ADMIN` | `staff/invoices` |
| `POST` | `/staff/invoices/{id}/confirm-payment` | Xác nhận thanh toán đủ 1 lần (Tiền mặt / Chuyển khoản) | `STAFF`, `ADMIN` | `redirect:/staff/invoices` |
| `POST` | `/staff/invoices/{id}/refund-request` | Lễ tân lập yêu cầu hoàn tiền gửi Quản trị viên phê duyệt | `STAFF`, `ADMIN` | `redirect:/staff/invoices/{id}` |

### 2.6. Khu vực Quản trị (`/admin/**` — `ROLE_ADMIN`)
| Method | URL | Mô tả | Phân quyền | View / Redirect |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/admin/dashboard` | Dashboard doanh thu, sĩ số lớp, thống kê học viên & giờ dạy | `ROLE_ADMIN` | `admin/dashboard` |
| `GET` / `POST` | `/admin/users/**` | Quản lý tài khoản, đổi trạng thái khóa/mở khóa cho mọi vai trò (`POST /admin/users/{id}/status`, chặn tự khóa), gán đa vai trò (`user_roles`), hồ sơ Staff/Instructor (`/instructor-profile`), ảnh chân dung công khai HLV (`/instructor-portrait` — chỉ Admin), gán/gỡ đai thủ công HLV (`user_belts` — `/belts/{beltId}/delete`) & chứng chỉ (`instructor_certifications`) | `ROLE_ADMIN` | `admin/users` |
| `GET` / `POST` | `/admin/martial-arts/**` | CRUD Bộ môn võ (`has_belt_system`) | `ROLE_ADMIN` | `admin/martial-arts` |
| `GET` / `POST` | `/admin/belt-ranks/**` | CRUD Thang đai (chỉ môn `has_belt_system = TRUE`) | `ROLE_ADMIN` | `admin/belt-ranks` |
| `GET` / `POST` | `/admin/rooms/**` | CRUD Phòng/sàn tập (`training_rooms`) | `ROLE_ADMIN` | `admin/rooms` |
| `GET` / `POST` | `/admin/packages/**` | CRUD Gói học phí (`tuition_packages`) | `ROLE_ADMIN` | `admin/packages` |
| `GET` | `/admin/classes` | Danh sách lớp học cố định toàn chiều rộng + nút `+ Mở lớp học mới` | `ROLE_ADMIN` | `admin/classes` |
| `GET` / `POST` | `/admin/classes/new`, `/admin/classes/{id}/edit` | Form mở/sửa lớp 1 bước nguyên tử (lọc động HLV đúng chuyên môn & thang đai theo bộ môn, cấm phòng 1-1, chọn lịch cố định + kích hoạt `OPEN` + sinh buổi ngay, rollback nếu trùng lịch) | `ROLE_ADMIN` | `admin/class-form` |
| `GET` / `POST` | `/admin/classes/{id}/**` | Chi tiết lớp học, quản lý `class_schedules` (chống trùng lịch tuần) & sinh/hủy `class_sessions` | `ROLE_ADMIN` | `admin/class-detail` |
| `GET` | `/admin/sessions` | Quản trị tập trung Điểm danh lớp nhóm (kể cả quá 48h — BR-008) & Điều chỉnh an toàn trạng thái buổi Kèm riêng 1-1 | `ROLE_ADMIN` | `admin/sessions` |
| `GET` / `POST` | `/admin/sessions/{id}/attendance` | Quản trị viên xem & chỉnh sửa điểm danh buổi học kể cả sau 48h (BR-008, tách khỏi `/instructor/**`) | `ROLE_ADMIN` | `admin/session-attendance` |
| `POST` | `/admin/sessions/private/{id}/status` | Quản trị viên điều chỉnh an toàn trạng thái buổi 1-1 (`CONFIRMED` ↔ `COMPLETED` ↔ `NO_SHOW`, tự hoàn/trừ buổi gói) | `ROLE_ADMIN` | `redirect:/admin/sessions` |
| `GET` | `/admin/promotions` | Danh sách hồ sơ lên đai chờ duyệt (`PENDING_APPROVAL`) & lịch sử | `ROLE_ADMIN` | `admin/promotions` |
| `POST` | `/admin/promotions/{id}/approve` | Phê duyệt lên đai → Transaction cấp đai mới trên `user_belts` + mã chứng chỉ | `ROLE_ADMIN` | `redirect:/admin/promotions` |
| `POST` | `/admin/promotions/{id}/reject` | Từ chối duyệt lên đai (`REJECTED` + `admin_note`) | `ROLE_ADMIN` | `redirect:/admin/promotions` |
| `GET` | `/admin/refunds` | Danh sách yêu cầu hoàn tiền chờ duyệt & lịch sử xử lý (BR-015) | `ROLE_ADMIN` | `admin/refunds` |
| `POST` | `/admin/refunds/{id}/approve` | Phê duyệt yêu cầu hoàn tiền → Transaction `REFUNDED`, hủy gói/buổi & hoàn hồ sơ lên đai | `ROLE_ADMIN` | `redirect:/admin/refunds` |
| `POST` | `/admin/refunds/{id}/reject` | Từ chối yêu cầu hoàn tiền (`REJECTED` + `review_note` bắt buộc) | `ROLE_ADMIN` | `redirect:/admin/refunds` |
| `POST` | `/admin/invoices/{id}/refund` | Duyệt hoàn tiền trực tiếp hóa đơn đã thanh toán (`REFUNDED`, hoàn hồ sơ lên đai nếu hủy buổi/lớp) | `ROLE_ADMIN` | `redirect:/staff/invoices/{id}` |
| `POST` | `/admin/reviews/{id}/toggle-visibility` | Ẩn / Hiện đánh giá vi phạm | `ROLE_ADMIN` | `redirect:/admin/reviews` |

---

## 3. Danh sách Endpoint REST API (Mở rộng về sau — `/api/v1/**`)
| Method | URL | Mô tả | Phân quyền | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Đăng nhập lấy JWT Access Token | `permitAll` | `200 OK` (`AuthResponse`) |
| `GET` | `/api/v1/martial-arts` | Danh sách môn võ đang hoạt động | `permitAll` | `200 OK` (`List<MartialArtDto>`) |
| `GET` | `/api/v1/instructors/{id}/available-slots` | Lấy khung giờ rảnh thực tế của Thầy theo ngày (đã trừ lịch bận) | `authenticated` | `200 OK` (`List<TimeSlotDto>`) |
| `GET` | `/api/v1/classes` | Danh sách lớp mở kèm sĩ số còn trống (tính động) | `permitAll` | `200 OK` (`Page<MartialClassDto>`) |
| `GET` | `/api/v1/admin/reports/revenue` | Dữ liệu biểu đồ doanh thu theo tháng/môn võ | `ROLE_ADMIN` | `200 OK` (`RevenueReportDto`) |

*(Lưu ý: Endpoint `/api/v1/instructors/{id}/available-slots` và `/api/v1/admin/reports/revenue` cũng có thể được dùng bởi JS thuần trên giao diện Thymeleaf qua AJAX/Fetch khi làm Sprint 3).*

---

## 4. Định dạng Response & Mã lỗi chuẩn
- **Mã HTTP chuẩn:** `200 OK`, `201 Created`, `400 Bad Request` *(sai kiểu tham số `MethodArgumentTypeMismatchException`, thiếu tham số `MissingServletRequestParameterException`, vi phạm `BusinessRuleException`)*, `401 Unauthorized` *(JSON cho `/api/**` khi chưa đăng nhập qua `DelegatingAuthenticationEntryPoint`)*, `403 Forbidden`, `404 Not Found`, `405 Method Not Allowed` *(`HttpRequestMethodNotSupportedException`)*, `409 Conflict` *(trùng lịch / vượt sĩ số / `ObjectOptimisticLockingFailureException`)*, `413 Payload Too Large` *(`MaxUploadSizeExceededException`)*, `500 Internal Server Error`.
- **Trang lỗi Web MVC:** `templates/error/403.html`, `404.html`, `500.html` (hiển thị động `${errorStatus}` & `${errorTitle}`) xử lý thống nhất qua `GlobalExceptionHandler`; `ErrorPageController` trả đúng HTTP status `403`/`404`/`500` kể cả khi truy cập trực tiếp `/error/{403,404,500}`.
- **Cấu trúc JSON lỗi chuẩn (Java `record ApiErrorResponse` cho `/api/v1/**`):**
  ```json
  {
    "timestamp": "2026-12-04T10:15:00+07:00",
    "status": 409,
    "error": "Conflict",
    "code": "SCHEDULE_CONFLICT",
    "message": "Huấn luyện viên đã có lịch dạy trong khung giờ 18:00 - 19:30 ngày 2026-12-10.",
    "path": "/api/v1/private-sessions",
    "fieldErrors": {}
  }
  ```

---

## 5. Ma trận Phân quyền theo Đường dẫn (`SecurityFilterChain`)
Thứ tự matcher từ cụ thể đến tổng quát:
1. **Bảo vệ biên lai & Static/Public:**
   - `/uploads/payment-proofs/**` → `hasAnyRole("STUDENT", "STAFF", "ADMIN")` *(khai báo trước `/uploads/**` để bảo mật ảnh biên lai chuyển khoản)*
   - `/css/**`, `/js/**`, `/images/**`, `/models/**`, `/uploads/**`, `/vendor/**`, `/`, `/martial-arts/**`, `/instructors/**`, `/classes/**`, `/packages`, `/trial-requests/**`, `/login`, `/register`, `/error/**` → `permitAll()`
2. **Swagger / Actuator (chỉ dev / admin):** `/actuator/health`, `/actuator/info` → `permitAll()`; `/swagger-ui/**`, `/v3/api-docs/**` → bật ở `dev`, tắt ở `prod`
3. **Khu vực theo Role:**
   - `/admin/**` → `hasRole("ADMIN")` *(Back-office Dashboard)*
   - `/staff/**` → `hasAnyRole("STAFF", "ADMIN")` *(Back-office Dashboard)*
   - `/instructor/**` → `hasRole("INSTRUCTOR")` *(Cổng HLV — `portal-layout.html`, không mở chung cho `ADMIN` thuần)*
   - `/student/**` → `hasRole("STUDENT")` *(Cổng Võ sinh — `portal-layout.html`, không vào Back-office Dashboard)*
   - `/profile/**` → `authenticated()` *(Cổng cá nhân — `portal-layout.html`, dẫn từ Navbar Trang chủ)*
4. **Mặc định cuối chuỗi:** `.anyRequest().authenticated()`
