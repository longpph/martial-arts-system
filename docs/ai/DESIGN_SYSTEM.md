# DESIGN_SYSTEM — Hệ thống Thiết kế Giao diện ("Lạc Việt Võ Đường" — Rèn Thân Vững Chí · Khơi Nguồn Võ Đạo)

> Cập nhật lần cuối: 2026-12-06  
> Nguồn tham chiếu: Kho `nextlevelbuilder/ui-ux-pro-max-skill` (`.agents/skills/ui-ux-pro-max/`, tổng hợp **Storytelling-Driven + Nature Distilled + Organic Biophilic + Soft UI Evolution + Glassmorphism nhẹ**, chuyển hóa sang **Thymeleaf + HTML5 + CSS3 thuần + JS thuần** theo `ADR-004` và Nhóm E trong `docs/ai/rules/ai-coding-rules.md`)  
> Trạng thái: **Đã chốt — Nguồn chân lý duy nhất (Single Source of Truth) cho toàn bộ giao diện `martial_arts_system`**

---

## 1. Định hướng Phong cách (Visual Direction — v3.0 Lạc Việt Mềm Mại & Hiện Đại)

Hệ thống lấy cảm hứng từ tinh thần **Rèn Thân Vững Chí · Khơi Nguồn Võ Đạo** (phù hợp đa bộ môn Việt Nam lẫn quốc tế): mềm mại, uyển chuyển, đậm hồn văn hóa dân tộc với **bộ hình ảnh Trống Đồng Ngọc Lũ & Chim Lạc đích thực** (`static/images/*`), đan xen nhịp điệu giao diện web hiện đại (thoáng đãng, bo cong mềm, kính mờ nhẹ, bóng đổ lụa ấm áp):

| Bề mặt giao diện | Phong cách chủ đạo | Mục tiêu trải nghiệm |
| :--- | :--- | :--- |
| **Public Website** *(Guest: Trang chủ 5 chương, Môn võ, Võ sư & HLV, Gói học, Đăng nhập/Đăng ký)* | **Storytelling-Driven + Nature Distilled + Vietnamese Heritage SVG Art** | Giàu cảm xúc và bản sắc Việt Nam (Mặt Trống Đồng Ngọc Lũ với 6 Chim Lạc bay xoay dịu, đường cong sóng mây lụa, hoa sen chia chương, thẻ kính mờ hiện đại); dung hòa mượt giữa võ cổ truyền có thang đai và võ đối kháng hiện đại (Boxing, MMA, Sanda). |
| **Operational Dashboard** *(Student / Instructor / Staff / Admin)* | **Soft UI Evolution trên nền Giấy Dó kem sáng** | Sidebar Sơn Mài gỗ gụ ấm (`#22120F`) bo tròn mềm với watermark Trống Đồng mờ ở chân; Topbar kính mờ nhẹ; vùng bảng dữ liệu & form nền sáng sạch tuyệt đối (`#FAF6EE` / `#FFFDF9`) để làm nổi bật chính xác mọi badge màu đai (`belt_ranks.color_hex`). |

---

## 2. CSS Design Tokens (`src/main/resources/static/css/tokens.css`)

> **Quy tắc bắt buộc:** Mọi màu sắc, font chữ, khoảng cách, bo góc và bóng đổ phải tham chiếu các biến `:root` trong `tokens.css`. Không hardcode mã hex rải rác trong component CSS hay HTML *(ngoại lệ duy nhất: `beltRank.colorHex` từ DB)*.

- **Brand & Heritage Palette:**
  - **Sơn Mài Gỗ Gụ Ấm (Chrome tối):** `--color-chrome-bg: #22120F`, `--color-chrome-deep: #170C0A`, `--color-chrome-surface: #301A15`, chỉ viền vàng kim mờ `--color-chrome-border: rgba(229, 188, 110, 0.22)`, chữ kem `--color-chrome-text: #FDF8F0`, chữ phụ `--color-chrome-muted: #D5C3B0`.
  - **Đỏ Son Mài:** `--color-primary: #A92323` (hover `#8B1B1B`).
  - **Vàng Kim Trống Đồng:** `--color-accent: #C58E32`, `--color-accent-bright: #E5BC6E` (CTA vàng kim, họa tiết trống đồng & chim lạc).
  - **Ngọc Bích Trầm:** `--color-jade: #1F5E4B`, `--color-jade-soft: #E6F2EE` (điểm nhấn võ đạo cổ truyền & cân bằng sắc ấm).
  - **Lụa Kem Giấy Dó (Bề mặt sáng):** `--color-bg: #FAF6EE`, `--color-surface: #FFFDF9`, `--color-surface-muted: #F3ECE0`, `--color-border: #E6DCCB`, chữ mực nho ấm `--color-text: #261B16`, `--color-text-muted: #6B584E` *(WCAG AA ≥ 4.5:1)*.
- **Hình khối mềm mại hiện đại:** `--radius-sm: 8px`, `--radius-md: 14px`, `--radius-lg: 22px`, `--radius-xl: 28px`, `--radius-pill: 9999px`; bóng đổ ấm nhiều tầng (`--shadow-xs/sm/md`), nút CTA dạng pill mềm.

---

## 3. Typography & Hỗ trợ Tiếng Việt
- **Google Fonts Import** *(đặt trong `<head>` của `public-layout.html` và `dashboard-layout.html`)*:
  ```html
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=EB+Garamond:ital,wght@0,600;0,700;1,600;1,700&display=swap" rel="stylesheet">
  ```
- **Heading (`EB Garamond`, hỗ trợ đầy đủ tiếng Việt & `italic`):** Font serif cổ điển cân đối, nét chắc và dễ đọc hơn `Cormorant Garamond` ở kích thước vừa và nhỏ nhưng vẫn giữ khí chất võ học truyền thống.
- **Body, Form & Table (`Be Vietnam Pro`):** Thiết kế tối ưu cho tiếng Việt hiện đại, rõ nét trên bảng số liệu (`tabular-nums`) và biểu mẫu dài.

---

## 4. Kiến trúc file CSS3 thuần (`src/main/resources/static/css/`)
Tuân thủ **Nhóm E** trong `ai-coding-rules.md` (chỉnh sửa selector sẵn có, không phình CSS):
1. `tokens.css` — Toàn bộ `:root` Design Tokens.
2. `base.css` — Reset tối giản, typography mặc định, focus ring (`:focus-visible`), `@media (prefers-reduced-motion: reduce)`.
3. `components.css` — Thành phần dùng chung (`.btn`, `.btn--gold`, `.card`, `.badge`, `.badge--jade`, `.belt-badge`, `.table-wrap`, `.form-group`, `.alert`, `.empty-state`, `.meta-list`, `.belt-list`, `.checkbox-pill`).
4. `public.css` — Layout trang công khai 5 chương (navbar kính mờ sơn mài, hero Trống Đồng & Chim Lạc xoay dịu + thẻ glassmorphism + sóng mây lụa, chương Triết lý Cương Nhu, Tinh hoa Bộ môn, Đội ngũ Võ sư, Học phí minh bạch, CTA Banner cặp Chim Lạc, Thời khóa biểu cố định 5 khung giờ × 7 ngày `/classes` với thẻ cố định `136px`, footer 3 cột; `--container-max: 1360px`, `--container-wide: 1460px`).
5. `dashboard.css` — Layout nội bộ (sidebar Sơn Mài gỗ gụ bo tròn mềm + watermark Trống Đồng ở chân, topbar kính mờ, vùng nội dung `.dashboard-content` rộng `1560px` sáng sạch cho bảng/form).

---

## 5. Đặc tả Tài nguyên Hình ảnh Văn hóa Thực tế (Wikimedia Commons) & Component Võ thuật
- **Nguồn ảnh thực tế (không dùng ảnh AI):** Tải trực tiếp từ Wikimedia Commons (`File:Trống đồng Đông Sơn.svg` & `File:Vòng tròn Chim Lạc.svg`), chỉ tinh chỉnh bảng màu giữ nguyên kênh trong suốt để khớp tuyệt đối từng bề mặt:
  - **Nền Trống Đồng Ngọc Lũ làm mờ toàn trang (`static/images/dong-son-drum-bg.png`):** Màu vàng đồng cổ `#9A6E2A` trên nền trong suốt, phủ cố định dưới nội dung qua `body::before` (`filter: blur(2.2px)`, `opacity: 0.18`).
  - **Hero Trống Đồng & Background mờ Hero (`static/images/dong-son-drum-gold.png`):** Màu vàng kim `#E5BC6E` trên nền trong suốt, vừa làm nền mờ cho phần Hero (`.hero::before`, `filter: blur(3.5px)`, `opacity: 0.13`) giữ nguyên màu Sơn Mài `#22120F`, vừa làm mặt Trống Đồng xoay dịu bên phải Hero và watermark chân Sidebar.
  - **Logo & Banner Chim Lạc thật (`static/images/chim-lac-emblem-gold.png` & `logo-chim-lac.svg`):** Vòng tròn 5 Chim Lạc Đông Sơn & mặt trời 14 tia màu vàng kim trên nền huy hiệu đỏ son ở `navbar.html`, `sidebar.html`, `footer.html` và đối xứng 2 bên `.cta-banner`.
- **Belt Badge (`fragments/belt-badge.html`):** Luôn kèm chấm tròn màu đai (`14×14px` có viền `1.5px solid var(--color-border-strong)` để Đai Trắng/Vàng không chìm trên nền trắng kem) + tên đai dạng chữ.
