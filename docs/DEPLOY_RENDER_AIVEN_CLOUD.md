# Hướng dẫn từng bước triển khai dự án lên Render (Docker) + Aiven MySQL 8 + Cloud Storage (Cloudflare R2 / Supabase)

> Áp dụng cho dự án **Lạc Việt Võ Đường (`martial_arts_system`)** — Spring Boot 3.5.16 + Java 21 + MySQL 8 + 3D `<model-viewer>` (ADR-021).
> Tổng thời gian thực hiện lần đầu: khoảng **25–40 phút**.

---

## Chuẩn bị trước khi bắt đầu (Checklist 5 phút)

Trước khi đi vào 4 bước lớn, hãy đảm bảo bạn đã chuẩn bị sẵn:

1. **Mã nguồn đã push lên GitHub (hoặc GitLab):**
   - Kiểm tra nhanh bằng PowerShell tại `D:\java-spring-mvc\martial-arts-system`:
     ```powershell
     git status
     ```
   - Đảm bảo **KHÔNG** có `application-local.properties`, `.env`, hoặc `uploads/` trong danh sách commit (các file này đã nằm trong `.gitignore`).
   - Đảm bảo đã có các file mới trên Git: `Dockerfile`, `.dockerignore`, `.env.prod.example`, `pom.xml`, `S3StorageConfig.java`, `S3ImageStorageServiceImpl.java`, `PublicCatalogServiceImpl.java`.
   - Commit & push toàn bộ lên nhánh chính (vd: `main`):
     ```powershell
     git add .
     git commit -m "feat: add S3 cloud storage, cloud 3D model URL and Render/Aiven Docker config"
     git push origin main
     ```
2. **Tài khoản miễn phí cần có:**
   - **GitHub** (chứa repo dự án).
   - **Cloud Storage** — chọn **1 trong 2**:
     - **Cloudflare R2** *(Khuyên dùng: 10 GB miễn phí, 0đ phí băng thông tải 3D, cần add thẻ Visa/Master/PayPal để kích hoạt gói Free 0$)*.
     - **Supabase Storage** *(Không cần thẻ thanh toán: 1 GB miễn phí, 2 GB băng thông/tháng, hỗ trợ S3-compatible)*.
   - **Aiven** ([aiven.io](https://aiven.io/)) — dùng gói Free cho **MySQL 8** (không cần thẻ).
   - **Render** ([render.com](https://render.com/)) — dùng gói Free Web Service (Docker).
3. **Công cụ trên máy Windows:**
   - **MySQL Workbench** (hoặc DBeaver) để kết nối và nạp file `database/martial_arts_system_dev.sql` lên Aiven.
   - Mở sẵn file **Notepad** (hoặc trình ghi chú tạm) để lưu lại 7–10 thông số bí mật trong quá trình tạo dịch vụ, **tuyệt đối không lưu file này vào thư mục Git**.

---

## BƯỚC 1: Thiết lập Cloud Storage & Tải 5 mô hình 3D `.glb` lên Cloud

> Chọn **1A (Cloudflare R2)** *hoặc* **1B (Supabase Storage)** — code Java của bạn dùng chuẩn S3-compatible nên chạy mượt với cả hai.

---

### Phương án 1A: Dùng Cloudflare R2 (Khuyên dùng cho 3D `.glb`)

#### 1A.1. Tạo Bucket trên Cloudflare R2
1. Đăng nhập [dash.cloudflare.com](https://dash.cloudflare.com/).
2. Ở menu trái, chọn **R2 Object Storage** (nếu lần đầu, bấm kích hoạt gói Free 0$/tháng).
3. Bấm **Create bucket**:
   - **Bucket name:** `lacviet-media` (hoặc tên duy nhất viết thường, không dấu cách).
   - **Location:** `Automatic` (hoặc `Asia-Pacific (APAC)` cho gần Việt Nam).
   - Bấm **Create bucket**.

#### 1A.2. Bật Public URL (R2.dev) cho Bucket
1. Vào bucket `lacviet-media` vừa tạo → chuyển sang tab **Settings**.
2. Tìm mục **Public Access → R2.dev subdomain** → bấm **Allow Access** → gõ `allow` để xác nhận.
3. Copy đường dẫn hiện ra, có dạng:
   ```text
   https://pub-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx.r2.dev
   ```
   → Ghi lại vào Notepad với tên: **`S3_PUBLIC_BASE_URL`**.

#### 1A.3. Bật CORS để `<model-viewer>` tải được mô hình 3D `.glb`
> **BẮT BUỘC:** Nếu không bật CORS, trình duyệt sẽ chặn tải file `.glb` từ domain `r2.dev` sang domain `onrender.com` và 3D sẽ không hiện.

1. Vẫn trong tab **Settings** của bucket `lacviet-media`, kéo xuống mục **CORS Policy** → bấm **Edit CORS Policy**.
2. Dán chính xác đoạn JSON sau rồi bấm **Save**:
   ```json
   [
     {
       "AllowedOrigins": [
         "*"
       ],
       "AllowedMethods": [
         "GET",
         "HEAD"
       ],
       "AllowedHeaders": [
         "*"
       ],
       "MaxAgeSeconds": 86400
     }
   ]
   ```
   *(Sau khi đã có domain Render cố định kiểu `https://lac-viet-vo-duong.onrender.com`, bạn có thể thay `"*"` trong `AllowedOrigins` bằng đúng domain Render của mình để chặt hơn).*

#### 1A.4. Tạo API Token (Access Key & Secret Key) cho Backend Spring Boot
1. Quay lại trang chính **R2 Object Storage** → ở cột phải (hoặc nút trên cùng), bấm **Manage R2 API Tokens**.
2. Bấm **Create API token**:
   - **Token name:** `lacviet-spring-backend`
   - **Permissions:** chọn **Object Read & Write**
   - **Specify bucket(s):** chọn **Apply to specific buckets only** → tích chọn `lacviet-media`
   - **TTL:** `Forever` (hoặc thời hạn bạn muốn)
   - Bấm **Create API Token**.
3. Màn hình kết quả **chỉ hiện 1 lần duy nhất**, copy ngay 3 thông số sau vào Notepad:
   - **Access Key ID** → ghi lại là **`S3_ACCESS_KEY`**
   - **Secret Access Key** → ghi lại là **`S3_SECRET_KEY`**
   - **Jurisdiction-specific endpoints for S3 clients** (dạng `https://<account-id>.r2.cloudflarestorage.com`) → ghi lại là **`S3_ENDPOINT`**
4. Các thông số cố định cho R2:
   - **`S3_REGION`** = `auto`
   - **`S3_BUCKET`** = `lacviet-media`
   - **`S3_KEY_PREFIX`** = `uploads`
   - **`S3_PATH_STYLE_ACCESS`** = `true`

#### 1A.5. Tải 5 tệp mô hình 3D `.glb` lên Bucket
1. Vào lại bucket `lacviet-media` → tab **Objects**.
2. Tạo cấu trúc thư mục `models/martial-arts/` (hoặc bấm **Upload** và kéo thả):
   - Mở thư mục trên máy bạn: `D:\java-spring-mvc\martial-arts-system\src\main\resources\static\models\martial-arts\`
   - Chọn đúng **5 tệp**:
     - `tkd.glb`
     - `vvn.glb`
     - `boxing.glb`
     - `mma.glb`
     - `sanda.glb`
   - Đảm bảo đường dẫn (Object Key) trên bucket sau khi upload là:
     - `models/martial-arts/tkd.glb`
     - `models/martial-arts/vvn.glb`
     - `models/martial-arts/boxing.glb`
     - `models/martial-arts/mma.glb`
     - `models/martial-arts/sanda.glb`
3. **Kiểm tra nhanh bằng trình duyệt:** Mở URL:
   ```text
   https://pub-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx.r2.dev/models/martial-arts/tkd.glb
   ```
   Nếu trình duyệt bắt đầu tải file `tkd.glb` (khoảng 3.24 MB) mà không báo `404` / `403` → **Thành công!**
4. Ghi lại vào Notepad:
   - **`APP_ASSETS_MODELS_BASE_URL`** = `https://pub-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx.r2.dev/models/martial-arts` *(không có dấu `/` ở cuối)*.

---

### Phương án 1B: Dùng Supabase Storage (Không cần thẻ thanh toán)

> Chỉ làm phần này **nếu bạn không dùng Cloudflare R2**.

#### 1B.1. Tạo Project & Bucket Public trên Supabase
1. Đăng nhập [supabase.com/dashboard](https://supabase.com/dashboard) → bấm **New project**:
   - **Name:** `lacviet-media`
   - **Region:** chọn **Southeast Asia (Singapore)** (`ap-southeast-1`) cho gần Việt Nam.
   - Bấm **Create new project** và đợi ~1–2 phút khởi tạo.
2. Ở menu trái, chọn **Storage** → bấm **New bucket**:
   - **Name of bucket:** `lacviet-media`
   - **Public bucket:** **BẬT (ON)** *(bắt buộc để ảnh và `.glb` hiển thị công khai)*.
   - **File size limit:** `15 MB` (đủ cho ảnh 10 MB và file `.glb` ~4 MB).
   - Bấm **Save**.
   *(Supabase Public Bucket đã bật sẵn CORS mặc định cho trình duyệt tải `.glb`)*

#### 1B.2. Lấy thông số S3-compatible trên Supabase
1. Vẫn trong **Storage**, bấm biểu tượng bánh răng **Storage Settings** (hoặc **Project Settings → Storage**).
2. Kéo xuống mục **S3 Connection** → bấm **New access key** (đặt tên `lacviet-backend`) và copy ngay vào Notepad:
   - **Endpoint:** dạng `https://<project-ref>.storage.supabase.co/storage/v1/s3` → **`S3_ENDPOINT`**
   - **Region:** ví dụ `ap-southeast-1` → **`S3_REGION`**
   - **Access Key ID:** → **`S3_ACCESS_KEY`**
   - **Secret Access Key:** → **`S3_SECRET_KEY`**
3. Các thông số còn lại cho Supabase:
   - **`S3_BUCKET`** = `lacviet-media`
   - **`S3_PUBLIC_BASE_URL`** = `https://<project-ref>.supabase.co/storage/v1/object/public/lacviet-media` *(Lưu ý: URL công khai của Supabase có đoạn `/storage/v1/object/public/<bucket-name>` — kiểm tra lại bằng cách bấm vào 1 file đã upload và chọn "Get URL" để chắc chắn khớp 100%)*.
   - **`S3_KEY_PREFIX`** = `uploads`
   - **`S3_PATH_STYLE_ACCESS`** = `true`

#### 1B.3. Tải 5 tệp `.glb` lên Supabase Bucket
1. Vào bucket `lacviet-media` → bấm **Create folder** tạo `models` → vào `models` tạo tiếp thư mục `martial-arts`.
2. Vào `models/martial-arts` → bấm **Upload files** → chọn 5 file `tkd.glb`, `vvn.glb`, `boxing.glb`, `mma.glb`, `sanda.glb` từ `D:\java-spring-mvc\martial-arts-system\src\main\resources\static\models\martial-arts\`.
3. Bấm vào file `tkd.glb` → chọn **Get URL** → mở thử trên trình duyệt để chắc chắn tải được.
4. Ghi lại vào Notepad:
   - **`APP_ASSETS_MODELS_BASE_URL`** = `https://<project-ref>.supabase.co/storage/v1/object/public/lacviet-media/models/martial-arts`

---

## BƯỚC 2: Tạo Database MySQL 8 trên Aiven & Nạp dữ liệu chuẩn 3NF

### 2.1. Tạo dịch vụ MySQL 8 Free trên Aiven
1. Đăng nhập [console.aiven.io](https://console.aiven.io/).
2. Bấm **Create service** → chọn **MySQL**.
3. Chọn cấu hình gói miễn phí:
   - **Cloud provider:** chọn nhà cung cấp có hỗ trợ gói Free (thường là DigitalOcean / AWS / GCP).
   - **Region:** chọn gần Việt Nam nhất có sẵn Free (vd: Singapore).
   - **Service plan:** chọn **Free**.
   - **Service name:** `lacviet-mysql`
4. Bấm **Create service** và đợi khoảng 2–4 phút cho đến khi trạng thái chuyển sang **RUNNING** (chấm xanh lá).

### 2.2. Lấy thông tin kết nối Aiven MySQL
1. Vào trang **Overview** của service `lacviet-mysql`.
2. Copy các thông số sau vào Notepad:
   - **Host:** dạng `mysql-xxxx-xxxx.aivencloud.com`
   - **Port:** dạng `12345` (không phải 3306!)
   - **User:** thường là `avnadmin` → ghi lại là **`DB_USERNAME`**
   - **Password:** bấm biểu tượng con mắt để copy → ghi lại là **`DB_PASSWORD`**

### 2.3. Kết nối MySQL Workbench tới Aiven
1. Mở **MySQL Workbench** trên máy Windows → bấm dấu **`+`** bên cạnh *MySQL Connections*.
2. Điền thông tin kết nối:
   - **Connection Name:** `Aiven - Lac Viet Prod`
   - **Hostname:** dán `<Host>` của Aiven
   - **Port:** dán `<Port>` của Aiven
   - **Username:** `avnadmin`
   - **Password:** bấm **Store in Vault...** → dán `<Password>` của Aiven.
3. Chuyển sang tab **SSL**:
   - Mục **Use SSL:** chọn **Require** *(Aiven bắt buộc SSL)*.
4. Bấm **Test Connection** → nếu hiện *"Successfully made the MySQL connection"* → bấm **OK** để lưu.

### 2.4. Chạy script khởi tạo 27 bảng & dữ liệu mẫu lên Aiven
> **LƯU Ý QUAN TRỌNG VỀ TÊN DATABASE TRÊN AIVEN:**
> File `database/martial_arts_system_dev.sql` có sẵn lệnh `CREATE DATABASE IF NOT EXISTS martial_arts_system_dev; USE martial_arts_system_dev;`.
> - Khi chạy nguyên file này trên Aiven bằng tài khoản `avnadmin`, nó sẽ tạo database tên **`martial_arts_system_dev`** (nằm song song với `defaultdb` mặc định của Aiven).
> - Do đó, ở Bước 4, chuỗi **`DB_URL`** của bạn **BẮT BUỘC phải trỏ vào `/martial_arts_system_dev`** (không để `/defaultdb`, nếu không ứng dụng sẽ báo lỗi `Schema-validation: missing table [users]`).

1. Mở kết nối `Aiven - Lac Viet Prod` trong MySQL Workbench.
2. Chọn **File → Open SQL Script...** → mở file:
   ```text
   D:\java-spring-mvc\martial-arts-system\database\martial_arts_system_dev.sql
   ```
3. Nhấn **`Ctrl + Shift + Enter`** để chạy toàn bộ script (mất khoảng 10–25 giây tùy mạng).
4. Kiểm tra cửa sổ **Action Output** ở dưới cùng không có dòng lỗi đỏ (`Error Code`).
5. Mở một tab query mới và chạy lệnh kiểm tra:
   ```sql
   USE martial_arts_system_dev;
   SHOW TABLES;
   SELECT COUNT(*) AS total_users FROM users;
   ```
   - Kết quả phải hiển thị **đúng 27 bảng** và `total_users` >= 25.
6. Ghép chuỗi **`DB_URL`** hoàn chỉnh vào Notepad (thay `<aiven-host>` và `<aiven-port>` bằng giá trị thật):
   ```text
   jdbc:mysql://<aiven-host>:<aiven-port>/martial_arts_system_dev?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh&sslMode=REQUIRED
   ```

*(Ghi chú: Nếu vì lý do phân quyền gói Free mới mà Aiven không cho `CREATE DATABASE`, bạn chỉ cần xóa/comment 4 dòng `CREATE DATABASE` + `USE martial_arts_system_dev` ở đầu file rồi đổi thành `USE defaultdb;`, đồng thời đổi tên DB trong `DB_URL` thành `/defaultdb`.)*

---

## BƯỚC 3: Tạo Web Service (Docker) trên Render

1. Đăng nhập [dashboard.render.com](https://dashboard.render.com/).
2. Bấm nút **+ New** (góc trên bên phải) → chọn **Web Service**.
3. Chọn **Build and deploy from a Git repository** → bấm **Connect** với tài khoản GitHub của bạn → chọn đúng repository `martial-arts-system`.
4. Cấu hình trang **Create a new Web Service**:
   - **Name:** `lac-viet-vo-duong` (tên này sẽ tạo URL `https://lac-viet-vo-duong.onrender.com`).
   - **Project / Region:** chọn **Singapore** *(gần Việt Nam và gần Aiven/R2/Supabase nhất để giảm độ trễ)*.
   - **Branch:** `main` (hoặc nhánh bạn vừa push code).
   - **Root Directory:** *(để trống nếu `Dockerfile` nằm ngay thư mục gốc repo)*.
   - **Language / Runtime:** chọn **Docker** *(Render sẽ tự động đọc file `Dockerfile` và `.dockerignore` của bạn)*.
   - **Instance Type:** chọn **Free** (0$/tháng, 512 MB RAM).
5. **Chưa bấm Deploy vội!** Kéo xuống mục **Environment Variables** để điền ở **Bước 4** ngay trên cùng màn hình này.

---

## BƯỚC 4: Nhập Biến Môi Trường, Deploy & Kiểm thử End-to-End

### 4.1. Nhập đầy đủ Biến Môi Trường trên Render
Tại mục **Environment Variables** của Render, bấm **Add Environment Variable** (hoặc **Add from .env**) và nhập chính xác **15 biến** sau từ Notepad của bạn (tham chiếu [.env.prod.example](file:///d:/java-spring-mvc/martial-arts-system/.env.prod.example)):

| Key | Value mẫu / Cách điền |
| :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:mysql://<aiven-host>:<aiven-port>/martial_arts_system_dev?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh&sslMode=REQUIRED` |
| `DB_USERNAME` | `avnadmin` |
| `DB_PASSWORD` | *(Mật khẩu Aiven của bạn)* |
| `DB_POOL_MAX_SIZE` | `8` |
| `DB_POOL_MIN_IDLE` | `2` |
| `APP_STORAGE_PROVIDER` | `s3` |
| `S3_ENDPOINT` | *(R2: `https://<account-id>.r2.cloudflarestorage.com` \| Supabase: `https://<project-ref>.storage.supabase.co/storage/v1/s3`)* |
| `S3_REGION` | *(R2: `auto` \| Supabase: `ap-southeast-1`)* |
| `S3_BUCKET` | `lacviet-media` |
| `S3_ACCESS_KEY` | *(Access Key ID đã copy ở Bước 1)* |
| `S3_SECRET_KEY` | *(Secret Access Key đã copy ở Bước 1)* |
| `S3_PUBLIC_BASE_URL` | *(R2: `https://pub-xxxx.r2.dev` \| Supabase: `https://<project-ref>.supabase.co/storage/v1/object/public/lacviet-media` — **không có `/` cuối**)* |
| `S3_KEY_PREFIX` | `uploads` |
| `S3_PATH_STYLE_ACCESS` | `true` |
| `APP_ASSETS_MODELS_BASE_URL` | `https://<public-base-url>/models/martial-arts` *(**không có `/` cuối**)* |

### 4.2. Cấu hình Health Check & Bấm Deploy
1. Kéo xuống mục **Advanced** → tìm **Health Check Path**:
   - Nhập: `/actuator/health`
2. Bấm **Create Web Service** (hoặc **Deploy Web Service**).
3. Theo dõi màn hình **Logs** của Render:
   - Lần build đầu tiên mất khoảng **3–6 phút** (Maven tải dependency + đóng gói `.jar` không kèm `.glb` + tạo image Alpine JRE nhẹ).
   - Khi thấy dòng log:
     ```text
     Started Application in ... seconds
     ==> Your service is live 🎉
     ```
     là ứng dụng đã khởi chạy thành công!

### 4.3. Kiểm thử thực tế (Checklist 6 điểm bắt buộc test)
Mở URL Render của bạn (vd: `https://lac-viet-vo-duong.onrender.com`) và kiểm tra lần lượt:

1. **Health Check:** Truy cập `/actuator/health` → phải trả `{"status":"UP"}`.
2. **Mô hình 3D `.glb` từ Cloud CDN:**
   - Vào `/martial-arts` và `/martial-arts/1`.
   - Mở DevTools (`F12` → tab **Network**) → xác nhận 5 mô hình võ sĩ 3D xoay mượt và request `.glb` đi ra domain Cloud (`r2.dev` hoặc `supabase.co`), mã HTTP `200`, không lỗi CORS ở tab **Console**.
3. **Upload ảnh chân dung HLV lên Cloud (End-to-End):**
   - Đăng nhập `admin@lacviet.vn` / `Password@123`.
   - Vào `/admin/users` → mở chi tiết 1 HLV → tải lên ảnh chân dung từ thư mục `uploads/instructors/` trên máy bạn (làm cho 6 HLV để trang `/instructors` đẹp như local!).
   - Bấm chuột phải vào ảnh vừa hiện → **Open image in new tab** → xác nhận URL bắt đầu bằng `https://<S3_PUBLIC_BASE_URL>/uploads/instructors/...`.
4. **Upload ảnh Avatar cá nhân & ảnh biên lai chuyển khoản:**
   - Thử đổi avatar tại `/profile` → kiểm tra URL Cloud và kiểm tra ảnh cũ đã bị xóa trên bucket (không để rác).
   - Đăng nhập học viên có hóa đơn `UNPAID` → tải thử ảnh biên lai → kiểm tra Staff/Admin xem được Lightbox.
5. **Kiểm tra HTTPS & Đổi ngôn ngữ `VI`/`EN`:**
   - Bấm nút cờ chuyển `EN` / `VI` cuối Navbar → URL vẫn giữ `https://...` (không bị rơi về `http://`).
6. **Xác nhận không mất ảnh sau khi restart container:**
   - Trên Render Dashboard → bấm **Manual Deploy → Restart service** → đợi khởi động lại → mở lại `/instructors` và `/profile` → toàn bộ ảnh vẫn hiển thị bình thường!

---

## Phụ lục: Xử lý nhanh các lỗi thường gặp

| Triệu chứng / Log lỗi | Nguyên nhân | Cách khắc phục |
| :--- | :--- | :--- |
| `Schema-validation: missing table [users]` | `DB_URL` đang trỏ vào `/defaultdb` trong khi script tạo bảng trong `martial_arts_system_dev` | Đổi tên DB trong `DB_URL` trên Render thành `/martial_arts_system_dev` (khớp nơi bạn chạy script ở Bước 2.4). |
| `Communications link failure` / `SSL` với Aiven | Thiếu `sslMode=REQUIRED` hoặc sai `Port` Aiven | Kiểm tra lại Port Aiven (không phải `3306`) và đảm bảo `DB_URL` có `&sslMode=REQUIRED`. |
| `Thiếu cấu hình bắt buộc cho Cloud Storage: app.storage.s3...` | Nhập thiếu 1 trong các biến `S3_ENDPOINT`, `S3_BUCKET`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`, `S3_PUBLIC_BASE_URL` | Kiểm tra lại đủ 15 biến ở Bước 4.1 (không thừa dấu cách đầu/cuối). |
| Mô hình 3D hiện khung trống / rơi về ảnh 2D, Console báo `CORS` | Chưa bật CORS trên bucket R2 hoặc sai `APP_ASSETS_MODELS_BASE_URL` | Kiểm tra lại Bước 1A.3 (CORS `GET, HEAD`) và thử mở trực tiếp `${APP_ASSETS_MODELS_BASE_URL}/tkd.glb` trên trình duyệt. |
| Upload ảnh báo lỗi `Không thể lưu tệp hình ảnh lên dịch vụ lưu trữ đám mây` | Sai `S3_ACCESS_KEY`/`S3_SECRET_KEY`, token thiếu quyền **Write**, hoặc sai `S3_ENDPOINT` | Xem log chi tiết trên Render (`Không thể tải tệp ảnh lên S3 bucket...`), kiểm tra lại quyền **Object Read & Write** của API Token. |
| Trang web lần đầu vào hơi chậm (~30–50 giây) | Render gói **Free** tự ngủ đông sau 15 phút không có truy cập | Bình thường với Render Free; lần request đầu đánh thức container, các thao tác sau sẽ nhanh mượt. |
