package com.martialartssystem.enums;

public enum PrivateSessionStatus implements LocalizedEnum {
    PENDING("Chờ HLV xác nhận"),
    AWAITING_PAYMENT("Chờ thanh toán"),
    CONFIRMED("Đã xác nhận"),
    REJECTED("HLV từ chối"),
    COMPLETED("Đã hoàn thành"),
    CANCELLED_BY_STUDENT("Học viên đã hủy"),
    CANCELLED_BY_INSTRUCTOR("HLV báo bận"),
    NO_SHOW("Học viên vắng mặt");

    private final String displayName;

    PrivateSessionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
