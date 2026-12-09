package com.martialartssystem.service.training.impl;

import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ScheduleConflictException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.service.training.ScheduleConflictService;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ScheduleConflictServiceImpl implements ScheduleConflictService {

    private static final Set<PrivateSessionStatus> BLOCKING_PRIVATE_STATUSES =
            EnumSet.of(PrivateSessionStatus.AWAITING_PAYMENT, PrivateSessionStatus.CONFIRMED);

    private final ClassSessionRepository classSessionRepository;
    private final PrivateSessionRepository privateSessionRepository;

    public ScheduleConflictServiceImpl(
            ClassSessionRepository classSessionRepository,
            PrivateSessionRepository privateSessionRepository
    ) {
        this.classSessionRepository = classSessionRepository;
        this.privateSessionRepository = privateSessionRepository;
    }

    @Override
    public void assertNoConflict(
            Long instructorProfileId,
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    ) {
        assertNoConflict(instructorProfileId, roomId, sessionDate, startTime, endTime, excludeClassSessionId, null);
    }

    @Override
    public void assertNoConflict(
            Long instructorProfileId,
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    ) {
        validateTimeWindow(sessionDate, startTime, endTime);
        if (instructorProfileId != null) {
            assertInstructorAvailable(
                    instructorProfileId, sessionDate, startTime, endTime, excludeClassSessionId, excludePrivateSessionId);
        }
        if (roomId != null) {
            assertRoomAvailable(
                    roomId, sessionDate, startTime, endTime, excludeClassSessionId, excludePrivateSessionId);
        }
    }

    @Override
    public void assertInstructorAvailable(
            Long instructorProfileId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    ) {
        assertInstructorAvailable(instructorProfileId, sessionDate, startTime, endTime, excludeClassSessionId, null);
    }

    @Override
    public void assertInstructorAvailable(
            Long instructorProfileId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    ) {
        validateTimeWindow(sessionDate, startTime, endTime);

        List<ClassSession> classConflicts = classSessionRepository.findConflictingInstructorSessions(
                instructorProfileId,
                sessionDate,
                startTime,
                endTime,
                ClassSessionStatus.SCHEDULED,
                excludeClassSessionId
        );
        if (!classConflicts.isEmpty()) {
            ClassSession conflict = classConflicts.get(0);
            String instructorName = conflict.getInstructorProfile().getUser().getFullName();
            String className = conflict.getMartialClass().getName();
            throw new ScheduleConflictException(String.format(
                    "Huấn luyện viên %s đã có lịch dạy lớp %s trong khung giờ %s ngày %s.",
                    instructorName,
                    className,
                    DateTimeUtil.formatTimeRange(conflict.getStartTime(), conflict.getEndTime()),
                    DateTimeUtil.formatDate(sessionDate)
            ));
        }

        List<PrivateSession> privateConflicts = privateSessionRepository.findConflictingInstructorSessions(
                instructorProfileId,
                sessionDate,
                startTime,
                endTime,
                BLOCKING_PRIVATE_STATUSES,
                excludePrivateSessionId
        );
        if (!privateConflicts.isEmpty()) {
            PrivateSession conflict = privateConflicts.get(0);
            String instructorName = conflict.getInstructorProfile().getUser().getFullName();
            String martialArtName = conflict.getMartialArt().getName();
            throw new ScheduleConflictException(String.format(
                    "Huấn luyện viên %s đã có lịch kèm riêng 1-1 (%s — %s) trong khung giờ %s ngày %s.",
                    instructorName,
                    martialArtName,
                    conflict.getStatus().getDisplayName(),
                    DateTimeUtil.formatTimeRange(conflict.getStartTime(), conflict.getEndTime()),
                    DateTimeUtil.formatDate(sessionDate)
            ));
        }
    }

    @Override
    public void assertRoomAvailable(
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId
    ) {
        assertRoomAvailable(roomId, sessionDate, startTime, endTime, excludeClassSessionId, null);
    }

    @Override
    public void assertRoomAvailable(
            Long roomId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeClassSessionId,
            Long excludePrivateSessionId
    ) {
        validateTimeWindow(sessionDate, startTime, endTime);

        List<ClassSession> classConflicts = classSessionRepository.findConflictingRoomSessions(
                roomId,
                sessionDate,
                startTime,
                endTime,
                ClassSessionStatus.SCHEDULED,
                excludeClassSessionId
        );
        if (!classConflicts.isEmpty()) {
            ClassSession conflict = classConflicts.get(0);
            String roomName = conflict.getRoom().getName();
            String className = conflict.getMartialClass().getName();
            throw new ScheduleConflictException(String.format(
                    "Phòng tập %s đã có lớp %s sử dụng trong khung giờ %s ngày %s.",
                    roomName,
                    className,
                    DateTimeUtil.formatTimeRange(conflict.getStartTime(), conflict.getEndTime()),
                    DateTimeUtil.formatDate(sessionDate)
            ));
        }

        List<PrivateSession> privateConflicts = privateSessionRepository.findConflictingRoomSessions(
                roomId,
                sessionDate,
                startTime,
                endTime,
                BLOCKING_PRIVATE_STATUSES,
                excludePrivateSessionId
        );
        if (!privateConflicts.isEmpty()) {
            PrivateSession conflict = privateConflicts.get(0);
            String roomName = conflict.getRoom().getName();
            String instructorName = conflict.getInstructorProfile().getUser().getFullName();
            throw new ScheduleConflictException(String.format(
                    "Phòng tập %s đã được giữ chỗ cho buổi kèm riêng 1-1 của HLV %s trong khung giờ %s ngày %s.",
                    roomName,
                    instructorName,
                    DateTimeUtil.formatTimeRange(conflict.getStartTime(), conflict.getEndTime()),
                    DateTimeUtil.formatDate(sessionDate)
            ));
        }
    }

    private void validateTimeWindow(LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        if (sessionDate == null || startTime == null || endTime == null) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Ngày học và khung giờ không được để trống.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Giờ bắt đầu phải trước giờ kết thúc.");
        }
    }
}
