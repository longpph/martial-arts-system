# AI Coding Rules — Quy tắc bắt buộc cho mọi phiên AI Agent

> Mọi AI Agent (hoặc lập trình viên) làm việc trên kho mã nguồn `martial_arts_system` **BẮT BUỘC** tuân thủ đầy đủ các nhóm quy tắc dưới đây để giữ mã nguồn sạch, đúng kiến trúc Java Backend và nhất quán xuyên suốt các phiên làm việc.

---

## Nhóm A — Clean Code

| Rule | Quy định bắt buộc |
| :--- | :--- |
| **Single Responsibility (SRP)** | Một class chỉ nên đảm nhận một trách nhiệm chính duy nhất; tránh tạo "God Service" hay "God Controller". |
| **DRY (Don't Repeat Yourself)** | Không lặp lại logic nghiệp vụ hoặc logic kiểm tra (vd: tách helper/service chung cho chống trùng lịch, tính sĩ số, kiểm tra quyền sở hữu). |
| **KISS (Keep It Simple, Stupid)** | Ưu tiên giải pháp đơn giản, dễ đọc, dễ bảo trì; không trừu tượng hóa thừa mức cần thiết. |
| **YAGNI (You Aren't Gonna Need It)** | Không xây dựng chức năng, bảng, endpoint hoặc cấu hình chưa có trong yêu cầu/Sprint hiện tại. |
| **Naming** | Tên class, method, biến, constant, enum phải rõ nghĩa, đúng thuật ngữ nghiệp vụ võ đường (tiếng Anh chuẩn, không viết tắt khó hiểu). |
| **Method Size** | Method ngắn gọn, tập trung vào một nhiệm vụ rõ ràng; tách private helper method khi một hàm xử lý nhiều bước logic. |
| **Magic Numbers / Strings** | Không dùng số hoặc chuỗi cố định rải rác trong code (vd: `12` giờ hủy lịch, `48` giờ điểm danh, `7..30` ngày bảo lưu, tiền tố mã `HV`/`HLV`/`INV`) — đưa vào `constant/` hoặc `enum`. |
| **Comments** | Comment chỉ dùng để giải thích **lý do / quy tắc nghiệp vụ / đánh đổi kỹ thuật (Why)**, không mô tả lại những gì code đã tự nói rõ (What). |

---

## Nhóm B — Architecture & Design (Java Backend)

AI **BẮT BUỘC** tuân thủ 10 nguyên tắc kiến trúc sau:
1. **Không viết business logic trong Controller.**
2. **Controller chỉ tiếp nhận request, validate đầu vào (`@Valid` + `BindingResult`), gọi Service và trả response (View / Redirect / JSON).**
3. **Service xử lý toàn bộ nghiệp vụ** (`@Transactional`, kiểm tra quy tắc `BR-xxx`, khóa đồng thời, điều phối nhiều Repository/Service).
4. **Repository chỉ chịu trách nhiệm truy vấn và lưu trữ dữ liệu** (Spring Data JPA / JPQL / DTO Projection), không chứa luồng nghiệp vụ.
5. **DTO dùng để giao tiếp với bên ngoài** (ưu tiên Java `record` cho REST API payload, Form DTO nhạy cảm và View Summary DTO).
6. **Entity đại diện cho dữ liệu được quản lý bởi JPA**, ánh xạ trực tiếp schema 3NF trong `docs/ai/DATABASE.md`.
7. **Tuyệt đối không trả Entity trực tiếp ra REST API (`/api/v1/**`).**
8. **Không để Repository phụ thuộc vào Controller** (và cấm inject `Repository` trực tiếp vào `Controller`).
9. **Không tạo dependency ngược giữa các layer** — chiều phụ thuộc chuẩn duy nhất: `Controller → Service → Repository → Model/Entity`.
10. **Không tự ý thay đổi kiến trúc hiện tại** (package, tech stack, pattern đã chốt trong `ARCHITECTURE.md` & `DECISIONS.md`) khi chưa được người dùng yêu cầu.

---

## Nhóm C — Tech Stack, JPA & Chuẩn hóa 3NF

- **Môi trường & Build:** Java 21 + Spring Boot 3.5.16 + Maven Wrapper. Luôn chạy bằng `.\mvnw.cmd` trên Windows PowerShell (`JAVA_HOME` trỏ JDK 21; `java` trên `PATH` có thể là JDK 17).
- **CẤM thêm Lombok hoặc MapStruct** (ADR-005). Không ghi đè `<version>` cho thư viện đã thuộc `spring-boot-starter-parent` BOM.
- **CẤM dùng React/Vue/Angular** cho Web MVC (chỉ dùng Thymeleaf + HTML5 + CSS3 + JS thuần).
- **Viết tay JPA Entity chuẩn an toàn:**
  - Tự viết constructor không tham số, constructor tiện ích, getter/setter.
  - `equals`/`hashCode`/`toString` tuyệt đối không chạm vào field quan hệ `LAZY` (so sánh an toàn với Hibernate proxy theo `id != null && Objects.equals(id, other.id)` và `getClass().hashCode()`).
- **Fetch & `open-in-view=false`:**
  - Mọi `@ManyToOne` và `@OneToOne` phải để `fetch = FetchType.LAZY`.
  - Luôn tải đủ dữ liệu trong Service/Repository bằng `JOIN FETCH`, `@EntityGraph`, hoặc DTO Projection trước khi trả về Controller/Thymeleaf để tránh `LazyInitializationException` và N+1 query.
- **Tôn trọng chuẩn 1NF – 2NF – 3NF (ADR-008):**
  - Không thêm lại cột dẫn xuất/cache (`current_students`, `average_rating`, `total_reviews`, `total_score`).
  - Không thêm lại cột phụ thuộc bắc cầu (`martial_art_id` trên `user_belts`/`belt_promotions`, `instructor_profile_id` trên `reviews`).
  - Không thêm lại `emergency_contact_*` trên `student_profiles`.
  - Không dùng `CascadeType.REMOVE` hay xóa cứng (`DELETE`) trên các bảng tài chính và lịch sử (BR-012).
- **Kiểu dữ liệu chuẩn:** Dùng `BigDecimal` cho tiền tệ/điểm số (cấm `double`/`float`); dùng `LocalDate`, `LocalTime`, `LocalDateTime` theo múi giờ `Asia/Ho_Chi_Minh`.

---

## Nhóm D — Security, Form Binding & Bất biến Nghiệp vụ

- **Bảo mật cấu hình:** Tuyệt đối không hardcode hoặc commit mật khẩu MySQL, JWT secret, OAuth2 secret hay API key cổng thanh toán.
- **Chống Mass Assignment (ADR-006):**
  - Luôn dùng `@Valid` + `BindingResult` khi nhận form.
  - Khi cập nhật bản ghi: load Entity từ DB theo `id` trong Service rồi sao chép tường minh các trường được phép sửa — cấm `repository.save(entityFromForm)`.
  - Với form có trường nhạy cảm (`roles`, `status`, `price`, `totalAmount`, `approvedByAdmin`...), dùng Form DTO riêng hoặc `@InitBinder` + `setAllowedFields(...)`.
- **Mẫu PRG & Ownership Check:** Sau `POST` thành công trên MVC luôn trả `redirect:...` kèm `RedirectAttributes`. Với `/student/**` và `/instructor/**`, Service bắt buộc xác minh dữ liệu thuộc về user đang đăng nhập (chống IDOR).
- **Các bất biến nghiệp vụ lõi cần giữ đúng:**
  - Môn `has_belt_system = false` (Boxing, MMA, Sanda...): chặn tạo `belt_ranks`, chặn khởi tạo đai trắng, chặn tạo `belt_promotions`.
  - Lên đai: Học viên không tự đăng ký; Thầy đề xuất & chấm cuối buổi tập (miễn phí) → **Admin phê duyệt (`APPROVED`)** mới cập nhật `user_belts` trong 1 `@Transactional`.
  - Thanh toán: Thu đủ 1 lần (không `PARTIALLY_PAID`), tách `payments` theo `PaymentGatewayStrategy`; đặt lẻ 1-1 thì Thầy xác nhận trước (`AWAITING_PAYMENT`) mới sinh hóa đơn.
  - Chuyển lớp: Chạy trong `@Transactional`, kiểm tra chỗ trống lớp đích (dùng lock chống overbooking) và ghi vết vào `class_transfers`.

---

## Nhóm E — Frontend (Thymeleaf, HTML, CSS, JS thuần)

> Tham chiếu bắt buộc: `docs/ai/DESIGN_SYSTEM.md` ("Modern Dojo" Hybrid) và skill `.agents/skills/ui-ux-pro-max/`.

1. **Ưu tiên chỉnh sửa selector CSS có sẵn:** Khi cần thay đổi giao diện của một thành phần đã tồn tại, **bắt buộc tìm và chỉnh sửa trực tiếp selector/rule đang có** thay vì thêm selector mới trùng mục đích hoặc viết rule đè ở cuối file CSS. Chỉ tạo selector mới khi thực sự xuất hiện thành phần hoặc trạng thái giao diện mới chưa từng tồn tại.
2. **Dùng CSS Custom Properties (`:root` variables):** Tập trung màu sắc, font chữ, spacing, border-radius, shadow trong `static/css/tokens.css` theo `docs/ai/DESIGN_SYSTEM.md` — không hardcode mã màu/kích thước rải rác.
3. **Hạn chế tối đa inline `style` và cấm lạm dụng `!important`:** Không viết `style="..."` trực tiếp trong HTML/Thymeleaf *(chỉ ngoại lệ cho giá trị động từ DB như màu đai `beltRank.colorHex`)*; không dùng `!important` để chữa cháy xung đột specificity.
4. **Dùng SVG Vector Icons, không dùng Emoji làm icon hệ thống:** Dùng bộ SVG icon thống nhất (Lucide SVG, `stroke-width="1.75"`), gắn `aria-hidden="true"` cho icon trang trí và `aria-label` cho nút chỉ có icon.
5. **Tái sử dụng Layout & Fragments (DRY cho HTML):** Các thành phần lặp lại (`navbar`, `sidebar`, `footer`, `alerts`, `pagination`, `belt-badge`...) phải tách vào `templates/layout/` và `templates/fragments/`, gọi qua `th:replace` / `th:insert`, không copy-paste khối HTML giữa các trang.
6. **View mỏng — không viết logic nghiệp vụ trong Thymeleaf:** Template chỉ render dữ liệu, format hiển thị và kiểm soát hiển thị theo `sec:authorize`; mọi phép tính/tổng hợp dữ liệu phải chuẩn bị sẵn từ Service/DTO.
7. **JavaScript thuần gọn gàng, tách file:** Đặt script trong `static/js/` theo chức năng, không viết `<script>` inline dài trong từng template HTML và không lặp lại cùng một logic xử lý DOM/sự kiện.
8. **Semantic HTML, WCAG & Responsive:** Dùng đúng thẻ ngữ nghĩa (`header`, `nav`, `main`, `section`, `form`, `label` gắn `for`), giữ `:focus-visible`, hỗ trợ `prefers-reduced-motion` và đảm bảo bố cục không vỡ trên mobile `375px`, tablet và desktop.

---

## Nhóm F — Quy trình Phiên làm việc & Kiểm chứng cho AI

- **Đầu phiên:** Đọc `docs/ai/HANDOFF.md`, `CURRENT_STATE.md`, `PROJECT_CONTEXT.md`, `DECISIONS.md` và file này; đọc thêm `DATABASE.md`, `BUSINESS_RULES.md`, `API_SPECIFICATION.md`, `ARCHITECTURE.md` tương ứng với tác vụ.
- **Kiểm chứng trước khi hoàn tất code:** Sau khi sửa code Java, luôn chạy tối thiểu `.\mvnw.cmd -B test-compile` (hoặc `.\mvnw.cmd -B test` khi đã có test) để xác nhận build xanh trước khi báo xong.
- **Cuối phiên:** Cập nhật ngắn gọn, chính xác `docs/ai/CURRENT_STATE.md` và `docs/ai/HANDOFF.md` để phiên sau không bị mất ngữ cảnh.
