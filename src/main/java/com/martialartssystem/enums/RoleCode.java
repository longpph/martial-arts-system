package com.martialartssystem.enums;

public enum RoleCode implements LocalizedEnum {
    ROLE_ADMIN("Quản trị viên"),
    ROLE_STAFF("Nhân viên / Lễ tân"),
    ROLE_INSTRUCTOR("Huấn luyện viên"),
    ROLE_STUDENT("Học viên");

    private final String displayName;

    RoleCode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
