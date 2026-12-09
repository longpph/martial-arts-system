package com.martialartssystem.enums;

public enum AttendanceStatus implements LocalizedEnum {
    PRESENT("Có mặt"),
    LATE("Đi muộn"),
    ABSENT_EXCUSED("Vắng có phép"),
    ABSENT_UNEXCUSED("Vắng không phép");

    private final String displayName;

    AttendanceStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
