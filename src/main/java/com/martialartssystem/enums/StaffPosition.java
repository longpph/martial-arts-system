package com.martialartssystem.enums;

public enum StaffPosition implements LocalizedEnum {
    RECEPTIONIST("Lễ tân"),
    CONSULTANT("Tư vấn viên"),
    OPERATION_STAFF("Nhân viên vận hành");

    private final String displayName;

    StaffPosition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
