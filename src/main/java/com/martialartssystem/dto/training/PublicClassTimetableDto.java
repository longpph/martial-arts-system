package com.martialartssystem.dto.training;

import com.martialartssystem.enums.SkillLevel;

import java.util.List;
import java.util.Map;

/**
 * Dữ liệu Thời khóa biểu cố định Thứ 2 -> Chủ Nhật theo các khung giờ trong ngày cho trang Public /classes.
 */
public record PublicClassTimetableDto(
        List<DayHeader> days,
        List<TimeBandRow> rows,
        int totalMatchingClasses,
        int totalWeeklySessions
) {
    public record DayHeader(
            int dayOfWeek,
            String label,
            String shortLabel,
            boolean weekend
    ) {
    }

    public record TimeBandRow(
            String key,
            String periodLabel,
            String timeHint,
            Map<Integer, List<SlotItem>> cellsByDay
    ) {
    }

    public record SlotItem(
            Long classId,
            String classCode,
            String className,
            Long martialArtId,
            String martialArtName,
            boolean hasBeltSystem,
            String instructorName,
            String roomName,
            SkillLevel skillLevel,
            String timeRangeLabel,
            long availableSlots,
            int maxStudents
    ) {
    }
}
