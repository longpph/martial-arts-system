package com.martialartssystem.enums;

public enum PackageType implements LocalizedEnum {
    GROUP_MONTHLY("Lớp nhóm theo tháng"),
    GROUP_COURSE("Lớp nhóm theo khóa"),
    PRIVATE_1ON1("Kèm riêng 1-1");

    private final String displayName;

    PackageType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
