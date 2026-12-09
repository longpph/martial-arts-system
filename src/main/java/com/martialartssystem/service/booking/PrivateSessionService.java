package com.martialartssystem.service.booking;

import com.martialartssystem.dto.booking.AvailableTimeSlotDto;
import com.martialartssystem.dto.booking.InstructorAvailabilitiesViewDto;
import com.martialartssystem.dto.booking.InstructorAvailabilityForm;
import com.martialartssystem.dto.booking.InstructorPrivateSessionsViewDto;
import com.martialartssystem.dto.booking.PrivateSessionBookingForm;
import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.booking.StudentPrivateBookingViewDto;
import com.martialartssystem.enums.PrivateSessionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Dịch vụ quản lý Lịch rảnh HLV & Đặt lịch Kèm riêng 1-1 (BR-002, BR-003, BR-007, BR-013).
 */
public interface PrivateSessionService {

    InstructorAvailabilitiesViewDto getInstructorAvailabilitiesView(Long instructorUserId);

    Long createAvailability(Long instructorUserId, InstructorAvailabilityForm form);

    void toggleAvailability(Long instructorUserId, Long availabilityId);

    void deleteAvailability(Long instructorUserId, Long availabilityId);

    List<AvailableTimeSlotDto> getAvailableSlots(Long instructorProfileId, LocalDate date);

    StudentPrivateBookingViewDto getStudentPrivateBookingView(Long studentUserId);

    Long bookPrivateSession(Long studentUserId, PrivateSessionBookingForm form);

    String cancelByStudent(Long studentUserId, Long sessionId, String reason, LocalDateTime now);

    InstructorPrivateSessionsViewDto getInstructorPrivateSessionsView(Long instructorUserId);

    String confirmPrivateSession(Long instructorUserId, Long sessionId, Long roomId, boolean isAdmin);

    void rejectPrivateSession(Long instructorUserId, Long sessionId, String reason, boolean isAdmin);

    void completePrivateSession(Long instructorUserId, Long sessionId, String feedback, boolean isAdmin);

    void completePrivateSession(Long instructorUserId, Long sessionId, String feedback, boolean isAdmin, LocalDateTime now);

    void markNoShow(Long instructorUserId, Long sessionId, String note, boolean isAdmin);

    void markNoShow(Long instructorUserId, Long sessionId, String note, boolean isAdmin, LocalDateTime now);

    void cancelByInstructor(Long instructorUserId, Long sessionId, String reason, boolean isAdmin);

    void cancelByInstructor(Long instructorUserId, Long sessionId, String reason, boolean isAdmin, LocalDateTime now);

    int releaseExpiredAwaitingPaymentSessions(LocalDateTime now);

    List<PrivateSessionDto> findAllForAdmin(PrivateSessionStatus status);

    String instructorAdjustPrivateSessionStatus(
            Long instructorUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason
    );

    String instructorAdjustPrivateSessionStatus(
            Long instructorUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason,
            LocalDateTime now
    );

    String adminAdjustPrivateSessionStatus(
            Long adminUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason
    );

    String adminAdjustPrivateSessionStatus(
            Long adminUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason,
            LocalDateTime now
    );
}
