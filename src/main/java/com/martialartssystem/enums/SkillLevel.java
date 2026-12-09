package com.martialartssystem.enums;

public enum SkillLevel implements LocalizedEnum {
    ALL_LEVELS("Mọi trình độ"),
    BEGINNER("Cơ bản"),
    INTERMEDIATE("Trung cấp"),
    ADVANCED("Nâng cao");

    private final String displayName;

    SkillLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
