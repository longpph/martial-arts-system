package com.martialartssystem.enums;

public enum AuthProvider implements LocalizedEnum {
    LOCAL("Tài khoản hệ thống"),
    GOOGLE("Google");

    private final String displayName;

    AuthProvider(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
