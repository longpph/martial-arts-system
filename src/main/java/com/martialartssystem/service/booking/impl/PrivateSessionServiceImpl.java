package com.martialartssystem.service.booking.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.booking.AvailableTimeSlotDto;
import com.martialartssystem.dto.booking.InstructorAvailabilitiesViewDto;
import com.martialartssystem.dto.booking.InstructorAvailabilityDto;
import com.martialartssystem.dto.booking.InstructorAvailabilityForm;
import com.martialartssystem.dto.booking.InstructorPrivateSessionsViewDto;
import com.martialartssystem.dto.booking.PrivateInstructorOptionDto;
import com.martialartssystem.dto.booking.PrivatePackageOptionDto;
import com.martialartssystem.dto.booking.PrivateRoomOptionDto;
import com.martialartssystem.dto.booking.PrivateSessionBookingForm;
import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.booking.PrivateSpecialtyOptionDto;
import com.martialartssystem.dto.booking.StudentPrivateBookingViewDto;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.exception.ScheduleConflictException;
import com.martialartssystem.model.booking.InstructorAvailability;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.Payment;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.booking.InstructorAvailabilityRepository;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.PaymentRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.service.booking.PrivateSessionService;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.training.ScheduleConflictService;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PrivateSessionServiceImpl implements PrivateSessionService {

    private static final Set<PrivateSessionStatus> BLOCKING_PRIVATE_STATUSES =
            EnumSet.of(PrivateSessionStatus.AWAITING_PAYMENT, PrivateSessionStatus.CONFIRMED);
    private static final Set<PrivateSessionStatus> STUDENT_ACTIVE_BOOKING_STATUSES =
            EnumSet.of(PrivateSessionStatus.PENDING, PrivateSessionStatus.AWAITING_PAYMENT, PrivateSessionStatus.CONFIRMED);
    private static final Set<PrivateSessionStatus> PACKAGE_RESERVING_STATUSES =
            EnumSet.of(PrivateSessionStatus.PENDING, PrivateSessionStatus.CONFIRMED);

    private final InstructorAvailabilityRepository availabilityRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MartialArtRepository martialArtRepository;
    private final TrainingRoomRepository trainingRoomRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final ClassSessionRepository classSessionRepository;
    private final BeltPromotionRepository beltPromotionRepository;
    private final UserRepository userRepository;
    private final ScheduleConflictService scheduleConflictService;
    private final InvoiceService invoiceService;

    public PrivateSessionServiceImpl(
            InstructorAvailabilityRepository availabilityRepository,
            PrivateSessionRepository privateSessionRepository,
            InstructorProfileRepository instructorProfileRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            StudentProfileRepository studentProfileRepository,
            MartialArtRepository martialArtRepository,
            TrainingRoomRepository trainingRoomRepository,
            EnrollmentRepository enrollmentRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            ClassSessionRepository classSessionRepository,
            BeltPromotionRepository beltPromotionRepository,
            UserRepository userRepository,
            ScheduleConflictService scheduleConflictService,
            InvoiceService invoiceService
    ) {
        this.availabilityRepository = availabilityRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.martialArtRepository = martialArtRepository;
        this.trainingRoomRepository = trainingRoomRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.classSessionRepository = classSessionRepository;
        this.beltPromotionRepository = beltPromotionRepository;
        this.userRepository = userRepository;
        this.scheduleConflictService = scheduleConflictService;
        this.invoiceService = invoiceService;
    }

    @Override
    public InstructorAvailabilitiesViewDto getInstructorAvailabilitiesView(Long instructorUserId) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        List<InstructorAvailabilityDto> items = availabilityRepository
                .findByInstructorProfileIdOrdered(instructor.getId())
                .stream()
                .map(this::toAvailabilityDto)
                .toList();

        return new InstructorAvailabilitiesViewDto(
                instructor.getUser().getFullName(),
                instructor.getInstructorCode(),
                instructor.isAcceptingPrivate(),
                instructor.getPrivateHourlyRate(),
                items
        );
    }

    @Override
    @Transactional
    public Long createAvailability(Long instructorUserId, InstructorAvailabilityForm form) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        validateAvailabilityTimes(form.getStartTime(), form.getEndTime());

        Integer dayOfWeek = null;
        LocalDate specificDate = null;
        if (form.isRecurring()) {
            dayOfWeek = form.getDayOfWeek();
            if (dayOfWeek == null || dayOfWeek < 1 || dayOfWeek > 7) {
                throw new BusinessRuleException(
                        "INVALID_DAY_OF_WEEK",
                        "Khung giờ định kỳ phải chọn thứ trong tuần từ Thứ 2 (1) đến Chủ Nhật (7)."
                );
            }
        } else {
            specificDate = form.getSpecificDate();
            if (specificDate == null) {
                throw new BusinessRuleException(
                        "MISSING_SPECIFIC_DATE",
                        "Khung giờ theo ngày cụ thể bắt buộc phải chọn ngày."
                );
            }
            if (specificDate.isBefore(LocalDate.now())) {
                throw new BusinessRuleException(
                        "PAST_AVAILABILITY_DATE",
                        "Không thể khai báo khung giờ rảnh cho ngày trong quá khứ."
                );
            }
        }

        assertNoOverlappingActiveAvailability(
                instructor.getId(), form.isRecurring(), dayOfWeek, specificDate,
                form.getStartTime(), form.getEndTime(), null
        );

        InstructorAvailability availability = new InstructorAvailability(
                instructor,
                form.isRecurring(),
                dayOfWeek,
                specificDate,
                form.getStartTime(),
                form.getEndTime()
        );
        availability.setActive(true);
        return availabilityRepository.save(availability).getId();
    }

    @Override
    @Transactional
    public void toggleAvailability(Long instructorUserId, Long availabilityId) {
        InstructorAvailability availability = availabilityRepository.findByIdWithInstructor(availabilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khung giờ rảnh mã #" + availabilityId + "."));
        if (!availability.getInstructorProfile().getUser().getId().equals(instructorUserId)) {
            throw new AccessDeniedException("Bạn chỉ được chỉnh sửa khung giờ rảnh của chính mình.");
        }

        boolean nextActive = !availability.isActive();
        if (nextActive) {
            assertNoOverlappingActiveAvailability(
                    availability.getInstructorProfile().getId(),
                    availability.isRecurring(),
                    availability.getDayOfWeek(),
                    availability.getSpecificDate(),
                    availability.getStartTime(),
                    availability.getEndTime(),
                    availability.getId()
            );
        }
        availability.setActive(nextActive);
        availabilityRepository.save(availability);
    }

    @Override
    @Transactional
    public void deleteAvailability(Long instructorUserId, Long availabilityId) {
        InstructorAvailability availability = availabilityRepository.findByIdWithInstructor(availabilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khung giờ rảnh mã #" + availabilityId + "."));
        if (!availability.getInstructorProfile().getUser().getId().equals(instructorUserId)) {
            throw new AccessDeniedException("Bạn chỉ được xóa khung giờ rảnh của chính mình.");
        }
        availabilityRepository.delete(availability);
    }

    @Override
    @Transactional
    public List<AvailableTimeSlotDto> getAvailableSlots(Long instructorProfileId, LocalDate date) {
        if (date == null || date.isBefore(LocalDate.now())) {
            return List.of();
        }
        releaseExpiredAwaitingPaymentSessions(LocalDateTime.now());

        InstructorProfile instructor = instructorProfileRepository.findByIdWithUser(instructorProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ Huấn luyện viên mã #" + instructorProfileId + "."));
        if (!instructor.isAcceptingPrivate() || instructor.getUser().getStatus() != UserStatus.ACTIVE) {
            return List.of();
        }

        int dayOfWeek = date.getDayOfWeek().getValue();
        List<InstructorAvailability> availabilities = availabilityRepository
                .findActiveApplicableForDate(instructorProfileId, dayOfWeek, date);
        if (availabilities.isEmpty()) {
            return List.of();
        }

        List<TimeInterval> busyIntervals = new ArrayList<>();
        List<ClassSession> groupSessions = classSessionRepository
                .findByInstructorProfileIdAndSessionDateAndStatusOrderByStartTimeAsc(
                        instructorProfileId, date, ClassSessionStatus.SCHEDULED);
        for (ClassSession cs : groupSessions) {
            busyIntervals.add(new TimeInterval(cs.getStartTime(), cs.getEndTime()));
        }

        List<PrivateSession> privateSessions = privateSessionRepository
                .findByInstructorProfileIdAndSessionDateAndStatusInOrderByStartTimeAsc(
                        instructorProfileId, date, BLOCKING_PRIVATE_STATUSES);
        for (PrivateSession ps : privateSessions) {
            busyIntervals.add(new TimeInterval(ps.getStartTime(), ps.getEndTime()));
        }

        List<TimeInterval> freeWindows = new ArrayList<>();
        LocalTime minStartForToday = date.equals(LocalDate.now()) ? LocalTime.now().plusMinutes(30) : null;

        for (InstructorAvailability avail : availabilities) {
            LocalTime windowStart = avail.getStartTime();
            LocalTime windowEnd = avail.getEndTime();
            if (minStartForToday != null) {
                if (!minStartForToday.isBefore(windowEnd)) {
                    continue;
                }
                if (minStartForToday.isAfter(windowStart)) {
                    windowStart = roundUpToNextQuarterHour(minStartForToday);
                    if (!windowStart.isBefore(windowEnd)) {
                        continue;
                    }
                }
            }
            freeWindows.addAll(subtractBusyIntervals(new TimeInterval(windowStart, windowEnd), busyIntervals));
        }

        return mergeIntervals(freeWindows).stream()
                .filter(iv -> Duration.between(iv.start(), iv.end()).toMinutes() >= AppConstants.PRIVATE_MIN_SLOT_MINUTES)
                .map(iv -> new AvailableTimeSlotDto(
                        date,
                        iv.start(),
                        iv.end(),
                        DateTimeUtil.formatTimeRange(iv.start(), iv.end()),
                        (int) Duration.between(iv.start(), iv.end()).toMinutes()
                ))
                .toList();
    }

    @Override
    @Transactional
    public StudentPrivateBookingViewDto getStudentPrivateBookingView(Long studentUserId) {
        releaseExpiredAwaitingPaymentSessions(LocalDateTime.now());
        StudentProfile student = requireStudentProfile(studentUserId);

        List<PrivateInstructorOptionDto> instructorOptions = loadAcceptingPrivateInstructors();
        List<PrivatePackageOptionDto> activePackages = enrollmentRepository
                .findByStudentProfileIdWithDetails(student.getId())
                .stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE
                        && e.getTuitionPackage().getPackageType() == PackageType.PRIVATE_1ON1
                        && e.getRemainingSessions() != null
                        && e.getRemainingSessions() > 0
                        && !e.getEndDate().isBefore(LocalDate.now()))
                .map(e -> new PrivatePackageOptionDto(
                        e.getId(),
                        e.getTuitionPackage().getName(),
                        e.getTuitionPackage().getMartialArt() != null ? e.getTuitionPackage().getMartialArt().getId() : null,
                        e.getTuitionPackage().getMartialArt() != null
                                ? e.getTuitionPackage().getMartialArt().getName() : "Mọi bộ môn",
                        e.getRemainingSessions(),
                        e.getTotalSessions(),
                        e.getEndDate(),
                        e.getPreferredInstructor() != null ? e.getPreferredInstructor().getId() : null
                ))
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<PrivateSession> rawSessions = privateSessionRepository
                .findByStudentProfileIdWithDetails(student.getId());
        List<PrivateSessionDto> sessions = toPrivateSessionDtos(rawSessions, now);

        return new StudentPrivateBookingViewDto(instructorOptions, activePackages, sessions);
    }

    @Override
    @Transactional
    public Long bookPrivateSession(Long studentUserId, PrivateSessionBookingForm form) {
        LocalDateTime now = LocalDateTime.now();
        releaseExpiredAwaitingPaymentSessions(now);

        StudentProfile student = requireStudentProfile(studentUserId);
        InstructorProfile instructor = instructorProfileRepository.findByIdWithUser(form.getInstructorProfileId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Huấn luyện viên đã chọn."));

        if (!instructor.isAcceptingPrivate() || instructor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "INSTRUCTOR_NOT_ACCEPTING_PRIVATE",
                    "Huấn luyện viên " + instructor.getUser().getFullName() + " hiện không nhận lịch kèm riêng 1-1."
            );
        }

        MartialArt martialArt = martialArtRepository.findById(form.getMartialArtId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bộ môn võ đã chọn."));
        if (!martialArt.isActive()) {
            throw new BusinessRuleException("MARTIAL_ART_INACTIVE", "Bộ môn võ đã chọn hiện không còn hoạt động.");
        }

        // BR-003: Chuyên môn HLV kèm riêng 1-1
        InstructorSpecialty specialty = instructorSpecialtyRepository
                .findByInstructorProfileIdAndMartialArtId(instructor.getId(), martialArt.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "INSTRUCTOR_SPECIALTY_MISMATCH",
                        "HLV " + instructor.getUser().getFullName() + " không có chuyên môn bộ môn "
                                + martialArt.getName() + "."
                ));
        if (!specialty.isCanTeachPrivate()) {
            throw new BusinessRuleException(
                    "INSTRUCTOR_CANNOT_TEACH_PRIVATE",
                    "HLV " + instructor.getUser().getFullName() + " hiện không đăng ký dạy kèm 1-1 bộ môn "
                            + martialArt.getName() + "."
            );
        }

        validateBookingDateTime(form.getSessionDate(), form.getStartTime(), form.getEndTime(), now);
        assertWithinInstructorAvailability(
                instructor.getId(), form.getSessionDate(), form.getStartTime(), form.getEndTime());

        // BR-002: Chống trùng lịch chéo 2 bảng cho HLV
        scheduleConflictService.assertInstructorAvailable(
                instructor.getId(), form.getSessionDate(), form.getStartTime(), form.getEndTime(), null, null);

        // Chống học viên tự đặt 2 lịch 1-1 chồng giờ
        List<PrivateSession> studentConflicts = privateSessionRepository.findConflictingStudentSessions(
                student.getId(),
                form.getSessionDate(),
                form.getStartTime(),
                form.getEndTime(),
                STUDENT_ACTIVE_BOOKING_STATUSES,
                null
        );
        if (!studentConflicts.isEmpty()) {
            throw new BusinessRuleException(
                    "STUDENT_PRIVATE_CONFLICT",
                    "Bạn đã có một lịch kèm riêng 1-1 khác trùng khung giờ "
                            + DateTimeUtil.formatTimeRange(form.getStartTime(), form.getEndTime())
                            + " ngày " + DateTimeUtil.formatDate(form.getSessionDate()) + "."
            );
        }

        Enrollment linkedEnrollment = null;
        if (form.getEnrollmentId() != null) {
            linkedEnrollment = validateAndLoadPrivatePackage(student.getId(), form.getEnrollmentId(), martialArt, form.getSessionDate());
        } else {
            if (instructor.getPrivateHourlyRate() == null
                    || instructor.getPrivateHourlyRate().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException(
                        "MISSING_HOURLY_RATE",
                        "HLV " + instructor.getUser().getFullName() + " chưa cấu hình học phí kèm lẻ theo giờ. Vui lòng chọn dùng gói kèm 1-1 hoặc liên hệ Lễ tân."
                );
            }
        }

        PrivateSession session = new PrivateSession(
                student,
                instructor,
                martialArt,
                form.getSessionDate(),
                form.getStartTime(),
                form.getEndTime()
        );
        session.setEnrollment(linkedEnrollment);
        session.setGoalNote(trimToNull(form.getGoalNote()));
        session.setStatus(PrivateSessionStatus.PENDING);

        return privateSessionRepository.save(session).getId();
    }

    @Override
    @Transactional
    public String cancelByStudent(Long studentUserId, Long sessionId, String reason, LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = privateSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm riêng 1-1 mã #" + sessionId + "."));

        if (!session.getStudentProfile().getUser().getId().equals(studentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền hủy lịch kèm riêng của học viên khác.");
        }

        PrivateSessionStatus currentStatus = session.getStatus();
        if (currentStatus != PrivateSessionStatus.PENDING
                && currentStatus != PrivateSessionStatus.AWAITING_PAYMENT
                && currentStatus != PrivateSessionStatus.CONFIRMED) {
            throw new BusinessRuleException(
                    "CANNOT_CANCEL_PRIVATE_SESSION",
                    "Không thể hủy buổi 1-1 đang ở trạng thái '" + currentStatus.getDisplayName() + "'."
            );
        }

        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (!effectiveNow.isBefore(sessionStart)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_ALREADY_STARTED",
                    "Buổi kèm riêng 1-1 đã đến hoặc qua giờ bắt đầu ("
                            + DateTimeUtil.formatDate(session.getSessionDate()) + " " + session.getStartTime()
                            + ") nên học viên không thể tự hủy lịch."
            );
        }

        String cleanReason = trimToNull(reason);
        boolean deducted = false;
        boolean lateStandaloneCancel = false;

        if (currentStatus == PrivateSessionStatus.AWAITING_PAYMENT) {
            cancelAttachedUnpaidInvoice(session.getId(),
                    cleanReason != null ? cleanReason : "Học viên hủy buổi đặt lẻ 1-1 trước khi thanh toán");
        } else if (currentStatus == PrivateSessionStatus.CONFIRMED) {
            long minutesUntilStart = Duration.between(effectiveNow, sessionStart).toMinutes();
            boolean freeCancel = minutesUntilStart >= AppConstants.PRIVATE_CANCEL_FREE_HOURS * 60L;

            if (!freeCancel) {
                if (session.getEnrollment() != null) {
                    deductOnePackageSession(session.getEnrollment());
                    deducted = true;
                } else {
                    lateStandaloneCancel = true;
                }
            }
        }

        String finalReason = cleanReason != null ? cleanReason : "Học viên chủ động hủy lịch";
        if (deducted) {
            finalReason += " (Hủy sát giờ dưới " + AppConstants.PRIVATE_CANCEL_FREE_HOURS + " giờ — trừ 1 buổi)";
        } else if (lateStandaloneCancel) {
            finalReason += " (Hủy sát giờ dưới " + AppConstants.PRIVATE_CANCEL_FREE_HOURS + " giờ — không hoàn phí)";
        }
        session.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
        session.setCancelReason(truncate(finalReason, 300));
        privateSessionRepository.save(session);
        revertScheduledPromotionsForPrivateSession(session.getId());

        if (deducted) {
            return "Đã hủy buổi kèm 1-1. Do hủy trước giờ tập dưới "
                    + AppConstants.PRIVATE_CANCEL_FREE_HOURS + " giờ, hệ thống đã trừ 1 buổi trong gói.";
        }
        return "Đã hủy buổi kèm riêng 1-1 thành công (không bị trừ buổi).";
    }

    @Override
    @Transactional
    public InstructorPrivateSessionsViewDto getInstructorPrivateSessionsView(Long instructorUserId) {
        LocalDateTime now = LocalDateTime.now();
        releaseExpiredAwaitingPaymentSessions(now);

        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        List<PrivateSessionDto> sessions = toPrivateSessionDtos(
                privateSessionRepository.findByInstructorProfileIdWithDetails(instructor.getId()), now);

        List<PrivateRoomOptionDto> rooms = trainingRoomRepository
                .findByStatusAndRoomTypeOrderByCodeAsc(RoomStatus.ACTIVE, RoomType.PRIVATE_ZONE)
                .stream()
                .map(r -> new PrivateRoomOptionDto(r.getId(), r.getCode(), r.getName(), r.getRoomType()))
                .toList();

        return new InstructorPrivateSessionsViewDto(
                instructor.isAcceptingPrivate(),
                instructor.getPrivateHourlyRate(),
                rooms,
                sessions
        );
    }

    @Override
    @Transactional
    public String confirmPrivateSession(Long instructorUserId, Long sessionId, Long roomId, boolean isAdmin) {
        LocalDateTime now = LocalDateTime.now();
        releaseExpiredAwaitingPaymentSessions(now);

        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, isAdmin);
        if (session.getStatus() != PrivateSessionStatus.PENDING) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_PENDING",
                    "Chỉ có thể xác nhận yêu cầu kèm 1-1 đang ở trạng thái Chờ HLV xác nhận."
            );
        }

        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (!sessionStart.isAfter(now)) {
            throw new BusinessRuleException(
                    "SESSION_ALREADY_STARTED",
                    "Buổi học đã quá giờ bắt đầu nên không thể xác nhận."
            );
        }

        // BR-002: Kèm riêng 1-1 tự động gán Phòng kèm riêng 1-1 (PRIVATE_ZONE) và kiểm tra chống trùng sàn/HLV
        TrainingRoom assignedRoom = resolveAndReservePrivateRoom(session, roomId);
        session.setRoom(assignedRoom);

        // Trường hợp 1: Dùng gói kèm 1-1 đã mua -> chuyển thẳng CONFIRMED (BR-007)
        if (session.getEnrollment() != null) {
            enrollmentRepository.findByIdForUpdate(session.getEnrollment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói kèm 1-1 liên kết."));
            Enrollment enrollment = enrollmentRepository.findByIdWithDetails(session.getEnrollment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói kèm 1-1 liên kết."));
            if (enrollment.getStatus() != EnrollmentStatus.ACTIVE
                    || enrollment.getRemainingSessions() == null
                    || enrollment.getRemainingSessions() <= 0) {
                throw new BusinessRuleException(
                        "ENROLLMENT_NO_REMAINING_SESSIONS",
                        "Gói kèm 1-1 của học viên không còn hiệu lực hoặc đã hết số buổi còn lại."
                );
            }
            long alreadyConfirmedCount = privateSessionRepository.countByEnrollmentIdAndStatusIn(
                    enrollment.getId(), EnumSet.of(PrivateSessionStatus.CONFIRMED));
            if (alreadyConfirmedCount >= enrollment.getRemainingSessions()) {
                throw new BusinessRuleException(
                        "ENROLLMENT_FULLY_BOOKED",
                        "Học viên đã có " + alreadyConfirmedCount + " buổi đã xác nhận, bằng số buổi còn lại của gói."
                );
            }

            session.setStatus(PrivateSessionStatus.CONFIRMED);
            privateSessionRepository.save(session);
            return "Đã xác nhận buổi kèm 1-1 theo gói học thành công.";
        }

        // Trường hợp 2: Đặt lẻ 1-1 -> Thầy confirm trước -> AWAITING_PAYMENT + tự sinh hóa đơn (ADR-012 & BR-007)
        BigDecimal fee = calculateSingleSessionFee(
                session.getInstructorProfile().getPrivateHourlyRate(),
                session.getStartTime(),
                session.getEndTime()
        );
        LocalDateTime dueDate = calculateSingleSessionDueDate(now, sessionStart);

        session.setStatus(PrivateSessionStatus.AWAITING_PAYMENT);
        PrivateSession savedSession = privateSessionRepository.save(session);

        User actorUser = userRepository.findById(instructorUserId).orElse(null);
        Invoice invoice = invoiceService.createForPrivateSession(
                savedSession,
                fee,
                dueDate,
                actorUser,
                "Hóa đơn buổi kèm riêng 1-1 đặt lẻ — " + savedSession.getMartialArt().getName()
        );

        return "Đã xác nhận buổi đặt lẻ 1-1 và tự động sinh hóa đơn " + invoice.getInvoiceCode()
                + " (chờ học viên thanh toán để hoàn tất xác nhận).";
    }

    @Override
    @Transactional
    public void rejectPrivateSession(Long instructorUserId, Long sessionId, String reason, boolean isAdmin) {
        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, isAdmin);
        if (session.getStatus() != PrivateSessionStatus.PENDING) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_PENDING",
                    "Chỉ được từ chối yêu cầu đang ở trạng thái Chờ HLV xác nhận."
            );
        }
        String cleanReason = trimToNull(reason);
        session.setStatus(PrivateSessionStatus.REJECTED);
        session.setCancelReason(cleanReason != null ? truncate(cleanReason, 300) : "HLV từ chối yêu cầu đặt lịch");
        privateSessionRepository.save(session);
    }

    @Override
    @Transactional
    public void completePrivateSession(Long instructorUserId, Long sessionId, String feedback, boolean isAdmin) {
        completePrivateSession(instructorUserId, sessionId, feedback, isAdmin, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void completePrivateSession(
            Long instructorUserId, Long sessionId, String feedback, boolean isAdmin, LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, isAdmin);
        if (session.getStatus() != PrivateSessionStatus.CONFIRMED) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_CONFIRMED",
                    "Chỉ có thể hoàn thành buổi 1-1 đang ở trạng thái Đã xác nhận."
            );
        }
        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (effectiveNow.isBefore(sessionStart)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_STARTED",
                    "Chưa đến giờ bắt đầu buổi kèm riêng 1-1 ("
                            + DateTimeUtil.formatDate(session.getSessionDate()) + " " + session.getStartTime()
                            + ") — chưa thể xác nhận hoàn thành buổi tập."
            );
        }
        LocalDateTime deadline = LocalDateTime.of(session.getSessionDate(), session.getEndTime())
                .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
        if (!isAdmin && effectiveNow.isAfter(deadline)) {
            throw new BusinessRuleException(
                    "ATTENDANCE_WINDOW_CLOSED",
                    "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                            + " giờ sau khi kết thúc buổi tập; chỉ Quản trị viên mới được điều chỉnh."
            );
        }
        session.setStatus(PrivateSessionStatus.COMPLETED);
        session.setInstructorFeedback(trimToNull(feedback));
        privateSessionRepository.save(session);

        if (session.getEnrollment() != null) {
            deductOnePackageSession(session.getEnrollment());
        }
    }

    @Override
    @Transactional
    public void markNoShow(Long instructorUserId, Long sessionId, String note, boolean isAdmin) {
        markNoShow(instructorUserId, sessionId, note, isAdmin, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void markNoShow(Long instructorUserId, Long sessionId, String note, boolean isAdmin, LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, isAdmin);
        if (session.getStatus() != PrivateSessionStatus.CONFIRMED) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_CONFIRMED",
                    "Chỉ có thể đánh dấu vắng mặt cho buổi 1-1 đang ở trạng thái Đã xác nhận."
            );
        }
        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (effectiveNow.isBefore(sessionStart)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_STARTED",
                    "Chưa đến giờ bắt đầu buổi kèm riêng 1-1 ("
                            + DateTimeUtil.formatDate(session.getSessionDate()) + " " + session.getStartTime()
                            + ") — chưa thể đánh dấu học viên vắng mặt."
            );
        }
        LocalDateTime deadline = LocalDateTime.of(session.getSessionDate(), session.getEndTime())
                .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
        if (!isAdmin && effectiveNow.isAfter(deadline)) {
            throw new BusinessRuleException(
                    "ATTENDANCE_WINDOW_CLOSED",
                    "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                            + " giờ sau khi kết thúc buổi tập; chỉ Quản trị viên mới được điều chỉnh."
            );
        }
        String cleanNote = trimToNull(note);
        session.setStatus(PrivateSessionStatus.NO_SHOW);
        session.setCancelReason(cleanNote != null ? truncate(cleanNote, 300) : "Học viên vắng mặt không báo trước");
        privateSessionRepository.save(session);
        revertScheduledPromotionsForPrivateSession(session.getId());

        // BR-007: Học viên NO_SHOW trừ 1 buổi nếu dùng gói
        if (session.getEnrollment() != null) {
            deductOnePackageSession(session.getEnrollment());
        }
    }

    @Override
    @Transactional
    public void cancelByInstructor(Long instructorUserId, Long sessionId, String reason, boolean isAdmin) {
        cancelByInstructor(instructorUserId, sessionId, reason, isAdmin, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void cancelByInstructor(
            Long instructorUserId, Long sessionId, String reason, boolean isAdmin, LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, isAdmin);
        if (session.getStatus() != PrivateSessionStatus.CONFIRMED
                && session.getStatus() != PrivateSessionStatus.AWAITING_PAYMENT) {
            throw new BusinessRuleException(
                    "CANNOT_INSTRUCTOR_CANCEL",
                    "Chỉ có thể báo bận đột xuất cho buổi 1-1 đang ở trạng thái Đã xác nhận hoặc Chờ thanh toán."
            );
        }

        LocalDateTime sessionEnd = LocalDateTime.of(session.getSessionDate(), session.getEndTime());
        if (!effectiveNow.isBefore(sessionEnd)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_ALREADY_ENDED",
                    "Buổi kèm riêng 1-1 đã qua giờ kết thúc nên không thể báo bận hủy lịch; hãy xác nhận Hoàn thành hoặc Vắng mặt."
            );
        }

        String cleanReason = trimToNull(reason);
        if (session.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT) {
            cancelAttachedUnpaidInvoice(session.getId(),
                    cleanReason != null ? "HLV báo bận: " + cleanReason : "HLV báo bận đột xuất");
        }

        // BR-007: HLV báo bận đột xuất tuyệt đối không trừ buổi gói của học viên
        session.setStatus(PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR);
        session.setCancelReason(cleanReason != null ? truncate(cleanReason, 300) : "HLV bận đột xuất");
        privateSessionRepository.save(session);
        revertScheduledPromotionsForPrivateSession(session.getId());
    }

    private void revertScheduledPromotionsForPrivateSession(Long privateSessionId) {
        List<BeltPromotion> scheduledPromotions = beltPromotionRepository
                .findByPrivateSessionIdAndStatus(privateSessionId, BeltPromotionStatus.SCHEDULED);
        for (BeltPromotion promotion : scheduledPromotions) {
            promotion.setPrivateSession(null);
            promotion.setStatus(BeltPromotionStatus.NOMINATED);
        }
        if (!scheduledPromotions.isEmpty()) {
            beltPromotionRepository.saveAll(scheduledPromotions);
        }
    }

    @Override
    @Transactional
    public int releaseExpiredAwaitingPaymentSessions(LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        List<PrivateSession> expiredSessions = privateSessionRepository.findExpiredAwaitingPaymentSessions(
                PrivateSessionStatus.AWAITING_PAYMENT,
                InvoiceStatus.UNPAID,
                effectiveNow
        );

        int count = 0;
        for (PrivateSession ps : expiredSessions) {
            ps.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
            ps.setCancelReason("Tự động hủy do quá hạn thanh toán hóa đơn đặt lẻ");
            privateSessionRepository.save(ps);

            invoiceRepository.findByPrivateSessionId(ps.getId()).ifPresent(inv -> {
                if (inv.getStatus() == InvoiceStatus.UNPAID) {
                    inv.setStatus(InvoiceStatus.CANCELLED);
                    inv.setNotes("Tự động hủy do quá hạn thanh toán buổi đặt lẻ 1-1");
                    invoiceRepository.save(inv);

                    List<Payment> pendingPayments = paymentRepository
                            .findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(inv.getId(), PaymentStatus.PENDING);
                    for (Payment pending : pendingPayments) {
                        pending.setStatus(PaymentStatus.FAILED);
                        pending.setNote("Tự động đóng do hóa đơn đặt lẻ 1-1 quá hạn thanh toán");
                    }
                    if (!pendingPayments.isEmpty()) {
                        paymentRepository.saveAll(pendingPayments);
                    }
                }
            });
            count++;
        }
        return count;
    }

    private TrainingRoom resolveAndReservePrivateRoom(PrivateSession session, Long requestedRoomId) {
        // BR-002 & BR-013: Khóa bi quan hồ sơ HLV trước khi kiểm tra trùng lịch để tránh 2 luồng xác nhận đồng thời trùng giờ HLV
        instructorProfileRepository.findByIdForUpdate(session.getInstructorProfile().getId());

        if (requestedRoomId != null) {
            TrainingRoom lockedRoom = trainingRoomRepository.findByIdForUpdate(requestedRoomId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng tập mã #" + requestedRoomId + "."));
            if (lockedRoom.getStatus() != RoomStatus.ACTIVE) {
                throw new BusinessRuleException(
                        "ROOM_NOT_ACTIVE",
                        "Phòng tập " + lockedRoom.getName() + " hiện không ở trạng thái hoạt động."
                );
            }
            if (lockedRoom.getRoomType() != RoomType.PRIVATE_ZONE) {
                throw new BusinessRuleException(
                        "ROOM_NOT_PRIVATE_ZONE",
                        "Buổi kèm riêng 1-1 chỉ được sử dụng Phòng kèm riêng 1-1 (không dùng sàn lớp nhóm "
                                + lockedRoom.getName() + ")."
                );
            }
            scheduleConflictService.assertNoConflict(
                    session.getInstructorProfile().getId(),
                    lockedRoom.getId(),
                    session.getSessionDate(),
                    session.getStartTime(),
                    session.getEndTime(),
                    null,
                    session.getId()
            );
            return lockedRoom;
        }

        List<TrainingRoom> privateRooms = trainingRoomRepository
                .findByStatusAndRoomTypeOrderByCodeAsc(RoomStatus.ACTIVE, RoomType.PRIVATE_ZONE);
        if (privateRooms.isEmpty()) {
            throw new BusinessRuleException(
                    "PRIVATE_ROOM_NOT_CONFIGURED",
                    "Hệ thống chưa có Phòng kèm riêng 1-1 nào đang hoạt động. Vui lòng liên hệ Quản trị viên."
            );
        }

        // Kiểm tra HLV trước để báo lỗi chính xác nếu chính HLV đang trùng lịch
        scheduleConflictService.assertInstructorAvailable(
                session.getInstructorProfile().getId(),
                session.getSessionDate(),
                session.getStartTime(),
                session.getEndTime(),
                null,
                session.getId()
        );

        ScheduleConflictException lastRoomConflict = null;
        for (TrainingRoom candidate : privateRooms) {
            TrainingRoom lockedRoom = trainingRoomRepository.findByIdForUpdate(candidate.getId())
                    .orElse(candidate);
            if (lockedRoom.getStatus() != RoomStatus.ACTIVE || lockedRoom.getRoomType() != RoomType.PRIVATE_ZONE) {
                continue;
            }
            try {
                scheduleConflictService.assertRoomAvailable(
                        lockedRoom.getId(),
                        session.getSessionDate(),
                        session.getStartTime(),
                        session.getEndTime(),
                        null,
                        session.getId()
                );
                return lockedRoom;
            } catch (ScheduleConflictException ex) {
                lastRoomConflict = ex;
            }
        }

        if (lastRoomConflict != null) {
            throw lastRoomConflict;
        }
        throw new BusinessRuleException(
                "PRIVATE_ROOM_NOT_CONFIGURED",
                "Không tìm thấy Phòng kèm riêng 1-1 khả dụng trong khung giờ này."
        );
    }

    private InstructorProfile requireInstructorProfile(Long userId) {
        return instructorProfileRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Huấn luyện viên."));
    }

    private StudentProfile requireStudentProfile(Long userId) {
        return studentProfileRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Học viên."));
    }

    private PrivateSession getSessionForInstructorAction(Long sessionId, Long actorUserId, boolean isAdmin) {
        PrivateSession session = privateSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm riêng 1-1 mã #" + sessionId + "."));
        if (!isAdmin && !session.getInstructorProfile().getUser().getId().equals(actorUserId)) {
            throw new AccessDeniedException("Bạn chỉ được thao tác trên lịch kèm riêng 1-1 do mình phụ trách.");
        }
        return session;
    }

    private void validateAvailabilityTimes(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Giờ bắt đầu phải trước giờ kết thúc.");
        }
        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes < AppConstants.PRIVATE_MIN_SLOT_MINUTES) {
            throw new BusinessRuleException(
                    "AVAILABILITY_TOO_SHORT",
                    "Khung giờ rảnh phải kéo dài tối thiểu " + AppConstants.PRIVATE_MIN_SLOT_MINUTES + " phút."
            );
        }
    }

    private void assertNoOverlappingActiveAvailability(
            Long instructorProfileId,
            boolean recurring,
            Integer dayOfWeek,
            LocalDate specificDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeId
    ) {
        List<InstructorAvailability> existing = availabilityRepository
                .findByInstructorProfileIdOrdered(instructorProfileId);
        for (InstructorAvailability item : existing) {
            if (!item.isActive()) {
                continue;
            }
            if (excludeId != null && item.getId().equals(excludeId)) {
                continue;
            }
            boolean sameSlotDay = recurring
                    ? (item.isRecurring() && dayOfWeek.equals(item.getDayOfWeek()))
                    : (!item.isRecurring() && specificDate.equals(item.getSpecificDate()));
            if (sameSlotDay && item.getStartTime().isBefore(endTime) && startTime.isBefore(item.getEndTime())) {
                throw new BusinessRuleException(
                        "OVERLAPPING_AVAILABILITY",
                        "Khung giờ rảnh bị chồng lấn với khung "
                                + DateTimeUtil.formatTimeRange(item.getStartTime(), item.getEndTime())
                                + " đã khai báo trước đó."
                );
            }
        }
    }

    private void validateBookingDateTime(
            LocalDate sessionDate, LocalTime startTime, LocalTime endTime, LocalDateTime now) {
        if (sessionDate == null || startTime == null || endTime == null) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Vui lòng chọn đầy đủ ngày và khung giờ tập.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Giờ bắt đầu phải trước giờ kết thúc.");
        }
        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes < AppConstants.PRIVATE_MIN_SLOT_MINUTES || minutes > AppConstants.PRIVATE_MAX_SLOT_MINUTES) {
            throw new BusinessRuleException(
                    "INVALID_SESSION_DURATION",
                    "Thời lượng buổi kèm 1-1 phải từ " + AppConstants.PRIVATE_MIN_SLOT_MINUTES
                            + " đến " + AppConstants.PRIVATE_MAX_SLOT_MINUTES + " phút."
            );
        }
        LocalDateTime sessionStart = LocalDateTime.of(sessionDate, startTime);
        if (!sessionStart.isAfter(now)) {
            throw new BusinessRuleException(
                    "PAST_BOOKING_TIME",
                    "Thời điểm bắt đầu buổi kèm riêng phải nằm ở tương lai."
            );
        }
    }

    private void assertWithinInstructorAvailability(
            Long instructorProfileId, LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        List<InstructorAvailability> availabilities = availabilityRepository.findActiveApplicableForDate(
                instructorProfileId, sessionDate.getDayOfWeek().getValue(), sessionDate);
        List<TimeInterval> mergedWindows = mergeIntervals(
                availabilities.stream()
                        .map(a -> new TimeInterval(a.getStartTime(), a.getEndTime()))
                        .toList()
        );
        boolean covered = mergedWindows.stream()
                .anyMatch(iv -> !startTime.isBefore(iv.start()) && !endTime.isAfter(iv.end()));
        if (!covered) {
            throw new BusinessRuleException(
                    "OUTSIDE_INSTRUCTOR_AVAILABILITY",
                    "Khung giờ " + DateTimeUtil.formatTimeRange(startTime, endTime)
                            + " ngày " + DateTimeUtil.formatDate(sessionDate)
                            + " không nằm trong lịch rảnh kèm 1-1 do HLV công bố."
            );
        }
    }

    private Enrollment validateAndLoadPrivatePackage(
            Long studentProfileId, Long enrollmentId, MartialArt martialArt, LocalDate sessionDate) {
        Enrollment enrollment = enrollmentRepository.findByIdWithDetails(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói kèm 1-1 mã #" + enrollmentId + "."));
        if (!enrollment.getStudentProfile().getId().equals(studentProfileId)) {
            throw new AccessDeniedException("Bạn không thể sử dụng gói học phí của học viên khác.");
        }
        if (enrollment.getTuitionPackage().getPackageType() != PackageType.PRIVATE_1ON1) {
            throw new BusinessRuleException("INVALID_PACKAGE_TYPE", "Gói học đã chọn không phải là gói kèm riêng 1-1.");
        }
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "ENROLLMENT_NOT_ACTIVE",
                    "Gói kèm 1-1 đang ở trạng thái '" + enrollment.getStatus().getDisplayName() + "', chưa thể đặt lịch."
            );
        }
        if (sessionDate.isAfter(enrollment.getEndDate())) {
            throw new BusinessRuleException(
                    "BOOKING_AFTER_PACKAGE_EXPIRY",
                    "Ngày tập " + DateTimeUtil.formatDate(sessionDate)
                            + " vượt quá hạn sử dụng gói (" + DateTimeUtil.formatDate(enrollment.getEndDate()) + ")."
            );
        }
        if (enrollment.getTuitionPackage().getMartialArt() != null
                && !enrollment.getTuitionPackage().getMartialArt().getId().equals(martialArt.getId())) {
            throw new BusinessRuleException(
                    "PACKAGE_MARTIAL_ART_MISMATCH",
                    "Gói học đã chọn chỉ áp dụng cho bộ môn " + enrollment.getTuitionPackage().getMartialArt().getName() + "."
            );
        }
        if (enrollment.getRemainingSessions() == null || enrollment.getRemainingSessions() <= 0) {
            throw new BusinessRuleException("ENROLLMENT_NO_REMAINING_SESSIONS", "Gói kèm 1-1 đã hết số buổi còn lại.");
        }

        long reservedCount = privateSessionRepository.countByEnrollmentIdAndStatusIn(
                enrollment.getId(), PACKAGE_RESERVING_STATUSES);
        if (reservedCount >= enrollment.getRemainingSessions()) {
            throw new BusinessRuleException(
                    "ENROLLMENT_QUOTA_RESERVED",
                    "Bạn đã đặt trước " + reservedCount + "/" + enrollment.getRemainingSessions()
                            + " buổi còn lại của gói. Vui lòng hoàn thành hoặc hủy lịch cũ trước khi đặt thêm."
            );
        }
        return enrollment;
    }

    private BigDecimal calculateSingleSessionFee(BigDecimal hourlyRate, LocalTime startTime, LocalTime endTime) {
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException(
                    "MISSING_HOURLY_RATE",
                    "HLV chưa cấu hình học phí kèm riêng theo giờ nên không thể lập hóa đơn đặt lẻ."
            );
        }
        long minutes = Duration.between(startTime, endTime).toMinutes();
        return hourlyRate
                .multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private LocalDateTime calculateSingleSessionDueDate(LocalDateTime now, LocalDateTime sessionStart) {
        // Edge Case #1: trước giờ học 6h hoặc trong vòng 24h kể từ lúc Thầy duyệt, lấy mốc sớm hơn
        LocalDateTime max24h = now.plusHours(AppConstants.PRIVATE_INVOICE_DUE_HOURS_AFTER_CONFIRM);
        LocalDateTime beforeSession6h = sessionStart.minusHours(AppConstants.PRIVATE_INVOICE_DUE_HOURS_BEFORE_SESSION);
        LocalDateTime candidate = beforeSession6h.isBefore(max24h) ? beforeSession6h : max24h;
        if (!candidate.isAfter(now)) {
            return sessionStart;
        }
        return candidate;
    }

    @Override
    @Transactional
    public List<PrivateSessionDto> findAllForAdmin(PrivateSessionStatus status) {
        LocalDateTime now = LocalDateTime.now();
        releaseExpiredAwaitingPaymentSessions(now);
        List<PrivateSession> filtered = privateSessionRepository.findAllWithDetails().stream()
                .filter(ps -> status == null || ps.getStatus() == status)
                .toList();
        return toPrivateSessionDtos(filtered, now);
    }

    @Override
    @Transactional
    public String instructorAdjustPrivateSessionStatus(
            Long instructorUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason
    ) {
        return instructorAdjustPrivateSessionStatus(
                instructorUserId, sessionId, targetStatus, reason, LocalDateTime.now());
    }

    @Override
    @Transactional
    public String instructorAdjustPrivateSessionStatus(
            Long instructorUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason,
            LocalDateTime now
    ) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = getSessionForInstructorAction(sessionId, instructorUserId, false);
        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        LocalDateTime deadline = LocalDateTime.of(session.getSessionDate(), session.getEndTime())
                .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);

        if (effectiveNow.isBefore(sessionStart)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_STARTED",
                    "Chưa đến giờ bắt đầu buổi kèm riêng 1-1 ("
                            + DateTimeUtil.formatDate(session.getSessionDate()) + " " + session.getStartTime()
                            + ") — chưa thể điều chỉnh điểm danh."
            );
        }
        if (effectiveNow.isAfter(deadline)) {
            throw new BusinessRuleException(
                    "ATTENDANCE_WINDOW_CLOSED",
                    "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                            + " giờ sau khi kết thúc buổi tập; chỉ Quản trị viên mới được điều chỉnh."
            );
        }
        return adjustPrivateSessionStatusCore(session, targetStatus, reason, effectiveNow, "HLV");
    }

    @Override
    @Transactional
    public String adminAdjustPrivateSessionStatus(
            Long adminUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason
    ) {
        return adminAdjustPrivateSessionStatus(adminUserId, sessionId, targetStatus, reason, LocalDateTime.now());
    }

    @Override
    @Transactional
    public String adminAdjustPrivateSessionStatus(
            Long adminUserId,
            Long sessionId,
            PrivateSessionStatus targetStatus,
            String reason,
            LocalDateTime now
    ) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        PrivateSession session = privateSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm riêng 1-1 mã #" + sessionId + "."));
        return adjustPrivateSessionStatusCore(session, targetStatus, reason, effectiveNow, "Quản trị viên");
    }

    private String adjustPrivateSessionStatusCore(
            PrivateSession session,
            PrivateSessionStatus targetStatus,
            String reason,
            LocalDateTime effectiveNow,
            String actorLabel
    ) {
        if (targetStatus != PrivateSessionStatus.CONFIRMED
                && targetStatus != PrivateSessionStatus.COMPLETED
                && targetStatus != PrivateSessionStatus.NO_SHOW) {
            throw new BusinessRuleException(
                    "INVALID_ADMIN_STATUS_TARGET",
                    "Chỉ cho phép điều chỉnh trạng thái điểm danh 1-1 giữa Đã xác nhận, Hoàn thành và Vắng mặt."
            );
        }

        String cleanReason = trimToNull(reason);
        if (cleanReason == null) {
            throw new BusinessRuleException(
                    "ADJUSTMENT_REASON_REQUIRED",
                    "Vui lòng nhập lý do điều chỉnh trạng thái điểm danh."
            );
        }

        PrivateSessionStatus currentStatus = session.getStatus();
        if (currentStatus != PrivateSessionStatus.CONFIRMED
                && currentStatus != PrivateSessionStatus.COMPLETED
                && currentStatus != PrivateSessionStatus.NO_SHOW) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_ADJUSTABLE",
                    "Không thể điều chỉnh điểm danh cho buổi 1-1 đang ở trạng thái '" + currentStatus.getDisplayName() + "'."
            );
        }
        if (currentStatus == targetStatus) {
            throw new BusinessRuleException(
                    "STATUS_UNCHANGED",
                    "Buổi kèm riêng 1-1 hiện đã ở trạng thái '" + targetStatus.getDisplayName() + "'."
            );
        }

        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if ((targetStatus == PrivateSessionStatus.COMPLETED || targetStatus == PrivateSessionStatus.NO_SHOW)
                && effectiveNow.isBefore(sessionStart)) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_NOT_STARTED",
                    "Chưa đến giờ bắt đầu buổi kèm riêng 1-1 ("
                            + DateTimeUtil.formatDate(session.getSessionDate()) + " " + session.getStartTime()
                            + ") — không thể chuyển sang '" + targetStatus.getDisplayName() + "'."
            );
        }

        boolean wasConsumed = currentStatus == PrivateSessionStatus.COMPLETED || currentStatus == PrivateSessionStatus.NO_SHOW;
        boolean willConsume = targetStatus == PrivateSessionStatus.COMPLETED || targetStatus == PrivateSessionStatus.NO_SHOW;

        if (session.getEnrollment() != null) {
            if (!wasConsumed && willConsume) {
                deductOnePackageSession(session.getEnrollment());
            } else if (wasConsumed && !willConsume) {
                restoreOnePackageSession(session.getEnrollment(), effectiveNow.toLocalDate());
            }
        }

        session.setStatus(targetStatus);
        if (targetStatus == PrivateSessionStatus.CONFIRMED) {
            session.setCancelReason(null);
            session.setInstructorFeedback(truncate("[" + actorLabel + " hoàn trạng thái] " + cleanReason, 500));
        } else if (targetStatus == PrivateSessionStatus.COMPLETED) {
            session.setCancelReason(null);
            session.setInstructorFeedback(truncate("[" + actorLabel + " điều chỉnh] " + cleanReason, 500));
        } else {
            session.setCancelReason(truncate("[" + actorLabel + " điều chỉnh] " + cleanReason, 300));
            revertScheduledPromotionsForPrivateSession(session.getId());
        }
        privateSessionRepository.save(session);

        if (wasConsumed && !willConsume && session.getEnrollment() != null) {
            return "Đã chuyển buổi 1-1 sang '" + targetStatus.getDisplayName()
                    + "' và tự động hoàn lại 1 buổi vào gói học của học viên.";
        }
        if (!wasConsumed && willConsume && session.getEnrollment() != null) {
            return "Đã chuyển buổi 1-1 sang '" + targetStatus.getDisplayName()
                    + "' và tự động trừ 1 buổi trong gói học của học viên.";
        }
        return "Đã điều chỉnh trạng thái buổi kèm 1-1 sang '" + targetStatus.getDisplayName() + "' thành công.";
    }

    private void restoreOnePackageSession(Enrollment enrollment, LocalDate today) {
        Enrollment managed = enrollmentRepository.findByIdForUpdate(enrollment.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói học liên kết."));
        if (managed.getRemainingSessions() != null) {
            int maxSessions = managed.getTotalSessions() != null ? managed.getTotalSessions() : Integer.MAX_VALUE;
            int restored = Math.min(managed.getRemainingSessions() + 1, maxSessions);
            managed.setRemainingSessions(restored);
            if (managed.getStatus() == EnrollmentStatus.COMPLETED
                    && restored > 0
                    && (managed.getEndDate() == null || !managed.getEndDate().isBefore(today))) {
                managed.setStatus(EnrollmentStatus.ACTIVE);
            }
            enrollmentRepository.save(managed);
        }
    }

    private void deductOnePackageSession(Enrollment enrollment) {
        Enrollment managed = enrollmentRepository.findByIdForUpdate(enrollment.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói học liên kết."));
        if (managed.getRemainingSessions() != null && managed.getRemainingSessions() > 0) {
            int remaining = managed.getRemainingSessions() - 1;
            managed.setRemainingSessions(remaining);
            if (remaining <= 0) {
                managed.setStatus(EnrollmentStatus.COMPLETED);
            }
            enrollmentRepository.save(managed);
        }
    }

    private void cancelAttachedUnpaidInvoice(Long privateSessionId, String reason) {
        invoiceRepository.findByPrivateSessionId(privateSessionId).ifPresent(found -> {
            Invoice locked = invoiceRepository.findByIdForUpdate(found.getId()).orElse(found);
            if (locked.getStatus() == InvoiceStatus.PAID) {
                throw new BusinessRuleException(
                        "INVOICE_ALREADY_PAID",
                        "Hóa đơn đặt lẻ 1-1 vừa được xác nhận thanh toán; vui lòng tải lại trang và thực hiện hủy theo trạng thái Đã xác nhận."
                );
            }
            if (locked.getStatus() == InvoiceStatus.UNPAID) {
                locked.setStatus(InvoiceStatus.CANCELLED);
                locked.setNotes(truncate(reason, 500));
                invoiceRepository.save(locked);

                List<Payment> pendingPayments = paymentRepository
                        .findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(locked.getId(), PaymentStatus.PENDING);
                for (Payment pending : pendingPayments) {
                    pending.setStatus(PaymentStatus.FAILED);
                    pending.setNote(truncate("Hóa đơn đặt lẻ 1-1 đã hủy: " + reason, 300));
                }
                if (!pendingPayments.isEmpty()) {
                    paymentRepository.saveAll(pendingPayments);
                }
            }
        });
    }

    private List<PrivateInstructorOptionDto> loadAcceptingPrivateInstructors() {
        List<InstructorProfile> instructors = instructorProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE);
        List<PrivateInstructorOptionDto> result = new ArrayList<>();
        for (InstructorProfile ip : instructors) {
            if (!ip.isAcceptingPrivate()) {
                continue;
            }
            List<PrivateSpecialtyOptionDto> specialties = instructorSpecialtyRepository
                    .findByInstructorProfileIdWithMartialArt(ip.getId())
                    .stream()
                    .filter(s -> s.isCanTeachPrivate() && s.getMartialArt().isActive())
                    .map(s -> new PrivateSpecialtyOptionDto(s.getMartialArt().getId(), s.getMartialArt().getName()))
                    .toList();
            if (!specialties.isEmpty()) {
                result.add(new PrivateInstructorOptionDto(
                        ip.getId(),
                        ip.getInstructorCode(),
                        ip.getUser().getFullName(),
                        ip.getPrivateHourlyRate(),
                        ip.getYearsOfExperience(),
                        specialties
                ));
            }
        }
        return result;
    }

    private InstructorAvailabilityDto toAvailabilityDto(InstructorAvailability item) {
        return new InstructorAvailabilityDto(
                item.getId(),
                item.isRecurring(),
                item.getDayOfWeek(),
                item.getDayOfWeek() != null ? DateTimeUtil.dayOfWeekLabel(item.getDayOfWeek()) : null,
                item.getSpecificDate(),
                item.getStartTime(),
                item.getEndTime(),
                DateTimeUtil.formatTimeRange(item.getStartTime(), item.getEndTime()),
                item.isActive()
        );
    }

    private List<PrivateSessionDto> toPrivateSessionDtos(List<PrivateSession> sessions, LocalDateTime now) {
        if (sessions.isEmpty()) {
            return List.of();
        }
        List<Long> ids = sessions.stream().map(PrivateSession::getId).toList();
        java.util.Map<Long, Invoice> invoiceBySessionId = new java.util.HashMap<>();
        for (Invoice inv : invoiceRepository.findByPrivateSessionIdIn(ids)) {
            if (inv.getPrivateSession() != null) {
                invoiceBySessionId.put(inv.getPrivateSession().getId(), inv);
            }
        }
        return sessions.stream()
                .map(ps -> toPrivateSessionDto(ps, now, invoiceBySessionId.get(ps.getId())))
                .toList();
    }

    private PrivateSessionDto toPrivateSessionDto(PrivateSession ps, LocalDateTime now, Invoice attachedInvoice) {
        LocalDateTime sessionStart = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
        LocalDateTime sessionEnd = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime());
        LocalDateTime deadline48h = sessionEnd.plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
        boolean withinAttendanceWindow = !now.isBefore(sessionStart) && !now.isAfter(deadline48h);
        boolean freeCancelEligible = ps.getStatus() == PrivateSessionStatus.PENDING
                || ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT
                || (ps.getStatus() == PrivateSessionStatus.CONFIRMED
                && Duration.between(now, sessionStart).toMinutes() >= AppConstants.PRIVATE_CANCEL_FREE_HOURS * 60L);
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
                && now.isBefore(sessionStart);
        boolean instructorCancelAllowed = (ps.getStatus() == PrivateSessionStatus.CONFIRMED
                || ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT)
                && now.isBefore(sessionEnd);

        return new PrivateSessionDto(
                ps.getId(),
                ps.getStudentProfile().getId(),
                ps.getStudentProfile().getStudentCode(),
                ps.getStudentProfile().getUser().getFullName(),
                ps.getInstructorProfile().getId(),
                ps.getInstructorProfile().getInstructorCode(),
                ps.getInstructorProfile().getUser().getFullName(),
                ps.getMartialArt().getId(),
                ps.getMartialArt().getName(),
                ps.getEnrollment() != null ? ps.getEnrollment().getId() : null,
                ps.getEnrollment() != null ? ps.getEnrollment().getTuitionPackage().getName() : null,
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
                attachedInvoice != null ? attachedInvoice.getId() : null,
                attachedInvoice != null ? attachedInvoice.getInvoiceCode() : null,
                attachedInvoice != null ? attachedInvoice.getStatus() : null,
                attachedInvoice != null ? attachedInvoice.getTotalAmount() : null,
                attachedInvoice != null ? attachedInvoice.getDueDate() : null,
                freeCancelEligible,
                attendanceActionAllowed,
                instructorStatusAdjustAllowed,
                attendanceWindowExpired,
                studentCancelAllowed,
                instructorCancelAllowed,
                ps.getCreatedAt()
        );
    }

    private List<TimeInterval> subtractBusyIntervals(TimeInterval window, List<TimeInterval> busyList) {
        List<TimeInterval> current = List.of(window);
        for (TimeInterval busy : busyList) {
            List<TimeInterval> next = new ArrayList<>();
            for (TimeInterval seg : current) {
                if (!busy.start().isBefore(seg.end()) || !seg.start().isBefore(busy.end())) {
                    next.add(seg);
                    continue;
                }
                if (seg.start().isBefore(busy.start())) {
                    next.add(new TimeInterval(seg.start(), busy.start()));
                }
                if (busy.end().isBefore(seg.end())) {
                    next.add(new TimeInterval(busy.end(), seg.end()));
                }
            }
            current = next;
        }
        return current;
    }

    private List<TimeInterval> mergeIntervals(List<TimeInterval> intervals) {
        if (intervals.isEmpty()) {
            return List.of();
        }
        List<TimeInterval> sorted = intervals.stream()
                .sorted(Comparator.comparing(TimeInterval::start).thenComparing(TimeInterval::end))
                .toList();
        List<TimeInterval> merged = new ArrayList<>();
        TimeInterval active = sorted.get(0);
        for (int i = 1; i < sorted.size(); i++) {
            TimeInterval next = sorted.get(i);
            if (!next.start().isAfter(active.end())) {
                LocalTime maxEnd = next.end().isAfter(active.end()) ? next.end() : active.end();
                active = new TimeInterval(active.start(), maxEnd);
            } else {
                merged.add(active);
                active = next;
            }
        }
        merged.add(active);
        return merged;
    }

    private LocalTime roundUpToNextQuarterHour(LocalTime time) {
        int minute = time.getMinute();
        int remainder = minute % 15;
        if (remainder == 0 && time.getSecond() == 0 && time.getNano() == 0) {
            return time.withSecond(0).withNano(0);
        }
        int addMinutes = 15 - remainder;
        LocalTime rounded = time.withSecond(0).withNano(0).plusMinutes(addMinutes);
        return rounded.isBefore(time) ? LocalTime.of(23, 59) : rounded;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private record TimeInterval(LocalTime start, LocalTime end) {
    }
}
