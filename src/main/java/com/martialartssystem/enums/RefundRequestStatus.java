package com.martialartssystem.enums;

public enum RefundRequestStatus implements LocalizedEnum {
    PENDING("Chờ duyệt"),
    APPROVED("Đã duyệt hoàn tiền"),
    REJECTED("Đã từ chối"),
    CANCELLED("Đã hủy yêu cầu");

    private final String displayName;

    RefundRequestStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
