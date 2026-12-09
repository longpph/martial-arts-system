package com.martialartssystem.service.training;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Dịch vụ kiểm tra xung đột lịch tài nguyên (Thầy & Phòng tập) chéo 2 bảng
 * class_sessions (SCHEDULED) và private_sessions (AWAITING_PAYMENT, CONFIRMED) theo BR-002.
 * Hai khoảng [start1, end1) và [start2, end2) cùng ngày bị coi là trùng khi:
 * start1 < end2 AND start2 < end1.
 */
public interface ScheduleConflictService {

    void assertNoConflict(
            Long instructorProfileId,
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    );

    void assertNoConflict(
            Long instructorProfileId,
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    );

    void assertInstructorAvailable(
            Long instructorProfileId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    );

    void assertInstructorAvailable(
            Long instructorProfileId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    );

    void assertRoomAvailable(
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    );

    void assertRoomAvailable(
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    );
}
