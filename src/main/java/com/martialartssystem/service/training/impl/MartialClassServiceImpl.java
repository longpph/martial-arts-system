package com.martialartssystem.service.training.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.training.AdminClassDetailDto;
import com.martialartssystem.dto.training.AdminClassSummaryDto;
import com.martialartssystem.dto.training.ClassScheduleDto;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.InstructorOptionDto;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.PublicClassCardDto;
import com.martialartssystem.dto.training.PublicClassDetailDto;
import com.martialartssystem.dto.training.PublicClassTimetableDto;
import com.martialartssystem.dto.training.SessionGenerationResultDto;
import com.martialartssystem.dto.training.SubstituteInstructorForm;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.exception.ScheduleConflictException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.TrialRequest;
import com.martialartssystem.model.training.ClassSchedule;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.TrialRequestRepository;
import com.martialartssystem.repository.training.ClassScheduleRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.training.MartialClassService;
import com.martialartssystem.service.training.ScheduleConflictService;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MartialClassServiceImpl implements MartialClassService {

    private static final Set<MartialClassStatus> PUBLIC_VISIBLE_STATUSES =
            EnumSet.of(MartialClassStatus.OPEN, MartialClassStatus.IN_PROGRESS);
    private static final Set<MartialClassStatus> ACTIVE_SCHEDULE_CLASS_STATUSES =
            EnumSet.of(MartialClassStatus.DRAFT, MartialClassStatus.OPEN, MartialClassStatus.IN_PROGRESS);

    private final MartialClassRepository martialClassRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final ClassSessionRepository classSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final MartialArtRepository martialArtRepository;
    private final BeltRankRepository beltRankRepository;
    private final TrainingRoomRepository trainingRoomRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final BeltPromotionRepository beltPromotionRepository;
    private final TrialRequestRepository trialRequestRepository;
    private final ScheduleConflictService scheduleConflictService;

    public MartialClassServiceImpl(
            MartialClassRepository martialClassRepository,
            ClassScheduleRepository classScheduleRepository,
            ClassSessionRepository classSessionRepository,
            EnrollmentRepository enrollmentRepository,
            MartialArtRepository martialArtRepository,
            BeltRankRepository beltRankRepository,
            TrainingRoomRepository trainingRoomRepository,
            InstructorProfileRepository instructorProfileRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            BeltPromotionRepository beltPromotionRepository,
            TrialRequestRepository trialRequestRepository,
            ScheduleConflictService scheduleConflictService
    ) {
        this.martialClassRepository = martialClassRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.classSessionRepository = classSessionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.martialArtRepository = martialArtRepository;
        this.beltRankRepository = beltRankRepository;
        this.trainingRoomRepository = trainingRoomRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.beltPromotionRepository = beltPromotionRepository;
        this.trialRequestRepository = trialRequestRepository;
        this.scheduleConflictService = scheduleConflictService;
    }

    @Override
    public List<AdminClassSummaryDto> findAllForAdmin(Long martialArtId, MartialClassStatus status) {
        List<MartialClass> classes = martialClassRepository.findAllWithDetails().stream()
                .filter(mc -> martialArtId == null || mc.getMartialArt().getId().equals(martialArtId))
                .filter(mc -> status == null || mc.getStatus() == status)
                .toList();

        if (classes.isEmpty()) {
            return List.of();
        }

        List<Long> classIds = classes.stream().map(MartialClass::getId).toList();
        Map<Long, Long> activeCounts = loadActiveEnrollmentCounts(classIds);
        Map<Long, List<ClassScheduleDto>> schedulesByClass = loadSchedulesByClass(classes);

        return classes.stream()
                .map(mc -> new AdminClassSummaryDto(
                        mc.getId(),
                        mc.getClassCode(),
                        mc.getName(),
                        mc.getMartialArt().getId(),
                        mc.getMartialArt().getName(),
                        mc.getMartialArt().isHasBeltSystem(),
                        mc.getInstructorProfile().getId(),
                        mc.getInstructorProfile().getUser().getFullName(),
                        mc.getRoom().getId(),
                        mc.getRoom().getName(),
                        mc.getSkillLevel(),
                        mc.getMinBeltRank() != null ? mc.getMinBeltRank().getName() : null,
                        mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getName() : null,
                        activeCounts.getOrDefault(mc.getId(), 0L),
                        mc.getMaxStudents(),
                        mc.getStartDate(),
                        mc.getEndDate(),
                        mc.getStatus(),
                        schedulesByClass.getOrDefault(mc.getId(), List.of())
                ))
                .toList();
    }

    @Override
    public AdminClassDetailDto getAdminDetail(Long classId) {
        MartialClass mc = getClassWithDetailsOrThrow(classId);
        long activeStudents = enrollmentRepository.countByMartialClassIdAndStatus(classId, EnrollmentStatus.ACTIVE);
        List<ClassScheduleDto> schedules = classScheduleRepository.findByMartialClassIdWithRoom(classId).stream()
                .map(cs -> toScheduleDto(cs, mc.getRoom()))
                .toList();
        List<ClassSessionDto> sessions = classSessionRepository.findByMartialClassIdWithDetails(classId).stream()
                .map(cs -> toSessionDto(cs, mc))
                .toList();

        return new AdminClassDetailDto(
                mc.getId(),
                mc.getClassCode(),
                mc.getName(),
                mc.getMartialArt().getId(),
                mc.getMartialArt().getName(),
                mc.getMartialArt().isHasBeltSystem(),
                mc.getInstructorProfile().getId(),
                mc.getInstructorProfile().getUser().getFullName(),
                mc.getInstructorProfile().getInstructorCode(),
                mc.getRoom().getId(),
                mc.getRoom().getName(),
                mc.getRoom().getMaxCapacity(),
                mc.getSkillLevel(),
                mc.getMinBeltRank() != null ? mc.getMinBeltRank().getName() : null,
                mc.getMinBeltRank() != null ? mc.getMinBeltRank().getColorHex() : null,
                mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getName() : null,
                mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getColorHex() : null,
                activeStudents,
                mc.getMaxStudents(),
                mc.getStartDate(),
                mc.getEndDate(),
                mc.getStatus(),
                mc.getDescription(),
                resolveAllowedNextStatuses(mc.getStatus(), activeStudents),
                schedules,
                sessions
        );
    }

    @Override
    public MartialClassForm buildEditForm(Long classId) {
        MartialClass mc = getClassWithDetailsOrThrow(classId);
        MartialClassForm form = new MartialClassForm();
        form.setClassCode(mc.getClassCode());
        form.setName(mc.getName());
        form.setMartialArtId(mc.getMartialArt().getId());
        form.setInstructorProfileId(mc.getInstructorProfile().getId());
        form.setRoomId(mc.getRoom().getId());
        form.setSkillLevel(mc.getSkillLevel());
        form.setMinBeltRankId(mc.getMinBeltRank() != null ? mc.getMinBeltRank().getId() : null);
        form.setMaxBeltRankId(mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getId() : null);
        form.setMaxStudents(mc.getMaxStudents());
        form.setStartDate(mc.getStartDate());
        form.setEndDate(mc.getEndDate());
        form.setDescription(mc.getDescription());
        return form;
    }

    @Override
    @Transactional
    public Long createClass(MartialClassForm form) {
        String normalizedCode = normalizeCode(form.getClassCode());
        if (martialClassRepository.existsByClassCodeIgnoreCase(normalizedCode)) {
            throw new BusinessRuleException("CLASS_CODE_EXISTS", "Mã lớp học '" + normalizedCode + "' đã tồn tại.");
        }

        ResolvedClassReferences refs = validateAndResolveClassForm(form, null);

        MartialClass martialClass = new MartialClass(
                normalizedCode,
                form.getName().trim(),
                refs.martialArt(),
                refs.instructor(),
                refs.room(),
                form.getMaxStudents(),
                form.getStartDate()
        );
        martialClass.setSkillLevel(form.getSkillLevel() != null ? form.getSkillLevel() : SkillLevel.ALL_LEVELS);
        martialClass.setMinBeltRank(refs.minBeltRank());
        martialClass.setMaxBeltRank(refs.maxBeltRank());
        martialClass.setEndDate(form.getEndDate());
        martialClass.setStatus(MartialClassStatus.DRAFT);
        martialClass.setDescription(trimToNull(form.getDescription()));

        List<Integer> selectedDays = form.getScheduleDays() == null
                ? List.of()
                : form.getScheduleDays().stream()
                .filter(d -> d != null && d >= 1 && d <= 7)
                .distinct()
                .sorted()
                .toList();

        if ((form.isOpenImmediately() || form.isAutoGenerateSessions()) && selectedDays.isEmpty()) {
            throw new BusinessRuleException(
                    "SCHEDULE_DAYS_REQUIRED",
                    "Vui lòng chọn ít nhất 1 thứ trong tuần cho lịch học cố định để mở tuyển sinh hoặc tự động sinh buổi học."
            );
        }

        if (!selectedDays.isEmpty()) {
            if (form.getScheduleStartTime() == null || form.getScheduleEndTime() == null
                    || !form.getScheduleStartTime().isBefore(form.getScheduleEndTime())) {
                throw new BusinessRuleException(
                        "INVALID_TIME_RANGE",
                        "Vui lòng nhập giờ bắt đầu nhỏ hơn giờ kết thúc cho lịch học cố định."
                );
            }
            for (Integer dayOfWeek : selectedDays) {
                assertNoCrossClassWeeklyConflict(
                        null,
                        refs.instructor(),
                        refs.room(),
                        form.getStartDate(),
                        form.getEndDate(),
                        dayOfWeek,
                        form.getScheduleStartTime(),
                        form.getScheduleEndTime()
                );
            }
        }

        if (form.isOpenImmediately()) {
            martialClass.setStatus(MartialClassStatus.OPEN);
        }

        MartialClass savedClass = martialClassRepository.save(martialClass);

        if (!selectedDays.isEmpty()) {
            List<ClassSchedule> schedulesToSave = new ArrayList<>();
            for (Integer dayOfWeek : selectedDays) {
                schedulesToSave.add(new ClassSchedule(
                        savedClass,
                        dayOfWeek,
                        form.getScheduleStartTime(),
                        form.getScheduleEndTime()
                ));
            }
            classScheduleRepository.saveAll(schedulesToSave);

            if (form.isAutoGenerateSessions()) {
                LocalDate fromDate = savedClass.getStartDate();
                LocalDate defaultTo = fromDate.plusDays(29);
                LocalDate toDate = (savedClass.getEndDate() != null && savedClass.getEndDate().isBefore(defaultTo))
                        ? savedClass.getEndDate()
                        : defaultTo;

                TrainingRoom lockedRoom = trainingRoomRepository.findByIdForUpdate(refs.room().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng / sàn tập."));

                Set<Integer> daySet = Set.copyOf(selectedDays);
                List<ClassSession> initialSessions = new ArrayList<>();
                for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
                    if (!daySet.contains(date.getDayOfWeek().getValue())) {
                        continue;
                    }
                    scheduleConflictService.assertNoConflict(
                            refs.instructor().getId(),
                            lockedRoom.getId(),
                            date,
                            form.getScheduleStartTime(),
                            form.getScheduleEndTime(),
                            null
                    );
                    ClassSession session = new ClassSession(
                            savedClass,
                            refs.instructor(),
                            lockedRoom,
                            date,
                            form.getScheduleStartTime(),
                            form.getScheduleEndTime()
                    );
                    session.setStatus(ClassSessionStatus.SCHEDULED);
                    initialSessions.add(session);
                }
                if (!initialSessions.isEmpty()) {
                    classSessionRepository.saveAll(initialSessions);
                }
            }
        }

        return savedClass.getId();
    }

    @Override
    @Transactional
    public void updateClass(Long classId, MartialClassForm form) {
        MartialClass existing = getClassWithDetailsOrThrow(classId);
        if (existing.getStatus() == MartialClassStatus.COMPLETED
                || existing.getStatus() == MartialClassStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "CLASS_LOCKED",
                    "Không thể chỉnh sửa lớp học đã kết thúc hoặc đã hủy."
            );
        }

        String normalizedCode = normalizeCode(form.getClassCode());
        if (martialClassRepository.existsByClassCodeIgnoreCaseAndIdNot(normalizedCode, classId)) {
            throw new BusinessRuleException("CLASS_CODE_EXISTS", "Mã lớp học '" + normalizedCode + "' đã tồn tại.");
        }

        long activeStudents = enrollmentRepository.countByMartialClassIdAndStatus(classId, EnrollmentStatus.ACTIVE);
        if (activeStudents > 0 && !existing.getMartialArt().getId().equals(form.getMartialArtId())) {
            throw new BusinessRuleException(
                    "MARTIAL_ART_LOCKED",
                    "Không thể đổi bộ môn võ khi lớp đã có học viên đang theo học."
            );
        }
        if (form.getMaxStudents() != null && form.getMaxStudents() < activeStudents) {
            throw new BusinessRuleException(
                    "MAX_STUDENTS_BELOW_ACTIVE",
                    "Sĩ số tối đa (" + form.getMaxStudents() + ") không được nhỏ hơn sĩ số đang học (" + activeStudents + ")."
            );
        }

        ResolvedClassReferences refs = validateAndResolveClassForm(form, classId);

        List<ClassSchedule> existingSchedules = classScheduleRepository.findByMartialClassIdWithRoom(classId);
        for (ClassSchedule schedule : existingSchedules) {
            TrainingRoom effectiveRoom = schedule.getRoom() != null ? schedule.getRoom() : refs.room();
            assertNoCrossClassWeeklyConflict(
                    classId,
                    refs.instructor(),
                    effectiveRoom,
                    form.getStartDate(),
                    form.getEndDate(),
                    schedule.getDayOfWeek(),
                    schedule.getStartTime(),
                    schedule.getEndTime()
            );
        }

        existing.setClassCode(normalizedCode);
        existing.setName(form.getName().trim());
        existing.setMartialArt(refs.martialArt());
        existing.setInstructorProfile(refs.instructor());
        existing.setRoom(refs.room());
        existing.setSkillLevel(form.getSkillLevel() != null ? form.getSkillLevel() : SkillLevel.ALL_LEVELS);
        existing.setMinBeltRank(refs.minBeltRank());
        existing.setMaxBeltRank(refs.maxBeltRank());
        existing.setMaxStudents(form.getMaxStudents());
        existing.setStartDate(form.getStartDate());
        existing.setEndDate(form.getEndDate());
        existing.setDescription(trimToNull(form.getDescription()));

        martialClassRepository.save(existing);
    }

    @Override
    @Transactional
    public void changeStatus(Long classId, MartialClassStatus targetStatus) {
        if (targetStatus == null) {
            throw new BusinessRuleException("INVALID_STATUS", "Trạng thái mục tiêu không hợp lệ.");
        }
        MartialClass martialClass = getClassWithDetailsOrThrow(classId);
        MartialClassStatus currentStatus = martialClass.getStatus();
        if (currentStatus == targetStatus) {
            return;
        }

        long blockingEnrollments = enrollmentRepository.countByMartialClassIdAndStatusIn(
                classId,
                EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED, EnrollmentStatus.PENDING_PAYMENT)
        );
        List<MartialClassStatus> allowed = resolveAllowedNextStatuses(currentStatus, blockingEnrollments);
        if (!allowed.contains(targetStatus)) {
            throw new BusinessRuleException(
                    "INVALID_STATUS_TRANSITION",
                    "Không thể chuyển lớp từ trạng thái '" + currentStatus.getDisplayName()
                            + "' sang '" + targetStatus.getDisplayName() + "'."
            );
        }

        if (targetStatus == MartialClassStatus.OPEN) {
            List<ClassSchedule> schedules = classScheduleRepository.findByMartialClassIdWithRoom(classId);
            if (schedules.isEmpty()) {
                throw new BusinessRuleException(
                        "SCHEDULE_REQUIRED",
                        "Vui lòng thiết lập ít nhất 1 khung lịch học cố định hàng tuần trước khi mở tuyển sinh lớp."
                );
            }
        }

        martialClass.setStatus(targetStatus);
        martialClassRepository.save(martialClass);
    }

    @Override
    @Transactional
    public void addSchedule(Long classId, ClassScheduleForm form) {
        MartialClass martialClass = getClassWithDetailsOrThrow(classId);
        if (martialClass.getStatus() == MartialClassStatus.COMPLETED
                || martialClass.getStatus() == MartialClassStatus.CANCELLED) {
            throw new BusinessRuleException("CLASS_LOCKED", "Không thể thêm lịch tuần cho lớp đã kết thúc hoặc đã hủy.");
        }

        LocalTime startTime = form.getStartTime();
        LocalTime endTime = form.getEndTime();
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new BusinessRuleException("INVALID_TIME_RANGE", "Giờ bắt đầu phải nhỏ hơn giờ kết thúc.");
        }

        TrainingRoom overrideRoom = null;
        if (form.getRoomId() != null && !form.getRoomId().equals(martialClass.getRoom().getId())) {
            overrideRoom = resolveActiveRoomForClass(form.getRoomId(), martialClass.getMaxStudents());
        }

        List<ClassSchedule> existingSchedules = classScheduleRepository.findByMartialClassIdWithRoom(classId);
        for (ClassSchedule existing : existingSchedules) {
            if (existing.getDayOfWeek().equals(form.getDayOfWeek())
                    && timesOverlap(startTime, endTime, existing.getStartTime(), existing.getEndTime())) {
                throw new BusinessRuleException(
                        "SCHEDULE_OVERLAP_INTERNAL",
                        "Khung giờ " + DateTimeUtil.formatTimeRange(startTime, endTime) + " vào "
                                + DateTimeUtil.dayOfWeekLabel(form.getDayOfWeek())
                                + " bị trùng với lịch tuần hiện có của lớp."
                );
            }
        }

        TrainingRoom effectiveRoom = overrideRoom != null ? overrideRoom : martialClass.getRoom();
        assertNoCrossClassWeeklyConflict(
                classId,
                martialClass.getInstructorProfile(),
                effectiveRoom,
                martialClass.getStartDate(),
                martialClass.getEndDate(),
                form.getDayOfWeek(),
                startTime,
                endTime
        );

        ClassSchedule schedule = new ClassSchedule(martialClass, form.getDayOfWeek(), startTime, endTime);
        schedule.setRoom(overrideRoom);
        classScheduleRepository.save(schedule);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long classId, Long scheduleId) {
        MartialClass martialClass = getClassWithDetailsOrThrow(classId);
        if (martialClass.getStatus() == MartialClassStatus.COMPLETED
                || martialClass.getStatus() == MartialClassStatus.CANCELLED) {
            throw new BusinessRuleException("CLASS_LOCKED", "Không thể sửa lịch tuần của lớp đã kết thúc hoặc đã hủy.");
        }

        ClassSchedule schedule = classScheduleRepository.findByIdAndMartialClassId(scheduleId, classId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khung lịch học cần xóa."));
        if (martialClass.getStatus() == MartialClassStatus.OPEN
                || martialClass.getStatus() == MartialClassStatus.IN_PROGRESS) {
            List<ClassSchedule> remaining = classScheduleRepository.findByMartialClassIdWithRoom(classId);
            if (remaining.size() <= 1) {
                throw new BusinessRuleException(
                        "LAST_SCHEDULE_REQUIRED",
                        "Lớp đang mở tuyển sinh hoặc đang hoạt động phải giữ lại ít nhất 1 khung lịch học cố định."
                );
            }
        }
        classScheduleRepository.delete(schedule);
    }

    @Override
    @Transactional
    public SessionGenerationResultDto generateSessions(Long classId, GenerateSessionsForm form) {
        MartialClass martialClass = getClassWithDetailsOrThrow(classId);
        if (martialClass.getStatus() == MartialClassStatus.COMPLETED
                || martialClass.getStatus() == MartialClassStatus.CANCELLED) {
            throw new BusinessRuleException("CLASS_LOCKED", "Không thể sinh buổi học cho lớp đã kết thúc hoặc đã hủy.");
        }

        LocalDate fromDate = form.getFromDate();
        LocalDate toDate = form.getToDate();
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new BusinessRuleException("INVALID_DATE_RANGE", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc.");
        }

        long spanDays = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        if (spanDays > AppConstants.MAX_SESSION_GENERATION_DAYS) {
            throw new BusinessRuleException(
                    "DATE_RANGE_TOO_LARGE",
                    "Mỗi lần chỉ được sinh lịch tối đa " + AppConstants.MAX_SESSION_GENERATION_DAYS + " ngày."
            );
        }

        if (fromDate.isBefore(martialClass.getStartDate())) {
            throw new BusinessRuleException(
                    "BEFORE_CLASS_START",
                    "Ngày bắt đầu sinh buổi học không được trước ngày khai giảng lớp ("
                            + DateTimeUtil.formatDate(martialClass.getStartDate()) + ")."
            );
        }
        if (martialClass.getEndDate() != null && toDate.isAfter(martialClass.getEndDate())) {
            throw new BusinessRuleException(
                    "AFTER_CLASS_END",
                    "Ngày kết thúc sinh buổi học không được sau ngày kết thúc lớp ("
                            + DateTimeUtil.formatDate(martialClass.getEndDate()) + ")."
            );
        }

        List<ClassSchedule> schedules = classScheduleRepository.findByMartialClassIdWithRoom(classId);
        if (schedules.isEmpty()) {
            throw new BusinessRuleException(
                    "SCHEDULE_REQUIRED",
                    "Lớp chưa có lịch học cố định hàng tuần. Vui lòng thêm lịch tuần trước khi sinh buổi học."
            );
        }

        // BR-002 & BR-013: Khóa bi quan hồ sơ HLV trước khi khóa phòng để tránh deadlock & trùng lịch đồng thời
        instructorProfileRepository.findByIdForUpdate(martialClass.getInstructorProfile().getId());

        Map<Integer, List<ClassSchedule>> schedulesByDay = schedules.stream()
                .collect(Collectors.groupingBy(ClassSchedule::getDayOfWeek));

        List<ClassSession> toSave = new ArrayList<>();
        int skippedCount = 0;

        for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
            int isoDayOfWeek = date.getDayOfWeek().getValue(); // 1=Mon .. 7=Sun
            List<ClassSchedule> daySchedules = schedulesByDay.get(isoDayOfWeek);
            if (daySchedules == null || daySchedules.isEmpty()) {
                continue;
            }

            for (ClassSchedule schedule : daySchedules) {
                boolean alreadyExists = classSessionRepository
                        .existsByMartialClassIdAndSessionDateAndStartTimeAndEndTimeAndStatusNot(
                                classId,
                                date,
                                schedule.getStartTime(),
                                schedule.getEndTime(),
                                ClassSessionStatus.CANCELLED
                        );
                if (alreadyExists) {
                    skippedCount++;
                    continue;
                }

                TrainingRoom sessionRoom = schedule.getRoom() != null ? schedule.getRoom() : martialClass.getRoom();
                TrainingRoom lockedRoom = trainingRoomRepository.findByIdForUpdate(sessionRoom.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng / sàn tập."));
                if (lockedRoom.getStatus() != RoomStatus.ACTIVE) {
                    throw new BusinessRuleException(
                            "ROOM_NOT_ACTIVE",
                            "Phòng tập " + lockedRoom.getName() + " hiện không ở trạng thái hoạt động."
                    );
                }
                if (lockedRoom.getRoomType() == RoomType.PRIVATE_ZONE) {
                    throw new BusinessRuleException(
                            "ROOM_PRIVATE_NOT_ALLOWED",
                            "Phòng " + lockedRoom.getName() + " là khu kèm riêng 1-1, không được dùng cho lớp học nhóm."
                    );
                }

                // BR-002: Kiểm tra xung đột Thầy & Phòng tập nguyên tử trong cùng transaction
                scheduleConflictService.assertNoConflict(
                        martialClass.getInstructorProfile().getId(),
                        lockedRoom.getId(),
                        date,
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        null
                );

                ClassSession session = new ClassSession(
                        martialClass,
                        martialClass.getInstructorProfile(),
                        lockedRoom,
                        date,
                        schedule.getStartTime(),
                        schedule.getEndTime()
                );
                session.setStatus(ClassSessionStatus.SCHEDULED);
                toSave.add(session);
            }
        }

        if (toSave.isEmpty() && skippedCount == 0) {
            throw new BusinessRuleException(
                    "NO_MATCHING_DATES",
                    "Trong khoảng ngày đã chọn không có ngày nào khớp với lịch học hàng tuần của lớp."
            );
        }

        if (!toSave.isEmpty()) {
            classSessionRepository.saveAll(toSave);
        }
        return new SessionGenerationResultDto(toSave.size(), skippedCount);
    }

    @Override
    @Transactional
    public void cancelSession(Long classId, Long sessionId, String reason) {
        ClassSession session = classSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học mã #" + sessionId + "."));
        if (!session.getMartialClass().getId().equals(classId)) {
            throw new ResourceNotFoundException("Buổi học không thuộc lớp đã chọn.");
        }
        if (session.getStatus() != ClassSessionStatus.SCHEDULED) {
            throw new BusinessRuleException("SESSION_NOT_SCHEDULED", "Chỉ có thể hủy buổi học đang ở trạng thái Đã lên lịch.");
        }
        session.setStatus(ClassSessionStatus.CANCELLED);
        String cleanReason = trimToNull(reason);
        if (cleanReason != null) {
            session.setNotes(cleanReason);
        }
        classSessionRepository.save(session);

        // Edge Case #6: Nếu có hồ sơ lên đai SCHEDULED gắn vào buổi học bị hủy -> tự động đưa về NOMINATED
        List<BeltPromotion> scheduledPromotions = beltPromotionRepository
                .findByClassSessionIdAndStatus(sessionId, BeltPromotionStatus.SCHEDULED);
        for (BeltPromotion promotion : scheduledPromotions) {
            promotion.setClassSession(null);
            promotion.setStatus(BeltPromotionStatus.NOMINATED);
        }
        if (!scheduledPromotions.isEmpty()) {
            beltPromotionRepository.saveAll(scheduledPromotions);
        }

        // Hoàn các yêu cầu học thử SCHEDULED gắn buổi bị hủy về CONTACTED để Lễ tân xếp buổi mới
        List<TrialRequest> scheduledTrials = trialRequestRepository
                .findByScheduledSessionIdAndStatus(sessionId, TrialRequestStatus.SCHEDULED);
        for (TrialRequest trial : scheduledTrials) {
            trial.setScheduledSession(null);
            trial.setStatus(TrialRequestStatus.CONTACTED);
            String existingNote = trial.getNote();
            String revertNotice = "Buổi học thử dự kiến đã bị hủy — vui lòng xếp buổi mới.";
            trial.setNote(existingNote == null || existingNote.isBlank()
                    ? revertNotice
                    : existingNote + " | " + revertNotice);
        }
        if (!scheduledTrials.isEmpty()) {
            trialRequestRepository.saveAll(scheduledTrials);
        }
    }

    @Override
    public List<ClassSessionDto> findSessionsFromDate(LocalDate fromDate, Long martialArtId) {
        LocalDate effectiveDate = fromDate != null ? fromDate : LocalDate.now();
        return classSessionRepository.findAllFromDateWithDetails(effectiveDate).stream()
                .filter(s -> martialArtId == null || s.getMartialClass().getMartialArt().getId().equals(martialArtId))
                .map(s -> toSessionDto(s, s.getMartialClass()))
                .toList();
    }

    @Override
    @Transactional
    public void assignSubstituteInstructor(Long sessionId, SubstituteInstructorForm form) {
        ClassSession session = classSessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học mã #" + sessionId + "."));

        if (session.getStatus() != ClassSessionStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "SESSION_NOT_SCHEDULED",
                    "Chỉ được gán Huấn luyện viên dạy thay cho buổi học đang ở trạng thái Đã lên lịch."
            );
        }

        InstructorProfile substitute = validateGroupInstructorForMartialArt(
                form.getInstructorProfileId(),
                session.getMartialClass().getMartialArt()
        );
        instructorProfileRepository.findByIdForUpdate(substitute.getId());

        // BR-002: Kiểm tra HLV dạy thay không bị trùng lịch (loại trừ chính buổi đang sửa)
        scheduleConflictService.assertInstructorAvailable(
                substitute.getId(),
                session.getSessionDate(),
                session.getStartTime(),
                session.getEndTime(),
                session.getId()
        );

        Long previousInstructorId = session.getInstructorProfile().getId();
        boolean instructorChanged = !Objects.equals(previousInstructorId, substitute.getId());

        session.setInstructorProfile(substitute);
        String note = trimToNull(form.getNote());
        if (note != null) {
            session.setNotes(note);
        }
        classSessionRepository.save(session);

        // Chỉ hoàn hồ sơ lên đai SCHEDULED về NOMINATED khi HLV đứng lớp thực sự thay đổi
        if (instructorChanged) {
            List<BeltPromotion> scheduledPromotions = beltPromotionRepository
                    .findByClassSessionIdAndStatus(sessionId, BeltPromotionStatus.SCHEDULED);
            for (BeltPromotion promotion : scheduledPromotions) {
                promotion.setClassSession(null);
                promotion.setStatus(BeltPromotionStatus.NOMINATED);
            }
            if (!scheduledPromotions.isEmpty()) {
                beltPromotionRepository.saveAll(scheduledPromotions);
            }
        }
    }

    @Override
    public Map<Long, List<InstructorOptionDto>> findEligibleGroupInstructorsMap(Collection<Long> martialArtIds) {
        if (martialArtIds == null || martialArtIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, List<InstructorOptionDto>> result = new HashMap<>();
        martialArtIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(artId -> result.put(artId, findEligibleGroupInstructorsByMartialArt(artId)));
        return result;
    }

    @Override
    public Map<Long, List<ClassSessionDto>> findUpcomingTrialSessionsByMartialArt(LocalDateTime now) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        return findSessionsFromDate(effectiveNow.toLocalDate(), null).stream()
                .filter(s -> s.status() == ClassSessionStatus.SCHEDULED)
                .filter(s -> LocalDateTime.of(s.sessionDate(), s.startTime()).isAfter(effectiveNow))
                .collect(Collectors.groupingBy(ClassSessionDto::martialArtId));
    }

    @Override
    public List<InstructorOptionDto> findActiveInstructorsForGroup() {
        List<InstructorProfile> instructors = instructorProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE);
        List<InstructorOptionDto> result = new ArrayList<>();
        for (InstructorProfile ip : instructors) {
            List<InstructorSpecialty> specialties = instructorSpecialtyRepository
                    .findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                    .filter(InstructorSpecialty::isCanTeachGroup)
                    .toList();
            if (specialties.isEmpty()) {
                continue;
            }
            List<Long> artIds = specialties.stream().map(s -> s.getMartialArt().getId()).toList();
            String summary = specialties.stream()
                    .map(s -> s.getMartialArt().getName())
                    .collect(Collectors.joining(", "));
            result.add(new InstructorOptionDto(
                    ip.getId(),
                    ip.getInstructorCode(),
                    ip.getUser().getFullName(),
                    artIds,
                    summary
            ));
        }
        return result;
    }

    @Override
    public List<InstructorOptionDto> findEligibleGroupInstructorsByMartialArt(Long martialArtId) {
        return instructorSpecialtyRepository.findByMartialArtIdWithInstructor(martialArtId).stream()
                .filter(InstructorSpecialty::isCanTeachGroup)
                .filter(s -> s.getInstructorProfile().getUser().getStatus() == UserStatus.ACTIVE)
                .map(s -> new InstructorOptionDto(
                        s.getInstructorProfile().getId(),
                        s.getInstructorProfile().getInstructorCode(),
                        s.getInstructorProfile().getUser().getFullName(),
                        List.of(martialArtId),
                        s.getMartialArt().getName()
                ))
                .toList();
    }

    @Override
    public List<PublicClassCardDto> findPublicClasses(Long martialArtId, SkillLevel skillLevel) {
        List<MartialClass> classes = martialArtId != null
                ? martialClassRepository.findByMartialArtIdAndStatusesWithDetails(martialArtId, PUBLIC_VISIBLE_STATUSES)
                : martialClassRepository.findByStatusesWithDetails(PUBLIC_VISIBLE_STATUSES);

        List<MartialClass> filtered = classes.stream()
                .filter(mc -> skillLevel == null || mc.getSkillLevel() == skillLevel)
                .toList();

        return toPublicClassCards(filtered);
    }

    @Override
    public PublicClassTimetableDto getPublicClassTimetable(Long martialArtId, SkillLevel skillLevel) {
        List<PublicClassCardDto> classes = findPublicClasses(martialArtId, skillLevel);

        List<PublicClassTimetableDto.DayHeader> days = new ArrayList<>();
        for (int dow = 1; dow <= 7; dow++) {
            days.add(new PublicClassTimetableDto.DayHeader(
                    dow,
                    DateTimeUtil.dayOfWeekLabel(dow),
                    DateTimeUtil.dayOfWeekShortLabel(dow),
                    dow >= 6
            ));
        }

        record BandSpec(String key, String periodLabel, String timeHint) {
        }
        List<BandSpec> fixedBands = List.of(
                new BandSpec("EARLY_MORNING", "Sáng sớm", "06:00 – 08:00"),
                new BandSpec("MORNING", "Buổi Sáng", "08:00 – 12:00"),
                new BandSpec("AFTERNOON", "Buổi Chiều", "13:30 – 17:30"),
                new BandSpec("EVENING_1", "Tối · Ca 1", "17:30 – 19:30"),
                new BandSpec("EVENING_2", "Tối · Ca 2", "19:30 – 21:30")
        );

        Map<String, Map<Integer, List<PublicClassTimetableDto.SlotItem>>> grid = new LinkedHashMap<>();
        for (BandSpec band : fixedBands) {
            Map<Integer, List<PublicClassTimetableDto.SlotItem>> dayMap = new LinkedHashMap<>();
            for (int dow = 1; dow <= 7; dow++) {
                dayMap.put(dow, new ArrayList<>());
            }
            grid.put(band.key(), dayMap);
        }

        int totalWeeklySessions = 0;
        for (PublicClassCardDto cls : classes) {
            for (ClassScheduleDto sch : cls.schedules()) {
                String bandKey = resolveTimeBandKey(sch.startTime());
                PublicClassTimetableDto.SlotItem item = new PublicClassTimetableDto.SlotItem(
                        cls.id(),
                        cls.classCode(),
                        cls.name(),
                        cls.martialArtId(),
                        cls.martialArtName(),
                        cls.hasBeltSystem(),
                        cls.instructorName(),
                        sch.roomName() != null && !sch.roomName().isBlank() ? sch.roomName() : cls.roomName(),
                        cls.skillLevel(),
                        sch.timeRangeLabel(),
                        cls.availableSlots(),
                        cls.maxStudents()
                );
                grid.get(bandKey).get(sch.dayOfWeek()).add(item);
                totalWeeklySessions++;
            }
        }

        List<PublicClassTimetableDto.TimeBandRow> rows = new ArrayList<>();
        for (BandSpec band : fixedBands) {
            Map<Integer, List<PublicClassTimetableDto.SlotItem>> dayMap = grid.get(band.key());
            dayMap.values().forEach(list -> list.sort(
                    Comparator.comparing(PublicClassTimetableDto.SlotItem::timeRangeLabel)
                            .thenComparing(PublicClassTimetableDto.SlotItem::martialArtName)
                            .thenComparing(PublicClassTimetableDto.SlotItem::className)
            ));
            rows.add(new PublicClassTimetableDto.TimeBandRow(
                    band.key(),
                    band.periodLabel(),
                    band.timeHint(),
                    dayMap
            ));
        }

        return new PublicClassTimetableDto(days, rows, classes.size(), totalWeeklySessions);
    }

    private String resolveTimeBandKey(LocalTime startTime) {
        if (startTime == null) {
            return "EVENING_1";
        }
        if (startTime.isBefore(LocalTime.of(8, 0))) {
            return "EARLY_MORNING";
        }
        if (startTime.isBefore(LocalTime.of(12, 0))) {
            return "MORNING";
        }
        if (startTime.isBefore(LocalTime.of(17, 30))) {
            return "AFTERNOON";
        }
        if (startTime.isBefore(LocalTime.of(19, 30))) {
            return "EVENING_1";
        }
        return "EVENING_2";
    }

    @Override
    public List<PublicClassCardDto> findOpenClassesByMartialArt(Long martialArtId) {
        List<MartialClass> classes = martialClassRepository.findByMartialArtIdAndStatusesWithDetails(
                martialArtId,
                PUBLIC_VISIBLE_STATUSES
        );
        return toPublicClassCards(classes);
    }

    @Override
    public PublicClassDetailDto getPublicClassDetail(Long classId) {
        MartialClass mc = getClassWithDetailsOrThrow(classId);
        if (!PUBLIC_VISIBLE_STATUSES.contains(mc.getStatus()) || !mc.getMartialArt().isActive()) {
            throw new ResourceNotFoundException("Lớp học hiện không mở công khai hoặc không tồn tại.");
        }

        long activeStudents = enrollmentRepository.countByMartialClassIdAndStatus(classId, EnrollmentStatus.ACTIVE);
        long availableSlots = Math.max(0L, mc.getMaxStudents() - activeStudents);

        List<ClassScheduleDto> schedules = classScheduleRepository.findByMartialClassIdWithRoom(classId).stream()
                .map(cs -> toScheduleDto(cs, mc.getRoom()))
                .toList();

        List<ClassSessionDto> upcomingSessions = classSessionRepository
                .findUpcomingByMartialClassId(classId, LocalDate.now(), ClassSessionStatus.SCHEDULED).stream()
                .limit(10)
                .map(cs -> toSessionDto(cs, mc))
                .toList();

        return new PublicClassDetailDto(
                mc.getId(),
                mc.getClassCode(),
                mc.getName(),
                mc.getMartialArt().getId(),
                mc.getMartialArt().getName(),
                mc.getMartialArt().isHasBeltSystem(),
                mc.getInstructorProfile().getId(),
                mc.getInstructorProfile().getUser().getFullName(),
                mc.getInstructorProfile().getYearsOfExperience(),
                mc.getRoom().getName(),
                mc.getRoom().getRoomType().getDisplayName(),
                mc.getSkillLevel(),
                mc.getMinBeltRank() != null ? mc.getMinBeltRank().getName() : null,
                mc.getMinBeltRank() != null ? mc.getMinBeltRank().getColorHex() : null,
                mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getName() : null,
                mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getColorHex() : null,
                activeStudents,
                mc.getMaxStudents(),
                availableSlots,
                mc.getStartDate(),
                mc.getEndDate(),
                mc.getStatus(),
                mc.getDescription(),
                schedules,
                upcomingSessions
        );
    }

    private List<PublicClassCardDto> toPublicClassCards(List<MartialClass> classes) {
        if (classes.isEmpty()) {
            return List.of();
        }
        List<Long> classIds = classes.stream().map(MartialClass::getId).toList();
        Map<Long, Long> activeCounts = loadActiveEnrollmentCounts(classIds);
        Map<Long, List<ClassScheduleDto>> schedulesByClass = loadSchedulesByClass(classes);

        return classes.stream()
                .map(mc -> {
                    long active = activeCounts.getOrDefault(mc.getId(), 0L);
                    long available = Math.max(0L, mc.getMaxStudents() - active);
                    return new PublicClassCardDto(
                            mc.getId(),
                            mc.getClassCode(),
                            mc.getName(),
                            mc.getMartialArt().getId(),
                            mc.getMartialArt().getName(),
                            mc.getMartialArt().isHasBeltSystem(),
                            mc.getInstructorProfile().getId(),
                            mc.getInstructorProfile().getUser().getFullName(),
                            mc.getRoom().getName(),
                            mc.getSkillLevel(),
                            mc.getMinBeltRank() != null ? mc.getMinBeltRank().getName() : null,
                            mc.getMinBeltRank() != null ? mc.getMinBeltRank().getColorHex() : null,
                            mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getName() : null,
                            mc.getMaxBeltRank() != null ? mc.getMaxBeltRank().getColorHex() : null,
                            active,
                            mc.getMaxStudents(),
                            available,
                            mc.getStartDate(),
                            mc.getEndDate(),
                            mc.getStatus(),
                            schedulesByClass.getOrDefault(mc.getId(), List.of())
                    );
                })
                .toList();
    }

    private ResolvedClassReferences validateAndResolveClassForm(MartialClassForm form, Long updatingClassId) {
        MartialArt martialArt = martialArtRepository.findById(form.getMartialArtId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bộ môn võ đã chọn."));
        if (!martialArt.isActive() && updatingClassId == null) {
            throw new BusinessRuleException("MARTIAL_ART_INACTIVE", "Bộ môn võ này hiện đang tạm ngưng hoạt động.");
        }

        if (form.getEndDate() != null && form.getStartDate() != null && form.getStartDate().isAfter(form.getEndDate())) {
            throw new BusinessRuleException("INVALID_DATE_RANGE", "Ngày khai giảng phải nhỏ hơn hoặc bằng ngày kết thúc.");
        }

        InstructorProfile instructor = validateGroupInstructorForMartialArt(form.getInstructorProfileId(), martialArt);
        TrainingRoom room = resolveActiveRoomForClass(form.getRoomId(), form.getMaxStudents());

        BeltRank minBelt = null;
        BeltRank maxBelt = null;

        if (!martialArt.isHasBeltSystem()) {
            if (form.getMinBeltRankId() != null || form.getMaxBeltRankId() != null) {
                throw new BusinessRuleException(
                        "BELT_NOT_APPLICABLE",
                        "Bộ môn " + martialArt.getName() + " không sử dụng hệ thống đai — vui lòng để trống yêu cầu đai và dùng Cấp độ kỹ năng."
                );
            }
        } else {
            if (form.getMinBeltRankId() != null) {
                minBelt = beltRankRepository.findById(form.getMinBeltRankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp đai tối thiểu."));
                if (!minBelt.getMartialArt().getId().equals(martialArt.getId())) {
                    throw new BusinessRuleException("BELT_MISMATCH", "Đai tối thiểu phải thuộc đúng bộ môn " + martialArt.getName() + ".");
                }
            }
            if (form.getMaxBeltRankId() != null) {
                maxBelt = beltRankRepository.findById(form.getMaxBeltRankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cấp đai tối đa."));
                if (!maxBelt.getMartialArt().getId().equals(martialArt.getId())) {
                    throw new BusinessRuleException("BELT_MISMATCH", "Đai tối đa phải thuộc đúng bộ môn " + martialArt.getName() + ".");
                }
            }
            if (minBelt != null && maxBelt != null && minBelt.getLevelOrder() > maxBelt.getLevelOrder()) {
                throw new BusinessRuleException(
                        "BELT_ORDER_INVALID",
                        "Cấp đai tối thiểu không được cao hơn cấp đai tối đa."
                );
            }
        }

        return new ResolvedClassReferences(martialArt, instructor, room, minBelt, maxBelt);
    }

    private InstructorProfile validateGroupInstructorForMartialArt(Long instructorProfileId, MartialArt martialArt) {
        InstructorProfile instructor = instructorProfileRepository.findByIdWithUser(instructorProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Huấn luyện viên đã chọn."));
        if (instructor.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("INSTRUCTOR_INACTIVE", "Tài khoản Huấn luyện viên này hiện không hoạt động.");
        }
        InstructorSpecialty specialty = instructorSpecialtyRepository
                .findByInstructorProfileIdAndMartialArtId(instructorProfileId, martialArt.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "INSTRUCTOR_SPECIALTY_REQUIRED",
                        "Huấn luyện viên " + instructor.getUser().getFullName()
                                + " chưa được khai báo chuyên môn bộ môn " + martialArt.getName() + "."
                ));
        if (!specialty.isCanTeachGroup()) {
            throw new BusinessRuleException(
                    "INSTRUCTOR_NO_GROUP_PERMISSION",
                    "Huấn luyện viên " + instructor.getUser().getFullName()
                            + " không có quyền đứng lớp nhóm cho bộ môn " + martialArt.getName() + "."
            );
        }
        return instructor;
    }

    private TrainingRoom resolveActiveRoomForClass(Long roomId, Integer maxStudents) {
        TrainingRoom room = trainingRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng / sàn tập đã chọn."));
        if (room.getStatus() != RoomStatus.ACTIVE) {
            throw new BusinessRuleException("ROOM_NOT_ACTIVE", "Phòng tập " + room.getName() + " hiện không ở trạng thái hoạt động.");
        }
        if (room.getRoomType() == RoomType.PRIVATE_ZONE) {
            throw new BusinessRuleException(
                    "ROOM_PRIVATE_NOT_ALLOWED",
                    "Phòng " + room.getName() + " là khu kèm riêng 1-1, không thể chọn cho lịch lớp nhóm."
            );
        }
        if (maxStudents != null && maxStudents > room.getMaxCapacity()) {
            throw new BusinessRuleException(
                    "EXCEEDS_ROOM_CAPACITY",
                    "Sĩ số tối đa (" + maxStudents + ") vượt quá sức chứa của phòng " + room.getName()
                            + " (" + room.getMaxCapacity() + " người)."
            );
        }
        return room;
    }

    private MartialClass getClassWithDetailsOrThrow(Long classId) {
        return martialClassRepository.findByIdWithDetails(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học mã #" + classId + "."));
    }

    private Map<Long, Long> loadActiveEnrollmentCounts(Collection<Long> classIds) {
        if (classIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : enrollmentRepository.countByMartialClassIdsAndStatus(classIds, EnrollmentStatus.ACTIVE)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    private Map<Long, List<ClassScheduleDto>> loadSchedulesByClass(List<MartialClass> classes) {
        Map<Long, TrainingRoom> defaultRoomByClass = classes.stream()
                .collect(Collectors.toMap(MartialClass::getId, MartialClass::getRoom));
        List<Long> classIds = classes.stream().map(MartialClass::getId).toList();
        List<ClassSchedule> allSchedules = classScheduleRepository.findByMartialClassIdInWithRoom(classIds);

        Map<Long, List<ClassScheduleDto>> map = new HashMap<>();
        for (ClassSchedule cs : allSchedules) {
            Long cId = cs.getMartialClass().getId();
            TrainingRoom defaultRoom = defaultRoomByClass.get(cId);
            map.computeIfAbsent(cId, k -> new ArrayList<>()).add(toScheduleDto(cs, defaultRoom));
        }
        return map;
    }

    private ClassScheduleDto toScheduleDto(ClassSchedule cs, TrainingRoom defaultRoom) {
        boolean overridden = cs.getRoom() != null && defaultRoom != null
                && !Objects.equals(cs.getRoom().getId(), defaultRoom.getId());
        TrainingRoom effectiveRoom = cs.getRoom() != null ? cs.getRoom() : defaultRoom;
        return new ClassScheduleDto(
                cs.getId(),
                cs.getDayOfWeek(),
                DateTimeUtil.dayOfWeekLabel(cs.getDayOfWeek()),
                DateTimeUtil.dayOfWeekShortLabel(cs.getDayOfWeek()),
                cs.getStartTime(),
                cs.getEndTime(),
                DateTimeUtil.formatTimeRange(cs.getStartTime(), cs.getEndTime()),
                effectiveRoom != null ? effectiveRoom.getId() : null,
                effectiveRoom != null ? effectiveRoom.getName() : "",
                overridden
        );
    }

    private ClassSessionDto toSessionDto(ClassSession session, MartialClass martialClass) {
        boolean isSubstitute = !Objects.equals(
                session.getInstructorProfile().getId(),
                martialClass.getInstructorProfile().getId()
        );
        return new ClassSessionDto(
                session.getId(),
                martialClass.getId(),
                martialClass.getClassCode(),
                martialClass.getName(),
                martialClass.getMartialArt().getId(),
                martialClass.getMartialArt().getName(),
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

    private List<MartialClassStatus> resolveAllowedNextStatuses(MartialClassStatus current, long activeStudents) {
        return switch (current) {
            case DRAFT -> List.of(MartialClassStatus.OPEN, MartialClassStatus.CANCELLED);
            case OPEN -> activeStudents == 0
                    ? List.of(MartialClassStatus.IN_PROGRESS, MartialClassStatus.CANCELLED)
                    : List.of(MartialClassStatus.IN_PROGRESS);
            case IN_PROGRESS -> List.of(MartialClassStatus.COMPLETED);
            case COMPLETED, CANCELLED -> List.of();
        };
    }

    private void assertNoCrossClassWeeklyConflict(
            Long currentClassId,
            InstructorProfile instructor,
            TrainingRoom targetRoom,
            LocalDate startDate,
            LocalDate endDate,
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime endTime
    ) {
        List<ClassSchedule> otherSchedules = classScheduleRepository
                .findByMartialClassStatusInWithDetails(ACTIVE_SCHEDULE_CLASS_STATUSES);
        for (ClassSchedule other : otherSchedules) {
            MartialClass otherClass = other.getMartialClass();
            if (otherClass.getId().equals(currentClassId)) {
                continue;
            }
            if (!other.getDayOfWeek().equals(dayOfWeek)
                    || !timesOverlap(startTime, endTime, other.getStartTime(), other.getEndTime())
                    || !dateRangesOverlap(startDate, endDate, otherClass.getStartDate(), otherClass.getEndDate())) {
                continue;
            }

            TrainingRoom otherRoom = other.getRoom() != null ? other.getRoom() : otherClass.getRoom();
            if (otherRoom.getId().equals(targetRoom.getId())) {
                throw new ScheduleConflictException(String.format(
                        "Phòng tập %s đã có lịch cố định của lớp %s vào %s khung giờ %s.",
                        targetRoom.getName(),
                        otherClass.getName(),
                        DateTimeUtil.dayOfWeekLabel(dayOfWeek),
                        DateTimeUtil.formatTimeRange(other.getStartTime(), other.getEndTime())
                ));
            }
            if (otherClass.getInstructorProfile().getId().equals(instructor.getId())) {
                throw new ScheduleConflictException(String.format(
                        "Huấn luyện viên %s đã có lịch cố định dạy lớp %s vào %s khung giờ %s.",
                        instructor.getUser().getFullName(),
                        otherClass.getName(),
                        DateTimeUtil.dayOfWeekLabel(dayOfWeek),
                        DateTimeUtil.formatTimeRange(other.getStartTime(), other.getEndTime())
                ));
            }
        }
    }

    private boolean dateRangesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        if (start1 == null || start2 == null) {
            return true;
        }
        if (end1 != null && end1.isBefore(start2)) {
            return false;
        }
        if (end2 != null && end2.isBefore(start1)) {
            return false;
        }
        return true;
    }

    private boolean timesOverlap(LocalTime s1, LocalTime e1, LocalTime s2, LocalTime e2) {
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    private String normalizeCode(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record ResolvedClassReferences(
            MartialArt martialArt,
            InstructorProfile instructor,
            TrainingRoom room,
            BeltRank minBeltRank,
            BeltRank maxBeltRank
    ) {
    }
}
