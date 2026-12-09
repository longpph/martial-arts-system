package com.martialartssystem.dto.training;

import com.martialartssystem.dto.booking.PrivateSessionDto;

import java.util.List;

public record StudentScheduleViewDto(
        List<ClassSessionDto> upcomingSessions,
        List<PrivateSessionDto> upcomingPrivateSessions,
        List<StudentAttendanceHistoryDto> attendanceHistory
) {
}
