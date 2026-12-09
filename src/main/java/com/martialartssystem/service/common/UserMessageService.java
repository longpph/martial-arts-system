package com.martialartssystem.service.common;

import com.martialartssystem.enums.LocalizedEnum;

/**
 * Tra cứu thông điệp hiển thị cho người dùng theo ngôn ngữ của request hiện tại.
 */
public interface UserMessageService {

    /** Thông điệp theo khóa trong {@code i18n/*.properties} (bắt buộc có bản tiếng Việt gốc). */
    String get(String key, Object... args);

    /**
     * Thông điệp lỗi thân thiện của một ngoại lệ nghiệp vụ: tra khóa {@code error.<errorCode>},
     * thiếu bản dịch thì trả về thông điệp tiếng Việt gốc của ngoại lệ.
     */
    String resolve(Exception ex);

    /** Nhãn hiển thị của enum theo ngôn ngữ hiện tại, thiếu bản dịch thì dùng nhãn tiếng Việt. */
    String label(LocalizedEnum value);

    /** Tra khóa i18n kèm tham số, nếu chưa có khóa thì trả về fallback tiếng Việt. */
    String getOrFallback(String key, Object[] args, String fallback);
}
