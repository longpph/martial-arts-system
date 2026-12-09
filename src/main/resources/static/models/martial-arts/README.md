# Mô hình 3D xoay ngang 360° cho trang Bộ môn võ

Thư mục này chứa 5 file **3D `.glb`** không đế (đổ bóng trực tiếp xuống nền mặt sàn, khóa trục dọc để kéo xoay tròn trái/phải 360° mượt trên `/martial-arts` và `/martial-arts/{id}`), đã tối ưu bằng `gltfpack 0.22` (`EXT_meshopt_compression`, ~80.000 tam giác, texture 2048×2048, dung lượng **3.2–4.0 MB/file**, tổng **~18.4 MB**):

| Mã bộ môn | File 3D đang dùng | Mô tả |
|---|---|---|
| `TKD` | `tkd.glb` | Võ sĩ Taekwondo võ phục trắng vải dệt, cổ chữ V đen, đai đen, thế đá cao |
| `VVN` | `vvn.glb` | Võ sĩ Vovinam võ phục xanh lam, đai vàng, thế tấn chém cạnh tay |
| `BOXING` | `boxing.glb` | Võ sĩ Boxing giải phẫu ngực/lưng, găng da đỏ, quần đỏ viền vàng, giày cổ cao |
| `MMA` | `mma.glb` | Võ sĩ MMA giải phẫu thể hình, quần thi đấu xám-đỏ, găng hở ngón 4oz |
| `SANDA` | `sanda.glb` | Võ sĩ Wushu Sanda giáp ngực đỏ, găng đỏ, bảo hộ ống đồng |

## Nâng cấp lên bản scan 3D siêu thực như ảnh chụp người thật (3 bước, không sửa code)

1. Mở 5 ảnh người thật toàn thân tách nền đã chuẩn bị sẵn tại `src/main/resources/static/images/martial-arts/`:
   `tkd.png`, `vvn.png`, `boxing.png`, `mma.png`, `sanda.png`.
2. Tải từng ảnh lên **Tripo3D** (`tripo3d.ai`) hoặc **Meshy** (`meshy.ai`) → **Image to 3D** → chọn xuất định dạng **GLB** (có sẵn texture khuôn mặt & da người thật).
3. Chép đè đúng tên file `tkd.glb`, `vvn.glb`, `boxing.glb`, `mma.glb`, `sanda.glb` vào thư mục này rồi nhấn `Ctrl + F5` trên trình duyệt. Toàn bộ hiệu ứng xoay ngang 360° và bóng đổ sàn sẽ tự động giữ nguyên.
