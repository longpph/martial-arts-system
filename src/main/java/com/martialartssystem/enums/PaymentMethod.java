package com.martialartssystem.enums;

public enum PaymentMethod implements LocalizedEnum {
    CASH("Tiền mặt"),
    BANK_TRANSFER("Chuyển khoản");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
