package com.martialartssystem.enums;

public enum EnrollmentStatus implements LocalizedEnum {
    PENDING_PAYMENT("Chờ thanh toán"),
    ACTIVE("Đang hiệu lực"),
    PAUSED("Đang bảo lưu"),
    EXPIRED("Hết hạn"),
    COMPLETED("Đã hoàn thành"),
    CANCELLED("Đã hủy");

    private final String displayName;

    EnrollmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
