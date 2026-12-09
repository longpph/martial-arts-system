package com.martialartssystem.service.common;

import org.springframework.web.multipart.MultipartFile;

/**
 * Dịch vụ lưu trữ và xóa tệp hình ảnh tải lên (avatar cá nhân và ảnh chân dung công khai HLV).
 */
public interface ImageStorageService {

    /**
     * Kiểm tra định dạng/dung lượng hợp lệ và lưu tệp ảnh vào thư mục con chỉ định
     * (vd: "avatars", "instructors", "payment-proofs").
     *
     * @return Đường dẫn công khai bắt đầu bằng "/uploads/..." (Local) hoặc "https://..." (Cloud S3)
     */
    String storeImage(MultipartFile file, String folder, String filenamePrefix);

    /**
     * Xóa tệp ảnh cũ nằm trong vùng lưu trữ do hệ thống quản lý để tránh tồn đọng tệp rác.
     */
    void deleteManagedImage(String publicUrl);
}
