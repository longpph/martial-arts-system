# BUSINESS_RULES — Quy tắc nghiệp vụ (v2.0 — Đã chốt)

> Cập nhật lần cuối: 2026-12-09  
> Trạng thái: **Đã chốt đầy đủ (15 Business Rules, Ma trận RBAC, State Transitions & Edge Cases)**

## 1. Vai trò người dùng & Ma trận Phân quyền (Multi-Role RBAC)

Một tài khoản `users` có thể đồng thời mang nhiều vai trò (`user_roles`). Quyền hạn được phân tách rõ theo nguyên tắc *Least Privilege*:

| Vai trò | Mã Role | Trách nhiệm chính | Giới hạn (Cấm làm) |
| :--- | :--- | :--- | :--- |
| **Khách vãng lai** | *(Anonymous)* | Xem môn võ, thang đai, hồ sơ Thầy (đai, chứng chỉ, đánh giá), lịch lớp cố định, gói học; gửi yêu cầu tập thử (`trial_requests`). | Không ghi danh, không đặt lịch 1-1, không xem dữ liệu cá nhân học viên. |
| **Học viên** | `ROLE_STUDENT` | Ghi danh lớp cố định / mua gói 1-1, đặt lịch 1-1, thanh toán online, theo dõi lịch/điểm danh/đai, xem hồ sơ cá nhân (chỉ đọc) & đổi mật khẩu, xem thông báo lên đai từ Thầy, gửi đánh giá. | **Không tự sửa thông tin cá nhân/hồ sơ võ sinh** (liên hệ Lễ tân/Admin), **không tự đăng ký thi lên đai**, không sửa điểm danh, không tự đổi trạng thái hóa đơn/đai. |
| **Thầy / HLV** | `ROLE_INSTRUCTOR` | Khai báo lịch rảnh 1-1, duyệt/từ chối/báo bận 1-1, điểm danh & nhận xét buổi dạy, **chủ động đề xuất học viên lên đai, chọn buổi kiểm tra cuối giờ & chấm điểm**. | Không thu tiền/sửa hóa đơn, không tự tạo/xóa lớp, **không tự chốt cấp đai** (phải chờ Admin duyệt). |
| **Nhân viên / Lễ tân** | `ROLE_STAFF` | Xử lý `trial_requests`, ghi danh tại quầy, thu học phí & xác nhận thanh toán tại quầy/CK, duyệt bảo lưu, chuyển lớp (`class_transfers`), gán Thầy dạy thay. | Không sửa danh mục môn/đai/giá gốc, không quản lý tài khoản Admin/Staff, không duyệt lên đai, không duyệt hoàn tiền, không xóa cứng. |
| **Quản trị viên** | `ROLE_ADMIN` | Cấu hình môn võ, thang đai, phòng tập, gói học; quản lý nhân sự, chuyên môn, chứng chỉ & đai HLV; mở/đóng lớp; **phê duyệt kết quả lên đai & cấp đai mới**; duyệt hoàn tiền; ẩn/hiện đánh giá; xem báo cáo tổng thể. | Không xóa cứng dữ liệu tài chính, lịch sử học, chuyển lớp hoặc lịch sử đai. |

---

## 2. Quy tắc nghiệp vụ cốt lõi (Core Business Rules)

| Mã BR | Nhóm | Nội dung chi tiết |
| :--- | :--- | :--- |
| **BR-001** | Đa vai trò & Hồ sơ | Một `user` có thể có nhiều `role`, nhưng chỉ tạo bảng profile tương ứng với role đang có (`student_profiles`, `instructor_profiles`, `staff_profiles`). Lịch sử đai của cả Học viên và Thầy lưu chung trong `user_belts` theo `user_id`. |
| **BR-002** | Chống trùng lịch & Tách phòng | Tuyệt đối không cho phép 1 Thầy hoặc 1 Phòng tập có 2 lịch giao nhau (`start1 < end2 AND start2 < end1` cùng ngày) giữa `class_sessions` (`SCHEDULED`) và `private_sessions` (`AWAITING_PAYMENT`, `CONFIRMED`), và kiểm tra trùng lịch cố định theo thứ trong tuần ngay trên `class_schedules` khi tạo/sửa lớp nhóm. **Tách biệt phòng tập:** kèm 1-1 tự động gán phòng `PRIVATE_ZONE` đang hoạt động (khóa bi quan, cấm phòng lớp nhóm); lớp nhóm cấm chọn phòng `PRIVATE_ZONE`. Kiểm tra lên đai diễn ra cuối buổi tập có sẵn nên không tạo xung đột phòng/giờ mới. |
| **BR-003** | Chuyên môn Thầy | Thầy chỉ được dạy lớp nhóm (`can_teach_group=true`), dạy thay, dạy kèm 1-1 (`can_teach_private=true`), hoặc đề xuất/chấm `belt_promotions` cho bộ môn tồn tại trong `instructor_specialties` của mình. |
| **BR-004** | Sĩ số & Trình độ lớp | Học viên chỉ được ghi danh hoặc chuyển vào `martial_classes` khi số `enrollments` `ACTIVE` của lớp `< max_students`. Nếu `martial_art.has_belt_system = TRUE`, đai hiện tại của học viên ở môn đó (`user_belts.is_current = true`) phải thuộc `[min_belt_rank, max_belt_rank]` (chưa từng học môn đó mặc định xem như `level_order = 1`). Nếu `has_belt_system = FALSE` (Boxing, MMA, Sanda...), đối chiếu theo `skill_level`. |
| **BR-005** | Gói học & Thanh toán 1 lần | **1 gói lớp nhóm = 1 lớp cố định** (`enrollments.martial_class_id`). Hóa đơn (`invoices`) thu đủ **1 lần** (`PAID`, không có `PARTIALLY_PAID`) qua 2 phương thức `CASH` (Tiền mặt tại quầy) hoặc `BANK_TRANSFER` (Chuyển khoản kèm ảnh biên lai `proof_image_url`, khóa gửi lặp khi đang có minh chứng `PENDING` chờ Staff xác nhận); mỗi hóa đơn có tối đa 1 `payment` đạt `SUCCESS`. `enrollments` chỉ `ACTIVE` khi hóa đơn đạt `PAID` (khi hết `end_date` hoặc `remaining_sessions == 0` chuyển `EXPIRED` / `COMPLETED`). |
| **BR-006** | Bảo lưu & Chuyển lớp | Gói lớp nhóm chỉ được bảo lưu tối đa **1 lần** trong kỳ hạn (`7` đến `30` ngày, không lùi `pause_start_date` về quá khứ hoặc trước `start_date`); khi mở lại, khóa lớp kiểm tra trạng thái còn mở & còn chỗ trống rồi cộng đúng số ngày bảo lưu thực tế vào `end_date`. Khi **Chuyển lớp**, thực hiện trong 1 `@Transactional`: khóa ghi danh & khóa lớp đích kiểm tra sĩ số & trình độ → đổi `enrollments.martial_class_id` → khởi tạo đai nhập môn nếu chuyển sang bộ môn có đai mới → hoàn các hồ sơ `belt_promotions` `SCHEDULED` gắn buổi tương lai của lớp cũ về `NOMINATED` → lưu vết vào `class_transfers`. |
| **BR-007** | Đặt lịch & Hủy lịch 1-1 | Với đặt lẻ 1-1 (`enrollment_id = NULL`), **Thầy xác nhận trước** (`PENDING` → `AWAITING_PAYMENT`) hệ thống mới sinh `invoices`; học viên thanh toán đủ 1 lần mới chuyển `CONFIRMED` (quá hạn thanh toán tự hủy để nhả slot). Với gói 1-1 đã mua, Thầy xác nhận chuyển thẳng `CONFIRMED`. Hủy lịch: HV chỉ hủy trước giờ bắt đầu (hủy `>= 12h` không trừ buổi; hủy `< 12h` hoặc `NO_SHOW` trừ 1 buổi). Thầy chỉ báo bận trước giờ kết thúc → `CANCELLED_BY_INSTRUCTOR` (không trừ buổi, báo Staff/HV). |
| **BR-008** | Quy tắc điểm danh | Chỉ được phép điểm danh lớp nhóm (`attendances`), hoàn thành/vắng mặt buổi 1-1 (`COMPLETED`/`NO_SHOW`), chấm điểm lên đai và điều chỉnh trạng thái 1-1 từ **giờ bắt đầu buổi học** đến tối đa **48 giờ** sau khi kết thúc (không ai, kể cả Admin, được điểm danh trước giờ bắt đầu). Quá 48 giờ chỉ `ROLE_ADMIN` được chỉnh sửa tại `/admin/sessions` (và tự động hoàn/trừ buổi gói 1-1 nguyên tử khi đổi giữa `CONFIRMED` ↔ `COMPLETED` ↔ `NO_SHOW`). |
| **BR-009** | Đề xuất & Kiểm tra lên đai | Chỉ áp dụng cho môn `has_belt_system = TRUE`. **Học viên không tự đăng ký lên đai.** **Chỉ HLV trực tiếp giảng dạy học viên** (lớp nhóm đang học/bảo lưu hoặc kèm 1-1 đã xác nhận/hoàn thành ở bộ môn đó) mới thấy và chủ động tạo `belt_promotions` cho cấp đai kế tiếp (`target.level_order = current.level_order + 1`, cùng bộ môn) khi học viên đạt `min_sessions_required` (đếm buổi `PRESENT`/`LATE` + buổi 1-1 `COMPLETED` từ `achieved_date` gần nhất), đủ `min_months_required` và không có `invoices` quá hạn (`UNPAID`). Buổi kiểm tra gắn với lớp nhóm mà học viên đang ghi danh `ACTIVE` (hoặc buổi 1-1 của học viên) và **miễn phí** (không sinh hóa đơn). |
| **BR-010** | Phê duyệt 2 cấp & Tính nguyên tử lên đai | Thầy chấm đạt chuyển `belt_promotions` sang `PENDING_APPROVAL`; **Admin phê duyệt (`APPROVED`)** mới cấp đai (xác minh đai hiện tại vẫn khớp `current_belt_rank_id` để chống duyệt hồ sơ cũ). Trong 1 `@Transactional`: đánh dấu đai cũ cùng bộ môn của `user` trên `user_belts` thành `is_current = false` → thêm bản ghi đai mới (`is_current = true`) kèm `certificate_code` duy nhất. Tại mọi thời điểm, 1 `user` có tối đa 1 `is_current = true` cho mỗi bộ môn. |
| **BR-011** | Đánh giá trung thực | Học viên chỉ gửi `reviews` cho `private_session` đã `COMPLETED` (tối đa 1 review/buổi) hoặc cho `martial_class` đã có `enrollment` và điểm danh (`PRESENT`/`LATE`) ít nhất **3 buổi**. Điểm rating trung bình và tổng số review của Thầy được tính động qua truy vấn/DTO (chuẩn 3NF). |
| **BR-012** | Xóa mềm & An toàn dữ liệu | Không xóa cứng (`DELETE`) các bảng tài chính (`invoices`, `payments`), lịch sử học & chuyển lớp (`enrollments`, `class_transfers`, `attendances`), lịch sử đai (`user_belts`, `belt_promotions`). Vô hiệu hóa bằng `status` hoặc `is_active`. |
| **BR-013** | Xử lý đồng thời (Concurrency) | Sử dụng Pessimistic Write Lock (`@Lock(PESSIMISTIC_WRITE)`) trên `martial_classes` (kết hợp `@Version`) khi ghi danh/chuyển lớp để chống vượt sĩ số; dùng `@Version` + kiểm tra trong `@Transactional` trên `private_sessions` để chống đặt trùng slot 1-1. |
| **BR-014** | Toàn vẹn tham chiếu XOR | - `invoices`: đúng 1 trong 2 cột (`enrollment_id`, `private_session_id`) khác `NULL`.<br>- `reviews`: đúng 1 trong 2 cột (`martial_class_id`, `private_session_id`) khác `NULL`.<br>- `belt_promotions`: tối đa 1 trong 2 cột (`class_session_id`, `private_session_id`) khác `NULL`, và bắt buộc đúng 1 cột khác `NULL` khi ở trạng thái `SCHEDULED`. |
| **BR-015** | Chính sách & Luồng Hoàn tiền 2 cấp | - **Gói tập nhóm (`GROUP_MONTHLY` / `GROUP_COURSE`):** Học viên / Lễ tân chỉ được tạo yêu cầu hoàn tiền (`refund_requests`) khi hóa đơn `PAID`, lập **dưới 7 ngày**, ghi danh đang `ACTIVE`/`PAUSED` và **chưa phát sinh bất kỳ bản ghi điểm danh nào** của học viên ở lớp đó (kể cả lớp cũ trước khi chuyển lớp). Số tiền hoàn = **`70%` giá trị hóa đơn** (khấu trừ `30%` phí).<br>- **Gói kèm 1-1 (`PRIVATE_1ON1`):** Áp dụng khi ghi danh `ACTIVE`/`PAUSED` và `remaining_sessions > 0`. Số tiền hoàn = **`(giá hóa đơn / tổng số buổi) × số buổi còn lại × 0.70`** (tính lại theo số buổi còn lại tại thời điểm Admin duyệt).<br>- **Buổi lẻ 1-1 không theo gói:** Hoàn **100%** khi HLV báo bận (`CANCELLED_BY_INSTRUCTOR`) hoặc hủy đúng hạn `>= 12h`; **chặn hoàn tiền** nếu buổi đã `COMPLETED`, `NO_SHOW`, hoặc hủy sát giờ `< 12h`.<br>- **Phê duyệt 2 cấp:** Student/Staff gửi `PENDING` (chặn trùng) → Admin xem xét tại `/admin/refunds` (`APPROVED` / `REJECTED`). Khi `APPROVED`, khóa bi quan `Invoice` → `REFUNDED`, `Payment` → `REFUNDED`, hủy `Enrollment` / `PrivateSession` liên kết và hoàn mọi `BeltPromotion` `SCHEDULED` gắn buổi học/buổi 1-1 liên quan về `NOMINATED`. |

---

## 3. Quy tắc kiểm tra dữ liệu đầu vào (Validation Rules)
- **Tài khoản (`users`):**
  - `email`: đúng định dạng `@Email`, tối đa 150 ký tự, duy nhất (không phân biệt hoa thường).
  - `password` (đăng ký LOCAL): tối thiểu 8 ký tự, khuyến nghị có chữ hoa, chữ thường và số; lưu bằng `BCryptPasswordEncoder`.
  - `full_name`: bắt buộc (`@NotBlank`), độ dài 2–120 ký tự.
  - `phone`: định dạng SĐT Việt Nam (`^(0|\+84)[35789]\d{8}$`), tối đa 20 ký tự.
- **Lớp học & Lịch học:**
  - `start_time < end_time` (cả `class_schedules`, `class_sessions`, `instructor_availabilities`, `private_sessions`).
  - `start_date <= end_date` (nếu `end_date != null`).
  - `1 <= max_students <= room.max_capacity`.
  - Nếu `martial_art.has_belt_system = TRUE` và cả `min_belt_rank_id`, `max_belt_rank_id` khác `NULL`: cả hai phải thuộc đúng `martial_art_id` và `min.level_order <= max.level_order`.
  - Nếu `martial_art.has_belt_system = FALSE`: `min_belt_rank_id` và `max_belt_rank_id` phải là `NULL`.
- **Gói học & Hóa đơn:**
  - `price`, `subtotal_amount`, `total_amount >= 0`; `0 <= discount_amount <= subtotal_amount`; `total_amount = subtotal_amount - discount_amount`.
  - Với `GROUP_MONTHLY` / `GROUP_COURSE`: `duration_days > 0`. Với `PRIVATE_1ON1`: `total_sessions > 0`.
  - Bảo lưu: `7 <= pause_days <= 30` và `pause_count == 0`.
- **Lên đai & Đánh giá:**
  - Điểm thành phần `technique_score`, `sparring_score`, `theory_score`: trong khoảng `0.00` đến `10.00`.
  - `reviews.rating`: số nguyên `1` đến `5`.
  - `instructor_certifications`: nếu có cả `issued_date` và `expiry_date` thì `issued_date <= expiry_date`.

---

## 4. Luồng trạng thái (State Transitions)

### 4.1. `MartialClass`
`DRAFT` → `OPEN` → `IN_PROGRESS` → `COMPLETED` *(có thể chuyển `CANCELLED` từ `DRAFT`/`OPEN` khi chưa có học viên học)*

### 4.2. `ClassSession`
`SCHEDULED` → `COMPLETED` | `CANCELLED`

### 4.3. `Enrollment`
- `PENDING_PAYMENT` → `ACTIVE` *(khi hóa đơn `PAID`)* | `CANCELLED` *(quá hạn hoặc hủy trước khi trả)*
- `ACTIVE` → `PAUSED` *(tối đa 1 lần)* | `EXPIRED` *(hết `end_date`)* | `COMPLETED` *(hết `remaining_sessions` với gói 1-1)* | `CANCELLED` *(hoàn tiền/hủy)*
- `PAUSED` → `ACTIVE` *(hết kỳ bảo lưu, tự cộng `end_date`)*

### 4.4. `PrivateSession`
- **Dùng gói 1-1:** `PENDING` → `CONFIRMED` | `REJECTED` | `CANCELLED_BY_STUDENT`
- **Đặt lẻ 1-1:** `PENDING` → `AWAITING_PAYMENT` *(Thầy confirm → sinh invoice)* → `CONFIRMED` *(khi invoice `PAID`)* | `CANCELLED_BY_STUDENT` *(tự hủy quá hạn thanh toán)*
- **Sau `CONFIRMED` (từ giờ bắt đầu):** → `COMPLETED` | `NO_SHOW` *(HLV được điều chỉnh qua lại `CONFIRMED` ↔ `COMPLETED` ↔ `NO_SHOW` trong hạn 48h sau giờ kết thúc; quá 48h chỉ `ROLE_ADMIN` điều chỉnh tại `/admin/sessions`, kèm lý do bắt buộc & tự hoàn/trừ buổi gói nguyên tử)*; trước giờ bắt đầu có thể → `CANCELLED_BY_STUDENT`; trước giờ kết thúc có thể → `CANCELLED_BY_INSTRUCTOR`.

### 4.5. `Invoice` & `Payment`
- `Invoice`: `UNPAID` → `PAID` | `CANCELLED`; `PAID` → `REFUNDED` *(chỉ `ROLE_ADMIN` duyệt)*.
- `Payment`: `PENDING` → `SUCCESS` | `FAILED`; `SUCCESS` → `REFUNDED`.

### 4.6. `BeltPromotion`
- `NOMINATED` *(Thầy đề xuất)* → `SCHEDULED` *(chọn buổi tập cuối giờ)* | `CANCELLED`
- `SCHEDULED` → `PENDING_APPROVAL` *(Thầy chấm đạt)* | `FAILED` *(Thầy chấm không đạt)* | `CANCELLED`
- `PENDING_APPROVAL` → `APPROVED` *(Admin duyệt → cấp đai `user_belts`)* | `REJECTED` *(Admin từ chối)*

### 4.7. `TrialRequest`
`NEW` *(chỉ được chuyển `CONTACTED` hoặc `CANCELLED`)* → `CONTACTED` *(chỉ được xếp buổi → `SCHEDULED` hoặc `CANCELLED`)* → `SCHEDULED` *(có thể đổi buổi, chuyển thành Học viên → `CONVERTED`, hoặc `CANCELLED`)* → `CONVERTED` *(tạo tài khoản Học viên)*.

---

## 5. Trường hợp đặc biệt & Biên (Edge Cases)
1. **Đặt lẻ 1-1 quá hạn thanh toán:** Khi Thầy confirm buổi đặt lẻ (`AWAITING_PAYMENT`), `invoices.due_date` được đặt rõ ràng (ví dụ: trước giờ học 6 giờ hoặc trong vòng 24 giờ kể từ lúc Thầy duyệt, lấy mốc sớm hơn). Quá hạn mà chưa `PAID`, scheduled job (hoặc kiểm tra khi đặt mới) chuyển `invoice` → `CANCELLED` và `private_session` → `CANCELLED_BY_STUDENT` để giải phóng slot cho Thầy.
2. **Idempotency & Chống gửi trùng minh chứng thanh toán:** Kiểm tra trạng thái `Payment` & `Invoice` trong transaction (kèm khóa bi quan trên `Invoice`) khi Staff xác nhận `PAID` để tránh kích hoạt trùng 2 lần; khóa Học viên gửi lặp ảnh biên lai khi hóa đơn đã có bản ghi `BANK_TRANSFER` trạng thái `PENDING` đang chờ xác nhận.
3. **Chuyển lớp giữa chừng:** Điểm danh cũ vẫn gắn `class_session_id` của lớp cũ nên không bị mất; tổng số buổi tích lũy xét lên đai của học viên tính theo `martial_art_id` của các buổi `class_session` đã tham gia (`PRESENT`/`LATE`), do đó chuyển sang lớp khác cùng bộ môn vẫn giữ nguyên tiến độ tích lũy buổi học!
4. **Người dùng đa vai trò (Thầy học môn khác):** Khi HLV Boxing đăng ký làm Học viên lớp Taekwondo, hệ thống cấp thêm `ROLE_STUDENT`, tạo `student_profiles`, và khởi tạo Đai trắng Taekwondo trong `user_belts` mà không ảnh hưởng dữ liệu giảng dạy Boxing.
5. **Môn không có đai (`has_belt_system = FALSE`):** Mọi thao tác tạo `belt_ranks`, khởi tạo đai trắng khi ghi danh, hay tạo `belt_promotions` cho bộ môn này đều bị Service chặn với `BusinessRuleException`.
6. **Buổi học bị hủy (`class_sessions.status = CANCELLED`):** Nếu có `belt_promotions` ở trạng thái `SCHEDULED` gắn vào buổi đó, hệ thống tự động đưa `belt_promotions` về `NOMINATED` (`class_session_id = NULL`) để Thầy chọn lại buổi kiểm tra khác.
7. **Học viên chỉ có 1 đề xuất lên đai đang mở cho mỗi bộ môn:** Chặn Thầy tạo trùng `belt_promotions` mới khi học viên đã có bản ghi ở trạng thái `NOMINATED`, `SCHEDULED`, hoặc `PENDING_APPROVAL` cho cùng bộ môn đó.
