package com.martialartssystem.enums;

public enum RoomType implements LocalizedEnum {
    TATAMI("Sàn thảm Tatami"),
    BOXING_RING("Đài Boxing / MMA"),
    MULTIPURPOSE("Phòng đa năng"),
    PRIVATE_ZONE("Khu kèm riêng 1-1");

    private final String displayName;

    RoomType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
