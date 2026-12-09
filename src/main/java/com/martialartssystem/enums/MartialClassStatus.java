package com.martialartssystem.enums;

public enum MartialClassStatus implements LocalizedEnum {
    DRAFT("Bản nháp"),
    OPEN("Đang mở tuyển sinh"),
    IN_PROGRESS("Đang giảng dạy"),
    COMPLETED("Đã kết thúc"),
    CANCELLED("Đã hủy");

    private final String displayName;

    MartialClassStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
