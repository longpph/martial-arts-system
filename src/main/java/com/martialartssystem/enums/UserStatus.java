package com.martialartssystem.enums;

public enum UserStatus implements LocalizedEnum {
    ACTIVE("Đang hoạt động"),
    INACTIVE("Ngưng hoạt động"),
    LOCKED("Bị khóa");

    private final String displayName;

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
