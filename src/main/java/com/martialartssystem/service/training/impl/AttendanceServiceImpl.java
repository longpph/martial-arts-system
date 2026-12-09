package com.martialartssystem.service.training.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.training.AdminSessionWindowDto;
import com.martialartssystem.dto.training.AttendanceEntryForm;
import com.martialartssystem.dto.training.AttendanceRowDto;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.dto.training.SessionAttendanceViewDto;
import com.martialartssystem.dto.training.StudentAttendanceHistoryDto;
import com.martialartssystem.dto.training.StudentScheduleViewDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.training.Attendance;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.service.training.AttendanceService;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AttendanceServiceImpl implements AttendanceService {

    private final ClassSessionRepository classSessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;

    public AttendanceServiceImpl(
            ClassSessionRepository classSessionRepository,
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository,
            PrivateSessionRepository privateSessionRepository,
            InstructorProfileRepository instructorProfileRepository,
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository
    ) {
        this.classSessionRepository = classSessionRepository;
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<ClassSessionDto> findInstructorSessions(Long instructorUserId, LocalDate fromDate) {
        InstructorProfile instructor = instructorProfileRepository.findByUserId(instructorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Huấn luyện viên."));
        LocalDate effectiveDate = fromDate != null ? fromDate : LocalDate.now().minusDays(7);
        return classSessionRepository.findByInstructorProfileIdFromDateWithDetails(instructor.getId(), effectiveDate)
                .stream()
                .map(this::toSessionDto)
                .toList();
    }

    @Override
    public Map<Long, AdminSessionWindowDto> evaluateAdminAttendanceWindows(
            List<ClassSessionDto> sessions, LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        Map<Long, AdminSessionWindowDto> result = new HashMap<>();
        for (ClassSessionDto ses : sessions) {
            if (ses.status() == ClassSessionStatus.CANCELLED) {
                result.put(ses.id(), new AdminSessionWindowDto(false, "Đã hủy", "badge--neutral"));
                continue;
            }
            LocalDateTime start = LocalDateTime.of(ses.sessionDate(), ses.startTime());
            LocalDateTime deadline = LocalDateTime.of(ses.sessionDate(), ses.endTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            if (effectiveNow.isBefore(start)) {
                result.put(ses.id(), new AdminSessionWindowDto(false, "Chưa đến giờ", "badge--neutral"));
            } else if (effectiveNow.isAfter(deadline)) {
                result.put(ses.id(), new AdminSessionWindowDto(true, "Quá 48h · Quản trị viên", "badge--accent"));
            } else {
                result.put(ses.id(), new AdminSessionWindowDto(true, "Trong hạn 48h", "badge--jade"));
            }
        }
        return result;
    }

    @Override
    public SessionAttendanceViewDto getSessionAttendanceView(
            Long sessionId, Long actorUserId, boolean isAdmin, LocalDateTime now) {
        ClassSession session = getSessionAndCheckOwnership(sessionId, actorUserId, isAdmin);
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();

        EditWindowCheck window = evaluateEditWindow(session, isAdmin, effectiveNow);

        List<Enrollment> activeEnrollments = enrollmentRepository.findByMartialClassIdAndStatusWithStudent(
                session.getMartialClass().getId(), EnrollmentStatus.ACTIVE).stream()
                .filter(AttendanceServiceImpl::isStudentAccountActive)
                .toList();
        Map<Long, Attendance> existingByStudent = new HashMap<>();
        for (Attendance att : attendanceRepository.findByClassSessionIdWithStudent(sessionId)) {
            existingByStudent.put(att.getStudentProfile().getId(), att);
        }

        List<AttendanceRowDto> rows = new ArrayList<>();
        for (Enrollment enr : activeEnrollments) {
            StudentProfile sp = enr.getStudentProfile();
            Attendance existing = existingByStudent.remove(sp.getId());
            rows.add(new AttendanceRowDto(
                    sp.getId(),
                    sp.getStudentCode(),
                    sp.getUser().getFullName(),
                    sp.getMedicalNotes(),
                    existing != null ? existing.getStatus() : AttendanceStatus.PRESENT,
                    existing != null ? existing.getCheckInTime() : null,
                    existing != null ? existing.getInstructorNote() : null
            ));
        }

        // Bảo toàn hiển thị học viên đã từng được điểm danh buổi này (dù sau đó đã chuyển lớp)
        for (Attendance legacy : existingByStudent.values()) {
            StudentProfile sp = legacy.getStudentProfile();
            rows.add(new AttendanceRowDto(
                    sp.getId(),
                    sp.getStudentCode(),
                    sp.getUser().getFullName(),
                    sp.getMedicalNotes(),
                    legacy.getStatus(),
                    legacy.getCheckInTime(),
                    legacy.getInstructorNote()
            ));
        }

        return new SessionAttendanceViewDto(toSessionDto(session), window.editable(), window.message(), rows);
    }

    @Override
    public SessionAttendanceForm buildAttendanceForm(SessionAttendanceViewDto viewDto) {
        SessionAttendanceForm form = new SessionAttendanceForm();
        form.setTopic(viewDto.session().topic());
        List<AttendanceEntryForm> entries = new ArrayList<>();
        for (AttendanceRowDto row : viewDto.rows()) {
            AttendanceEntryForm entry = new AttendanceEntryForm();
            entry.setStudentProfileId(row.studentProfileId());
            entry.setStatus(row.currentStatus() != null ? row.currentStatus() : AttendanceStatus.PRESENT);
            entry.setInstructorNote(row.instructorNote());
            entries.add(entry);
        }
        form.setEntries(entries);
        return form;
    }

    @Override
    @Transactional
    public void saveSessionAttendance(
            Long sessionId, SessionAttendanceForm form, Long actorUserId, boolean isAdmin, LocalDateTime now) {
        ClassSession session = getSessionAndCheckOwnership(sessionId, actorUserId, isAdmin);
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();

        EditWindowCheck window = evaluateEditWindow(session, isAdmin, effectiveNow);
        if (!window.editable()) {
            throw new BusinessRuleException("ATTENDANCE_WINDOW_CLOSED", window.message());
        }

        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người thực hiện điểm danh."));

        String topic = trimToNull(form.getTopic());
        if (topic != null) {
            session.setTopic(topic);
        }

        // Chỉ cho phép điểm danh học viên đang học (ACTIVE, tài khoản không bị khoá) của lớp hoặc đã có bản ghi điểm danh của buổi này
        Set<Long> allowedStudentIds = new HashSet<>();
        for (Enrollment enr : enrollmentRepository.findByMartialClassIdAndStatusWithStudent(
                session.getMartialClass().getId(), EnrollmentStatus.ACTIVE)) {
            if (isStudentAccountActive(enr)) {
                allowedStudentIds.add(enr.getStudentProfile().getId());
            }
        }
        for (Attendance existing : attendanceRepository.findByClassSessionIdWithStudent(sessionId)) {
            allowedStudentIds.add(existing.getStudentProfile().getId());
        }

        for (AttendanceEntryForm entry : form.getEntries()) {
            if (!allowedStudentIds.contains(entry.getStudentProfileId())) {
                throw new BusinessRuleException(
                        "STUDENT_NOT_IN_CLASS_SESSION",
                        "Học viên mã #" + entry.getStudentProfileId() + " không thuộc danh sách lớp học này."
                );
            }
            StudentProfile student = studentProfileRepository.findById(entry.getStudentProfileId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Không tìm thấy học viên mã #" + entry.getStudentProfileId() + "."));

            Attendance attendance = attendanceRepository
                    .findByClassSessionIdAndStudentProfileId(sessionId, student.getId())
                    .orElseGet(() -> new Attendance(session, student, entry.getStatus(), actor));

            attendance.setStatus(entry.getStatus());
            attendance.setMarkedByUser(actor);
            attendance.setInstructorNote(trimToNull(entry.getInstructorNote()));
            if (entry.getStatus() == AttendanceStatus.PRESENT || entry.getStatus() == AttendanceStatus.LATE) {
                if (attendance.getCheckInTime() == null) {
                    attendance.setCheckInTime(effectiveNow);
                }
            } else {
                attendance.setCheckInTime(null);
            }
            attendanceRepository.save(attendance);
        }

        if (session.getStatus() == ClassSessionStatus.SCHEDULED) {
            session.setStatus(ClassSessionStatus.COMPLETED);
        }
        classSessionRepository.save(session);
    }

    @Override
    public StudentScheduleViewDto getStudentScheduleAndAttendance(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ Học viên của tài khoản hiện tại."));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentProfileIdWithDetails(student.getId());
        List<Long> activeClassIds = enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE && e.getMartialClass() != null)
                .map(e -> e.getMartialClass().getId())
                .distinct()
                .toList();

        LocalDate today = LocalDate.now();
        LocalDate calendarFromDate = today.minusMonths(3);
        List<ClassSessionDto> upcomingSessions = new ArrayList<>();
        for (Long classId : activeClassIds) {
            MartialClass mc = enrollments.stream()
                    .map(Enrollment::getMartialClass)
                    .filter(Objects::nonNull)
                    .filter(c -> c.getId().equals(classId))
                    .findFirst()
                    .orElseThrow();
            classSessionRepository.findByMartialClassIdWithDetails(classId)
                    .stream()
                    .filter(s -> !s.getSessionDate().isBefore(calendarFromDate))
                    .map(s -> toSessionDtoWithClass(s, mc))
                    .forEach(upcomingSessions::add);
        }
        upcomingSessions.sort(Comparator.comparing(ClassSessionDto::sessionDate)
                .thenComparing(ClassSessionDto::startTime));

        List<StudentAttendanceHistoryDto> history = attendanceRepository
                .findByStudentProfileIdWithSession(student.getId())
                .stream()
                .map(a -> new StudentAttendanceHistoryDto(
                        a.getId(),
                        a.getClassSession().getSessionDate(),
                        DateTimeUtil.formatTimeRange(
                                a.getClassSession().getStartTime(), a.getClassSession().getEndTime()),
                        a.getClassSession().getMartialClass().getName(),
                        a.getClassSession().getMartialClass().getMartialArt().getName(),
                        a.getStatus(),
                        a.getInstructorNote()
                ))
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<PrivateSessionDto> upcomingPrivateSessions = privateSessionRepository
                .findUpcomingByStudentProfileIdWithDetails(
                        student.getId(),
                        calendarFromDate,
                        EnumSet.of(
                                PrivateSessionStatus.PENDING,
                                PrivateSessionStatus.AWAITING_PAYMENT,
                                PrivateSessionStatus.CONFIRMED,
                                PrivateSessionStatus.COMPLETED
                        )
                )
                .stream()
                .map(ps -> toUpcomingPrivateDto(ps, student, now))
                .toList();

        return new StudentScheduleViewDto(upcomingSessions, upcomingPrivateSessions, history);
    }

    private PrivateSessionDto toUpcomingPrivateDto(PrivateSession ps, StudentProfile student, LocalDateTime now) {
        LocalDateTime start = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
        LocalDateTime end = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime());
        LocalDateTime deadline48h = end.plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
        boolean withinAttendanceWindow = !now.isBefore(start) && !now.isAfter(deadline48h);
        boolean freeCancel = ps.getStatus() != PrivateSessionStatus.CONFIRMED
                || Duration.between(now, start).toMinutes() >= AppConstants.PRIVATE_CANCEL_FREE_HOURS * 60L;
        boolean attendanceActionAllowed = ps.getStatus() == PrivateSessionStatus.CONFIRMED && withinAttendanceWindow;
        boolean instructorStatusAdjustAllowed = (ps.getStatus() == PrivateSessionStatus.COMPLETED
                || ps.getStatus() == PrivateSessionStatus.NO_SHOW)
                && withinAttendanceWindow;
        boolean attendanceWindowExpired = (ps.getStatus() == PrivateSessionStatus.CONFIRMED
                || ps.getStatus() == PrivateSessionStatus.COMPLETED
                || ps.getStatus() == PrivateSessionStatus.NO_SHOW)
                && now.isAfter(deadline48h);
        boolean studentCancelAllowed = (ps.getStatus() == PrivateSessionStatus.PENDING
                || ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT
                || ps.getStatus() == PrivateSessionStatus.CONFIRMED)
                && now.isBefore(start);
        boolean instructorCancelAllowed = (ps.getStatus() == PrivateSessionStatus.CONFIRMED
                || ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT)
                && now.isBefore(end);
        return new PrivateSessionDto(
                ps.getId(),
                student.getId(),
                student.getStudentCode(),
                null,
                ps.getInstructorProfile().getId(),
                ps.getInstructorProfile().getInstructorCode(),
                ps.getInstructorProfile().getUser().getFullName(),
                ps.getMartialArt().getId(),
                ps.getMartialArt().getName(),
                null,
                null,
                ps.getRoom() != null ? ps.getRoom().getId() : null,
                ps.getRoom() != null ? ps.getRoom().getName() : null,
                ps.getSessionDate(),
                DateTimeUtil.dayOfWeekLabel(ps.getSessionDate().getDayOfWeek().getValue()),
                ps.getStartTime(),
                ps.getEndTime(),
                DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime()),
                ps.getGoalNote(),
                ps.getStatus(),
                ps.getCancelReason(),
                ps.getInstructorFeedback(),
                null,
                null,
                null,
                null,
                null,
                freeCancel,
                attendanceActionAllowed,
                instructorStatusAdjustAllowed,
                attendanceWindowExpired,
                studentCancelAllowed,
                instructorCancelAllowed,
                ps.getCreatedAt()
        );
    }

    private ClassSession getSessionAndCheckOwnership(Long sessionId, Long actorUserId, boolean isAdmin) {
        ClassSession session = classSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học mã #" + sessionId + "."));
        if (!isAdmin && !session.getInstructorProfile().getUser().getId().equals(actorUserId)) {
            throw new AccessDeniedException("Bạn chỉ được điểm danh buổi học do mình đứng lớp.");
        }
        return session;
    }

    private EditWindowCheck evaluateEditWindow(ClassSession session, boolean isAdmin, LocalDateTime now) {
        if (session.getStatus() == ClassSessionStatus.CANCELLED) {
            return new EditWindowCheck(false, "Buổi học đã bị hủy nên không thể điểm danh.");
        }
        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (now.isBefore(sessionStart)) {
            return new EditWindowCheck(
                    false,
                    "Chưa đến giờ bắt đầu buổi học (" + DateTimeUtil.formatDate(session.getSessionDate())
                            + " " + session.getStartTime() + ") — chưa thể mở điểm danh."
            );
        }
        if (isAdmin) {
            return new EditWindowCheck(true, "Quyền Quản trị viên: được phép cập nhật điểm danh không giới hạn 48 giờ sau buổi học.");
        }
        LocalDateTime deadline = LocalDateTime.of(session.getSessionDate(), session.getEndTime())
                .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);

        if (now.isAfter(deadline)) {
            return new EditWindowCheck(
                    false,
                    "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                            + " giờ sau khi kết thúc buổi học; chỉ Quản trị viên mới được chỉnh sửa."
            );
        }
        return new EditWindowCheck(
                true,
                "Đang trong khung điểm danh hợp lệ (tối đa " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                        + " giờ sau giờ kết thúc buổi học)."
        );
    }

    private ClassSessionDto toSessionDto(ClassSession session) {
        return toSessionDtoWithClass(session, session.getMartialClass());
    }

    private ClassSessionDto toSessionDtoWithClass(ClassSession session, MartialClass mc) {
        boolean isSubstitute = !Objects.equals(
                session.getInstructorProfile().getId(),
                mc.getInstructorProfile().getId()
        );
        return new ClassSessionDto(
                session.getId(),
                mc.getId(),
                mc.getClassCode(),
                mc.getName(),
                mc.getMartialArt().getId(),
                mc.getMartialArt().getName(),
                session.getInstructorProfile().getId(),
                session.getInstructorProfile().getUser().getFullName(),
                isSubstitute,
                session.getRoom().getId(),
                session.getRoom().getName(),
                session.getSessionDate(),
                DateTimeUtil.dayOfWeekLabel(session.getSessionDate().getDayOfWeek().getValue()),
                session.getStartTime(),
                session.getEndTime(),
                DateTimeUtil.formatTimeRange(session.getStartTime(), session.getEndTime()),
                session.getTopic(),
                session.getStatus(),
                session.getNotes()
        );
    }

    /** Học viên có tài khoản bị khoá (LOCKED) bị loại khỏi danh sách lớp / điểm danh. */
    private static boolean isStudentAccountActive(Enrollment enrollment) {
        return enrollment.getStudentProfile().getUser().getStatus() == UserStatus.ACTIVE;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record EditWindowCheck(boolean editable, String message) {
    }
}
