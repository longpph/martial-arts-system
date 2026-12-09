package com.martialartssystem.enums;

public enum TrialRequestStatus implements LocalizedEnum {
    NEW("Mới tiếp nhận"),
    CONTACTED("Đã liên hệ"),
    SCHEDULED("Đã xếp buổi thử"),
    CONVERTED("Đã trở thành học viên"),
    CANCELLED("Đã hủy");

    private final String displayName;

    TrialRequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
