package com.martialartssystem.enums;

public enum BeltPromotionStatus implements LocalizedEnum {
    NOMINATED("HLV đề xuất"),
    SCHEDULED("Đã hẹn buổi kiểm tra"),
    PENDING_APPROVAL("Chờ Admin duyệt"),
    APPROVED("Đã phê duyệt"),
    FAILED("Chưa đạt"),
    REJECTED("Admin từ chối"),
    CANCELLED("Đã hủy");

    private final String displayName;

    BeltPromotionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
