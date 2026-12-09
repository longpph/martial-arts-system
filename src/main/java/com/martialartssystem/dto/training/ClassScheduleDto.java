package com.martialartssystem.dto.training;

import java.time.LocalTime;

public record ClassScheduleDto(
        Long id,
        int dayOfWeek,
        String dayOfWeekLabel,
        String dayOfWeekShortLabel,
        LocalTime startTime,
        LocalTime endTime,
        String timeRangeLabel,
        Long roomId,
        String roomName,
        boolean overriddenRoom
) {
}
