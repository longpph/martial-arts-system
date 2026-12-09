package com.martialartssystem.service.training;

import com.martialartssystem.dto.training.AdminSessionWindowDto;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.dto.training.SessionAttendanceViewDto;
import com.martialartssystem.dto.training.StudentScheduleViewDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AttendanceService {

    List<ClassSessionDto> findInstructorSessions(Long instructorUserId, LocalDate fromDate);

    Map<Long, AdminSessionWindowDto> evaluateAdminAttendanceWindows(List<ClassSessionDto> sessions, LocalDateTime now);

    SessionAttendanceViewDto getSessionAttendanceView(
            Long sessionId, Long actorUserId, boolean isAdmin, LocalDateTime now);

    SessionAttendanceForm buildAttendanceForm(SessionAttendanceViewDto viewDto);

    void saveSessionAttendance(
            Long sessionId, SessionAttendanceForm form, Long actorUserId, boolean isAdmin, LocalDateTime now);

    StudentScheduleViewDto getStudentScheduleAndAttendance(Long studentUserId);
}
