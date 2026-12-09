package com.martialartssystem.enums;

public enum RoomStatus implements LocalizedEnum {
    ACTIVE("Sẵn sàng"),
    MAINTENANCE("Đang bảo trì"),
    INACTIVE("Ngưng sử dụng");

    private final String displayName;

    RoomStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
