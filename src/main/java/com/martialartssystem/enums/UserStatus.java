package com.martialartssystem.enums;

/**
 * Trạng thái tài khoản: chỉ còn 2 trạng thái — Đang hoạt động / Khoá tài khoản.
 * (Trạng thái cũ {@code INACTIVE} "Ngưng hoạt động" đã bị loại bỏ, dữ liệu cũ được
 * {@code LegacyUserStatusMigration} tự chuyển sang {@code LOCKED} khi khởi động.)
 */
public enum UserStatus implements LocalizedEnum {
    ACTIVE("Đang hoạt động"),
    LOCKED("Khoá tài khoản");

    private final String displayName;

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
