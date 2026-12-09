# DECISIONS — Các quyết định kỹ thuật & nghiệp vụ (ADR)

> Ghi nhận các quyết định kỹ thuật và nghiệp vụ đã thống nhất kèm lý do và ngày quyết định. Không tự ý thay đổi nếu chưa được người dùng xác nhận.

## ADR-001: Build tool và hình thức đóng gói
- **Ngày:** 2026-12-02
- **Quyết định:** Dùng **Maven** kèm **Maven Wrapper** (`mvnw` / `mvnw.cmd`), đóng gói **`jar`** mặc định (Tomcat nhúng của Spring Boot, không dùng `war`).
- **Lý do:** Đảm bảo mọi môi trường build cùng một phiên bản Maven; đóng gói `jar` chạy độc lập đơn giản, đúng chuẩn Spring Boot hiện đại.

## ADR-002: Phiên bản Java và Spring Boot
- **Ngày:** 2026-12-02
- **Quyết định:** **Java 21 (LTS)** và **Spring Boot 3.5.16** (bản ổn định mới nhất nhánh 3.x).
- **Lý do:** Java 21 là bản LTS mới hơn Java 17 (hỗ trợ tốt `record`, pattern matching, virtual threads) và khớp với `JAVA_HOME` trên máy phát triển; Spring Boot 3.5.16 là bản ổn định mới nhất thuộc nhánh 3.x.

## ADR-003: Cơ sở dữ liệu và ORM
- **Ngày:** 2026-12-02
- **Quyết định:** **MySQL 8** (`utf8mb4_unicode_ci`, `Asia/Ho_Chi_Minh`) kết hợp **Spring Data JPA + Hibernate** (`spring.jpa.open-in-view=false`). Cấu hình kết nối quản lý theo profile `dev`/`prod`, secret truyền qua biến môi trường.
- **Lý do:** Phù hợp kỹ năng hiện có, chuẩn hệ quản trị quan hệ và tránh rò rỉ kết nối / lazy loading ngoài tầng Service.

## ADR-004: Công nghệ Front-end
- **Ngày:** 2026-12-02
- **Quyết định:** **Thymeleaf + HTML5 + CSS3 + JavaScript thuần** (Server-Side Rendering), không dùng React/Vue/Angular. Dự trù mở rộng thêm **REST API (JWT)** về sau.
- **Lý do:** Tích hợp chặt với Spring MVC và Spring Security 6, đơn giản hóa quy trình phát triển và triển khai.

## ADR-005: Không sử dụng Lombok và MapStruct
- **Ngày:** 2026-12-02
- **Quyết định:** **KHÔNG dùng Lombok** và **KHÔNG dùng MapStruct**. Entity tự viết constructor, getter/setter, `equals`/`hashCode`/`toString`; DTO ưu tiên dùng **Java `record`**.
- **Lý do:** Code tường minh, dễ debug, tránh lỗi ẩn từ annotation processor (đặc biệt `equals`/`hashCode` với JPA Entity và proxy lazy loading).

## ADR-006: Chiến lược Data Binding & Phòng chống Mass Assignment
- **Ngày:** 2026-12-02
- **Quyết định:**
  - Dùng `@RequestParam` / `@PathVariable` cho các tham số đơn giản.
  - Form nhiều trường dùng `@ModelAttribute` (bind vào Entity hoặc Form DTO), **luôn kèm `@Valid` + `BindingResult`**.
  - Khi cập nhật: **load Entity từ DB theo `id`** rồi sao chép thủ công các trường được phép sửa, **không gọi `save()` thẳng object từ form**.
  - Với đối tượng có trường nhạy cảm (role, mật khẩu, trạng thái, giá tiền, duyệt đai...), giới hạn bằng `@InitBinder` + `setAllowedFields(...)` hoặc tách Form DTO riêng.
- **Lý do:** Ngăn chặn triệt để lỗ hổng mass assignment và mất dữ liệu ngoài ý muốn khi update.

## ADR-007: Quy ước Tên dự án và Package gốc
- **Ngày:** 2026-12-04 *(cập nhật từ bản tạm ngày 2026-12-02)*
- **Quyết định:** Chốt tên dự án / `artifactId` là **`martial_arts_system`**, `groupId` là **`com.martialartssystem`**, tên database dev là **`martial_arts_system_dev`**, và package gốc Java là **`com.martialartssystem`**.
- **Lý do:** Khớp đề tài Hệ thống Quản lý Trung tâm Võ thuật; package Java bỏ dấu gạch dưới theo chuẩn Java/Spring Boot.

## ADR-008: Chuẩn hóa Cơ sở dữ liệu 1NF – 2NF – 3NF & Khóa ngoại tường minh
- **Ngày:** 2026-12-04
- **Quyết định:** Thiết kế toàn bộ **26 bảng** đạt chuẩn **1NF, 2NF, 3NF**:
  - **1NF:** Tách `instructor_profiles.certifications TEXT` thành bảng `instructor_certifications`; lưu nhiều đai của Học viên/Thầy thành từng dòng trong `user_belts`.
  - **3NF:** Loại bỏ phụ thuộc bắc cầu (`martial_art_id` trên `user_belts` và `belt_promotions`; `instructor_profile_id` trên `reviews`) và bỏ các cột tính toán/cache dẫn xuất (`martial_classes.current_students`, `instructor_profiles.average_rating`, `total_reviews`, `belt_promotions.total_score`).
  - **Khóa ngoại thật:** Thay polymorphic FK (`reference_type`, `reference_id`) trên `invoices` bằng 2 FK tường minh (`enrollment_id`, `private_session_id`).
  - **Ngoại lệ có chủ đích (Historical Snapshot):** Giữ `invoices.subtotal_amount`, `invoices.total_amount` và `enrollments.total_sessions` để bảo toàn lịch sử giao dịch khi giá gói thay đổi trong tương lai.
- **Lý do:** Tránh dị thường cập nhật (update anomaly), bảo toàn toàn vẹn tham chiếu ở tầng MySQL và tạo điểm mạnh kỹ thuật khi phỏng vấn CV.

## ADR-009: Đa vai trò (Multi-Role RBAC) & Bảng đai hợp nhất `user_belts`
- **Ngày:** 2026-12-04
- **Quyết định:** Dùng quan hệ `users` N-N `roles` (`user_roles`), tách 3 bảng hồ sơ (`student_profiles`, `instructor_profiles`, `staff_profiles`) và hợp nhất lịch sử đai của cả Học viên lẫn Thầy/HLV vào **`user_belts`** (tham chiếu `users.id`). Bỏ `emergency_contact_*` trên `student_profiles`.
- **Lý do:** Phản ánh đúng thực tế võ đường (một Admin có thể kiêm HLV, một HLV Boxing có thể học BJJ, một học viên Đai đen trở thành HLV giữ nguyên lịch sử đai liền mạch) mà không nhân đôi bảng.

## ADR-010: Phân tách môn võ có đai và không có đai
- **Ngày:** 2026-12-04
- **Quyết định:** Thêm cờ `martial_arts.has_belt_system` (`BOOLEAN`) và `martial_classes.skill_level` (`ALL_LEVELS`, `BEGINNER`, `INTERMEDIATE`, `ADVANCED`); cho phép `martial_classes.min_belt_rank_id` và `max_belt_rank_id` là `NULL`.
- **Lý do:** Hỗ trợ chính xác các bộ môn thực tế không có hệ thống đai như Boxing, MMA, Sanda, Muay Thai mà không phải ép dữ liệu giả vào `belt_ranks`.

## ADR-011: Quy trình Lên đai cuối buổi tập (Miễn phí, 2 cấp duyệt)
- **Ngày:** 2026-12-04
- **Quyết định:** Bỏ mô hình tổ chức kỳ thi độc lập (`belt_exams`, `belt_exam_examiners`, `exam_registrations`) và gộp thành 1 bảng **`belt_promotions`**. Học viên **không** tự đăng ký; Thầy chủ động đề xuất, chốt buổi kiểm tra ngay cuối buổi tập có sẵn (`class_session_id` hoặc `private_session_id`), không thu lệ phí thi, chấm điểm chuyên môn → **Admin phê duyệt** để hệ thống cấp đai mới trong 1 `@Transactional`.
- **Lý do:** Sát thực tế vận hành võ đường, loại bỏ hoàn toàn xung đột phòng/lịch thi ngoài giờ, giảm độ phức tạp không cần thiết nhưng vẫn giữ chặt cơ chế kiểm soát 2 cấp (Chuyên môn – Quản trị).

## ADR-012: Thanh toán đủ 1 lần (2 phương thức Tiền mặt & Chuyển khoản kèm ảnh biên lai)
- **Ngày:** 2026-12-04 *(cập nhật tinh gọn 2 phương thức & ảnh biên lai ngày 2026-12-08)*
- **Quyết định:**
  - `invoices` chỉ thu đủ **1 lần** (bỏ `PARTIALLY_PAID`); mỗi hóa đơn có tối đa 1 bản ghi `payments` ở trạng thái `SUCCESS`.
  - Chuẩn hóa còn đúng **2 phương thức thực tế** trên `PaymentMethod`: **`CASH`** (Tiền mặt tại quầy) và **`BANK_TRANSFER`** (Chuyển khoản ngân hàng). Gỡ bỏ toàn bộ cổng mô phỏng chưa dùng (`VIETQR`, `VNPAY`, `MOMO`, `ZALOPAY`, `PaymentGatewayStrategy`, `/payments/callback/**`).
  - Bổ sung cột `payments.proof_image_url VARCHAR(500) NULL`: Học viên chuyển khoản và tải ảnh biên lai lên tại `/student/invoices/{id}` (lưu tại `uploads/payment-proofs/`, bảo vệ quyền truy cập chỉ cho `STUDENT`/`STAFF`/`ADMIN`), tạo bản ghi `Payment` trạng thái `PENDING` và khóa gửi lặp khi đang chờ duyệt; Staff/Admin kiểm tra ảnh minh chứng (Lightbox inline) và bấm 1 nút xác nhận `PAID` & kích hoạt khóa học / buổi 1-1.
  - Với buổi đặt lẻ 1-1 (`private_sessions.enrollment_id = NULL`), **Thầy xác nhận trước** (`PENDING` → `AWAITING_PAYMENT`) thì hệ thống mới sinh `invoices`; học viên thanh toán thành công mới chuyển `CONFIRMED`.
- **Lý do:** Sát thực tế vận hành võ đường Việt Nam, loại bỏ luồng cổng thanh toán giả lập gây nhiễu, kiểm soát đối soát chuyển khoản trực quan bằng ảnh biên lai và bảo mật quyền xem biên lai.

## ADR-013: Lớp cố định 1-1 với gói học & Lưu vết Chuyển lớp
- **Ngày:** 2026-12-04
- **Quyết định:** Mỗi gói lớp nhóm (`GROUP_MONTHLY` / `GROUP_COURSE`) gắn cố định với **1 lớp học** (`enrollments.martial_class_id`) đã phổ biến lịch cố định trước khi mua. Mọi thao tác chuyển lớp bắt buộc ghi nhận vào bảng **`class_transfers`** trong cùng 1 transaction với việc cập nhật `enrollments`. Giữ bảng `trial_requests` cho luồng tiếp nhận tập thử của Staff.
- **Lý do:** Kiểm soát sĩ số phòng tập chính xác, minh bạch lịch sử học tập khi chuyển lớp và hoàn thiện quy trình End-to-End từ Guest → Trial → Student.

## ADR-014: Hệ thống Thiết kế Giao diện ("Lạc Việt Võ Đường" — Rèn Thân Vững Chí · Khơi Nguồn Võ Đạo) & Skill `ui-ux-pro-max`
- **Ngày:** 2026-12-04 *(cập nhật v3.0 ngày 2026-12-05; cập nhật font & 3D Showcase ngày 2026-12-06)*
- **Quyết định:** Cài đặt skill `ui-ux-pro-max` tại `.agents/skills/ui-ux-pro-max/` và chốt hệ thống giao diện **"Lạc Việt Võ Đường"** tại `docs/ai/DESIGN_SYSTEM.md` (tổng hợp **Storytelling-Driven + Nature Distilled + Organic Biophilic + Soft UI Evolution + Glassmorphism nhẹ**):
  - **Bảng màu:** Sơn Mài gỗ gụ ấm (`#22120F`), Đỏ Son Mài (`#A92323`), Vàng Kim Trống Đồng (`#C58E32` / `#E5BC6E`), Ngọc Bích Trầm (`#1F5E4B`) và nền Lụa Kem Giấy Dó (`#FAF6EE` / `#FFFDF9`) — đảm bảo tương phản WCAG AA ≥ 4.5:1 và hiển thị chuẩn mọi màu đai (`belt_ranks.color_hex`).
  - **Tài nguyên hình ảnh thực tế (Wikimedia Commons, không dùng ảnh AI):** Dùng hình vẽ chuẩn khảo cổ `File:Trống đồng Đông Sơn.svg` và `File:Vòng tròn Chim Lạc.svg` tinh chỉnh màu trên nền trong suốt (`static/images/dong-son-drum-bg.png`, `dong-son-drum-gold.png`, `chim-lac-emblem-gold.png`, `logo-chim-lac.svg`) làm nền Trống Đồng mờ toàn trang, nền mờ + mặt trống Hero, logo Chim Lạc tròn, banner CTA và watermark Sidebar.
  - **Public Website:** Bố cục kể chuyện 5 chương (Hero Trống Đồng + sóng mây, Hội tụ 2 dòng võ học, Tinh hoa bộ môn, Đội ngũ Võ sư & HLV tiêu biểu, Học phí minh bạch + CTA Banner Chim Lạc).
  - **Operational Dashboard:** Sidebar Sơn Mài cố định `height: 100vh` (gộp liền mạch với `.sidebar__user` ghim đáy), Topbar kính mờ, vùng bảng/form trên nền sáng sạch thoáng.
  - **Typography:** `EB Garamond` (Heading/Display cổ truyền thanh thoát, hỗ trợ tiếng Việt) + `Be Vietnam Pro` (Body/Form/Table hiện đại, bật `tabular-nums`).
  - **3D Showcase (`/martial-arts`):** Dùng Google `<model-viewer>` v4.0.0 kèm `meshopt_decoder.js` (`static/js/model-viewer-config.js`) hiển thị 5 mô hình võ sĩ 3D `.glb` (`static/models/martial-arts/`) xoay ngang 360° (khóa trục dọc, đổ bóng 3D sàn không đế, fallback sang ảnh tách nền `.png` khi thiếu `.glb`).
  - **Triển khai:** Thuần CSS3 với 5 file (`tokens.css`, `base.css`, `components.css`, `public.css`, `dashboard.css`), SVG vector icons (không emoji).
- **Lý do:** Mang lại cảm giác mềm mại, đậm bản sắc văn hóa võ học Việt Nam (phù hợp cả môn có đai lẫn Boxing/MMA/Sanda) đồng thời giữ trải nghiệm hiện đại, dễ thao tác lâu dài trên dashboard nghiệp vụ.

## ADR-015: Chế độ Chỉ xem Hồ sơ (Read-Only) đối với Học viên (`ROLE_STUDENT`)
- **Ngày:** 2026-12-04
- **Quyết định:** Học viên thuần (`ROLE_STUDENT`, không kiêm `ADMIN`/`STAFF`/`INSTRUCTOR`) chỉ được **xem** thông tin cá nhân & hồ sơ võ sinh trên `/profile` và **đổi mật khẩu** (`POST /profile/change-password`). Mọi yêu cầu `POST /profile` từ Học viên bị chặn ở tầng bảo mật (`@PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'INSTRUCTOR')")` → `403 Forbidden`). Việc cập nhật thông tin cá nhân & hồ sơ học viên do Quản trị viên (`/admin/users/{id}/personal-profile`) và Lễ tân (Sprint 2) thực hiện.
- **Lý do:** Đảm bảo tính chính xác của thông tin định danh trên chứng chỉ lên đai, hồ sơ thi đấu, ghi chú y tế và số điện thoại phụ huynh/người giám hộ (đặc biệt với học viên nhỏ tuổi).

## ADR-016: Đồng bộ tức thì `CustomUserDetails` trong Session (`AuthenticatedUserSyncFilter`)
- **Ngày:** 2026-12-05 *(cập nhật 2026-12-07)*
- **Quyết định:** Đăng ký `AuthenticatedUserSyncFilter` (kế thừa `OncePerRequestFilter`, không đặt `@Component` để tránh đăng ký kép) ngay sau `SecurityContextHolderFilter` trong `SecurityConfig`. Filter bỏ qua tài nguyên tĩnh (`/css/**`, `/js/**`, `/images/**`, `/models/**`, `/uploads/**`, `/vendor/**`, `/error`) và khách chưa đăng nhập; với request đã đăng nhập, truy vấn nhẹ `CustomUserDetailsService.loadUserById(id)` (`@Transactional(readOnly = true)`). Nếu `fullName`, `email`, `status` hoặc `roleCodes` thay đổi → tự động ghi đè `SecurityContext` + `HttpSession`; nếu tài khoản bị `LOCKED`/`INACTIVE`/xóa → hủy session ngay lập tức.
- **Lý do:** Giải quyết tình trạng Sidebar/Topbar/Navbar (`sec:authentication="principal.fullName"`) hiển thị tên/quyền cũ khi user tự đổi tên, khi Admin cập nhật hồ sơ/vai trò/khóa tài khoản người khác đang online, hoặc khi sửa dữ liệu trong DB mà không cần đăng xuất đăng nhập lại.

## ADR-017: Tách biệt Avatar cá nhân (`users.avatar_url`) & Ảnh chân dung công khai HLV (`instructor_profiles.portrait_url`) + Lưu trữ ảnh qua `ImageStorageService`
- **Ngày:** 2026-12-07
- **Quyết định:**
  - Giữ `users.avatar_url` làm **ảnh đại diện cá nhân** (tự cập nhật tại `/profile` và `/instructor/dashboard`).
  - Thêm cột `instructor_profiles.portrait_url VARCHAR(500) NULL` làm **ảnh chân dung công khai của HLV** — **chỉ `ROLE_ADMIN`** được thêm/sửa/xóa tại `/admin/users` & `/admin/users/{id}`, tự động đồng bộ hiển thị ra `/instructors`, `/` và `/instructors/{id}`.
  - Tách lưu trữ qua interface `ImageStorageService` (hiện triển khai `LocalImageStorageServiceImpl` lưu tại `app.upload.dir=uploads/{avatars,instructors}` và phục vụ qua `WebMvcConfig` `/uploads/**`), chỉ chấp nhận định dạng ảnh raster phổ biến (`JPG`, `JPEG`, `JFIF`, `PNG`, `WebP`, `GIF`, `AVIF`, `BMP`, `TIFF`, `HEIC`, `HEIF`, tối đa 10 MB, chặn `SVG` chống Stored XSS), sẵn sàng chuyển sang Cloud Storage (Cloudflare R2 / Supabase S3 / Cloudinary) khi triển khai Render/Docker mà không sửa Controller hay DB.
- **Lý do:** Đáp ứng quyền kiểm soát hình ảnh công khai đồng nhất trên website võ đường (chỉ Admin duyệt/sửa) trong khi vẫn cho phép người dùng tự cá nhân hóa avatar, bảo toàn chuẩn 3NF và không lưu BLOB nặng vào MySQL.

## ADR-018: Tách biệt Back-office Dashboard (`ADMIN`/`STAFF`) với Cổng Võ đường (`STUDENT`/`INSTRUCTOR`/`/profile`)
- **Ngày:** 2026-12-07 *(cập nhật điều hướng sau đăng nhập ngày 2026-12-08)*
- **Quyết định:**
  - **Back-office Dashboard (`templates/layout/dashboard-layout.html` + `fragments/sidebar.html`)** chỉ phục vụ 2 vai trò vận hành nội bộ là **`ROLE_ADMIN`** (`/admin/**`) và **`ROLE_STAFF`** (`/staff/**`).
  - **Cổng Võ đường (`templates/layout/portal-layout.html`)** dùng chung Navbar trang chủ kèm thanh điều hướng cá nhân `.portal-subnav`, phục vụ **`/profile`**, **Cổng Võ sinh (`/student/**` — chỉ `ROLE_STUDENT`)** và **Cổng Giảng dạy (`/instructor/**` — chỉ `ROLE_INSTRUCTOR`)**.
  - **Điều hướng sau đăng nhập (`RoleBasedAuthenticationSuccessHandler` & `AuthController`):** Đưa thẳng mỗi vai trò về Dashboard tương ứng theo thứ tự ưu tiên: `ROLE_ADMIN` → `/admin/dashboard`, `ROLE_STAFF` → `/staff/dashboard`, `ROLE_INSTRUCTOR` → `/instructor/dashboard`, `ROLE_STUDENT` → `/student/dashboard` (và chỉ sử dụng lại `SavedRequest` dạng `GET` khi đường dẫn khớp quyền vai trò của tài khoản vừa đăng nhập, tránh dính `403` chéo vai trò).
  - Siết matcher `/instructor/**` trong `SecurityConfig` thành `hasRole("INSTRUCTOR")` (không cho `ADMIN` thuần truy cập); giải quyết bài toán `ADMIN` kiêm `INSTRUCTOR` bằng nút chuyển nhanh trên Navbar/Topbar. Quyền sửa điểm danh quá 48h của Admin (BR-008) được tách riêng sang `AdminSessionController` (`/admin/sessions/{id}/attendance`).
  - Hoàn thiện ADR-015 cho Lễ tân bằng `StaffStudentController` (`/staff/students/**`, chặn sửa tài khoản `ADMIN`/`STAFF`), và gom upload Avatar cá nhân tập trung tại `POST /profile/avatar`.
- **Lý do:** Đảm bảo nguyên tắc Least Privilege (Học viên và HLV không tiếp cận shell Quản trị), đưa người dùng vào đúng không gian làm việc ngay sau khi đăng nhập, làm gọn Sidebar Back-office, và tách bạch ngữ cảnh làm việc cho tài khoản đa vai trò (`ADMIN + INSTRUCTOR`).

## ADR-019: Tách biệt Phòng kèm riêng 1-1 (`PRIVATE_ZONE`) & Mở lớp cố định 1 bước nguyên tử
- **Ngày:** 2026-12-08
- **Quyết định:**
  - **Tách biệt không gian tập:** Buổi kèm riêng 1-1 (`PrivateSessionServiceImpl`) tự động gán 1 phòng đang hoạt động có `RoomType.PRIVATE_ZONE` (có khóa bi quan `findByIdForUpdate` + kiểm tra trùng lịch chéo) và từ chối mọi phòng lớp nhóm (`ROOM_NOT_PRIVATE_ZONE`). Ngược lại, lớp học nhóm (`MartialClassServiceImpl`) cấm chọn phòng `PRIVATE_ZONE` (`ROOM_PRIVATE_NOT_ALLOWED`) và ẩn phòng 1-1 khỏi dropdown chọn sàn tập lớp nhóm.
  - **Chống trùng lịch cố định sớm:** Kiểm tra xung đột lịch tuần chéo (cùng thứ + giao khung giờ trên cùng sàn tập hoặc cùng HLV) ngay khi tạo lớp (`createClass`), cập nhật lớp (`updateClass`) và thêm lịch cố định (`addSchedule`).
  - **Tách trang Mở lớp 1 bước nguyên tử:** `/admin/classes` chỉ hiển thị bảng danh sách toàn chiều rộng + nút `+ Mở lớp học mới`; form mở/sửa lớp tách sang `/admin/classes/new` và `/admin/classes/{id}/edit` (`admin/class-form.html`, bố cục `.class-form-layout`) cho phép chọn lịch cố định, kích hoạt `OPEN` và tự sinh buổi trong cùng 1 `@Transactional` (nếu trùng lịch rollback hoàn toàn, không tạo bản nháp `DRAFT` rác), đồng thời lọc động danh sách HLV có chuyên môn và thang đai theo bộ môn võ đang chọn.
- **Lý do:** Loại bỏ thao tác rườm rà nhiều bước (tạo nháp → mới phát hiện trùng sàn), bảo đảm phân luồng vật lý giữa lớp nhóm và khu kèm riêng 1-1, và chặn lỗi chọn nhầm HLV trái chuyên môn ngay từ giao diện.

## ADR-020: Đa ngôn ngữ Tiếng Việt / Tiếng Anh cho Website công khai & Cổng Võ đường (Giữ tiếng Việt cho Back-office)
- **Ngày:** 2026-12-09
- **Quyết định:**
  - Sử dụng cơ chế i18n chuẩn của Spring MVC (`BackOfficeAwareLocaleResolver` kế thừa `CookieLocaleResolver` với cookie `LACVIET_LANG` thời hạn 365 ngày, `HttpOnly`, `SameSite=Lax`, mặc định `vi`, chỉ chấp nhận `vi`/`en`; kết hợp `LocaleChangeInterceptor` đọc tham số `?lang=`). Không thêm cột mới vào CSDL (giữ nguyên 26 bảng chuẩn 3NF).
  - **Phạm vi áp dụng:** Toàn bộ Website công khai (`public/*.html`, `fragments/{navbar,footer,alerts}.html`, `error/*.html`), Đăng nhập / Đăng ký / Hồ sơ cá nhân (`auth/*.html`), Cổng Võ sinh (`student/*.html`), Cổng Huấn luyện viên (`instructor/*.html`), `static/js/app.js` và `GlobalExceptionHandler`. **Back-office nội bộ (`/admin/**`, `/staff/**`, `/api/v1/admin/**`) luôn ép locale `vi`** và không hiển thị bộ chọn ngôn ngữ.
  - **Bộ chọn ngôn ngữ trên Navbar (`fragments/language-switcher.html`):** Đặt cuối `.navbar__actions`, tái sử dụng dropdown `<details class="user-menu">`, dùng **cờ SVG tự host** (`static/images/flags/{vn,gb}.svg`, không dùng emoji theo Nhóm E `ai-coding-rules.md`) đi kèm mã/tên bản địa (`VI` / `Tiếng Việt`, `EN` / `English`), có `aria-label`, `aria-current`, `hreflang`, và giữ nguyên đường dẫn + bộ lọc query string hiện tại khi chuyển ngôn ngữ.
  - **Tách tệp thông điệp & Enum:** Tổ chức `src/main/resources/i18n/{common,enums,public,auth,portal}[_en].properties` (UTF-8, `fallback-to-system-locale=false`); 19 enum triển khai `LocalizedEnum` và được dịch qua `UserMessageService` / `${@i18n.label(...)}` (thiếu bản dịch tự rơi về nhãn tiếng Việt gốc). Dữ liệu nội dung động lưu trong DB (tên/mô tả môn võ, tiểu sử HLV, tên lớp) giữ nguyên tiếng Việt ở giai đoạn hiện tại.
- **Lý do:** Giúp khách và học viên/HLV nước ngoài sử dụng mượt mà Website & Cổng Võ đường với thao tác đổi ngôn ngữ 1 chạm bằng cờ trực quan, trong khi vẫn giữ gọn nhẹ kiến trúc Spring MVC, không phình schema 3NF và không gây nhiễu giao diện vận hành nội bộ của nhân viên.

## ADR-021: Lưu trữ Cloud S3-compatible (Cloudflare R2 / Supabase Storage), Tách 3D `.glb` khỏi Docker Image & Đóng gói Render/Aiven
- **Ngày:** 2026-12-09
- **Quyết định:**
  - **Lưu trữ ảnh upload động (`avatars`, `instructors`, `payment-proofs`):** Sử dụng AWS SDK v2 (`software.amazon.awssdk:s3` + `url-connection-client`, loại trừ `netty-nio-client` và `apache-client` để giảm dung lượng JAR và RAM) triển khai `S3ImageStorageServiceImpl` trên interface `ImageStorageService` có sẵn (ADR-017), cấu hình `S3_ENDPOINT` tùy biến để chạy đồng thời với **Cloudflare R2** và **Supabase Storage S3**.
  - **Chuyển đổi Local / Cloud bằng `app.storage.provider`:** Mặc định `local` trên dev/test (`LocalImageStorageServiceImpl` + `WebMvcConfig`), tự động chuyển `s3` trên profile `prod` (`S3StorageConfig` + `S3ImageStorageServiceImpl`). Tách logic validate định dạng/dung lượng sang `ImageUploadValidator` (dùng chung DRY, tạo tên tệp chứa UUID 128-bit chống đoán URL cho `payment-proofs` ở Mức 1, vẫn chặn SVG chống Stored XSS).
  - **Tách mô hình 3D `.glb` (18.38 MB) khỏi Docker image:** Thêm `app.assets.models-base-url` (`APP_ASSETS_MODELS_BASE_URL`) trong `PublicCatalogServiceImpl`; khi có giá trị sẽ trả URL CDN `${modelsBaseUrl}/{slug}.glb` cho 5 môn có mô hình 3D (môn mới chưa có `.glb` trả `null` để fallback ảnh 2D), khi để trống (local dev) tự fallback classpath `/models/martial-arts/{slug}.glb`. Loại bỏ `static/models/martial-arts/*.glb` và `uploads/` qua `.dockerignore`.
  - **Đóng gói Render (Docker) + Aiven MySQL 8:** Tạo `Dockerfile` multi-stage (`eclipse-temurin:21-jdk-alpine` → `21-jre-alpine`, non-root user, `JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC"` cho giới hạn 512 MB RAM Render), hỗ trợ biến `PORT` của Render (`server.port=${PORT:${SERVER_PORT:8080}}`), bật `server.forward-headers-strategy=framework`, và hạ mặc định HikariCP (`DB_POOL_MAX_SIZE=8`, `DB_POOL_MIN_IDLE=2`, `max-lifetime=1200000`) trong `application-prod.properties` để khớp giới hạn kết nối Aiven Free MySQL 8.
- **Lý do:** Giải quyết triệt để tình trạng mất ảnh trên ephemeral filesystem của Render, giảm ~18.4 MB khỏi Docker image và tối ưu RAM/kết nối cho Render + Aiven mà không thay đổi schema 3NF hay làm ảnh hưởng quy trình dev/test local.
