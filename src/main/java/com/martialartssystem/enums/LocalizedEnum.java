package com.martialartssystem.enums;

/**
 * Enum có nhãn hiển thị đa ngôn ngữ.
 * Nhãn tiếng Việt ({@link #getDisplayName()}) là nguồn gốc duy nhất trong mã Java (Back-office dùng trực tiếp);
 * bản dịch ngôn ngữ khác nằm trong {@code i18n/enums_xx.properties} theo khóa {@link #getMessageKey()},
 * thiếu bản dịch sẽ tự rơi về nhãn tiếng Việt thay vì hiển thị khóa thô.
 */
public interface LocalizedEnum {

    String name();

    String getDisplayName();

    default String getMessageKey() {
        return "enum." + getClass().getSimpleName() + "." + name();
    }
}
