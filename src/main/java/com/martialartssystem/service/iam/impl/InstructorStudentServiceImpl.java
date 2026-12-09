package com.martialartssystem.service.iam.impl;

import com.martialartssystem.dto.iam.InstructorClassOptionDto;
import com.martialartssystem.dto.iam.InstructorStudentDetailDto;
import com.martialartssystem.dto.iam.InstructorStudentHealthForm;
import com.martialartssystem.dto.iam.InstructorStudentSummaryDto;
import com.martialartssystem.dto.iam.UserBeltSummaryDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.training.Attendance;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.iam.InstructorStudentService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class InstructorStudentServiceImpl implements InstructorStudentService {

    private static final Set<EnrollmentStatus> MANAGED_ENROLLMENT_STATUSES =
            EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED);

    private static final Set<PrivateSessionStatus> MANAGED_PRIVATE_STATUSES =
            EnumSet.of(PrivateSessionStatus.CONFIRMED, PrivateSessionStatus.COMPLETED);

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal BMI_UNDERWEIGHT = new BigDecimal("18.5");
    private static final BigDecimal BMI_NORMAL_UPPER = new BigDecimal("23.0");
    private static final BigDecimal BMI_OVERWEIGHT_UPPER = new BigDecimal("25.0");
    private static final int MAX_RECENT_NOTES = 10;

    private final InstructorProfileRepository instructorProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MartialClassRepository martialClassRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClassSessionRepository classSessionRepository;
    private final UserBeltRepository userBeltRepository;

    public InstructorStudentServiceImpl(
            InstructorProfileRepository instructorProfileRepository,
            StudentProfileRepository studentProfileRepository,
            MartialClassRepository martialClassRepository,
            EnrollmentRepository enrollmentRepository,
            PrivateSessionRepository privateSessionRepository,
            AttendanceRepository attendanceRepository,
            ClassSessionRepository classSessionRepository,
            UserBeltRepository userBeltRepository
    ) {
        this.instructorProfileRepository = instructorProfileRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.martialClassRepository = martialClassRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.attendanceRepository = attendanceRepository;
        this.classSessionRepository = classSessionRepository;
        this.userBeltRepository = userBeltRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorClassOptionDto> findInstructorClasses(Long instructorUserId) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        return martialClassRepository.findByInstructorProfileIdWithMartialArt(instructor.getId()).stream()
                .map(mc -> new InstructorClassOptionDto(
                        mc.getId(),
                        mc.getClassCode(),
                        mc.getName(),
                        mc.getMartialArt().getName()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorStudentSummaryDto> findManagedStudents(
            Long instructorUserId,
            Long classId,
            String keyword
    ) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        String normalized = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";

        Map<Long, ManagedStudentBucket> buckets = collectManagedStudentBuckets(instructor.getId(), classId);

        return buckets.values().stream()
                .filter(bucket -> bucket.studentProfile().getUser().getStatus() == UserStatus.ACTIVE)
                .filter(bucket -> matchesKeyword(bucket.studentProfile(), normalized))
                .sorted(Comparator.comparing(
                        b -> b.studentProfile().getUser().getFullName(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorStudentDetailDto getStudentDetailForInstructor(Long instructorUserId, Long studentProfileId) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        StudentProfile studentProfile = requireManagedStudent(instructor.getId(), studentProfileId);
        User studentUser = studentProfile.getUser();

        Set<String> trainingLabels = new LinkedHashSet<>();
        for (Enrollment enr : enrollmentRepository.findManagedByInstructorWithStudent(
                instructor.getId(), MANAGED_ENROLLMENT_STATUSES)) {
            if (enr.getStudentProfile().getId().equals(studentProfileId)) {
                trainingLabels.add(buildEnrollmentLabel(enr));
            }
        }

        List<InstructorStudentDetailDto.RecentSessionNoteDto> recentNotes = new ArrayList<>();
        long attendedCount = 0L;
        long absentCount = 0L;

        for (Attendance att : attendanceRepository.findByStudentProfileIdWithSession(studentProfileId)) {
            if (!att.getClassSession().getMartialClass().getInstructorProfile().getId().equals(instructor.getId())
                    && !att.getClassSession().getInstructorProfile().getId().equals(instructor.getId())) {
                continue;
            }
            if (att.getStatus() == AttendanceStatus.PRESENT || att.getStatus() == AttendanceStatus.LATE) {
                attendedCount++;
            } else if (att.getStatus() == AttendanceStatus.ABSENT_EXCUSED
                    || att.getStatus() == AttendanceStatus.ABSENT_UNEXCUSED) {
                absentCount++;
            }
            if (att.getInstructorNote() != null && !att.getInstructorNote().isBlank()) {
                recentNotes.add(new InstructorStudentDetailDto.RecentSessionNoteDto(
                        att.getClassSession().getSessionDate(),
                        att.getClassSession().getMartialClass().getName(),
                        att.getStatus().getDisplayName(),
                        att.getInstructorNote()
                ));
            }
        }

        for (PrivateSession ps : privateSessionRepository.findByInstructorProfileIdWithDetails(instructor.getId())) {
            if (!ps.getStudentProfile().getId().equals(studentProfileId)) {
                continue;
            }
            if (MANAGED_PRIVATE_STATUSES.contains(ps.getStatus())) {
                trainingLabels.add("Kèm riêng 1-1 · " + ps.getMartialArt().getName());
            }
            if (ps.getStatus() == PrivateSessionStatus.COMPLETED) {
                attendedCount++;
            } else if (ps.getStatus() == PrivateSessionStatus.NO_SHOW) {
                absentCount++;
            }
            if (ps.getInstructorFeedback() != null && !ps.getInstructorFeedback().isBlank()) {
                recentNotes.add(new InstructorStudentDetailDto.RecentSessionNoteDto(
                        ps.getSessionDate(),
                        "Kèm 1-1 · " + ps.getMartialArt().getName(),
                        ps.getStatus().getDisplayName(),
                        ps.getInstructorFeedback()
                ));
            }
        }

        List<InstructorStudentDetailDto.RecentSessionNoteDto> sortedNotes = recentNotes.stream()
                .sorted(Comparator.comparing(InstructorStudentDetailDto.RecentSessionNoteDto::sessionDate).reversed())
                .limit(MAX_RECENT_NOTES)
                .toList();

        BigDecimal bmi = calculateBmi(studentProfile.getHeightCm(), studentProfile.getWeightKg());

        return new InstructorStudentDetailDto(
                studentProfile.getId(),
                studentProfile.getStudentCode(),
                studentUser.getFullName(),
                studentUser.getEmail(),
                studentUser.getPhone(),
                studentUser.getDateOfBirth(),
                studentUser.getGender(),
                studentProfile.getJoinedDate(),
                studentProfile.getGuardianName(),
                studentProfile.getGuardianPhone(),
                studentProfile.getHeightCm(),
                studentProfile.getWeightKg(),
                bmi,
                classifyBmi(bmi),
                studentProfile.getMedicalNotes(),
                List.copyOf(trainingLabels),
                loadCurrentBelts(studentUser.getId()),
                attendedCount,
                absentCount,
                sortedNotes
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorStudentHealthForm buildHealthForm(Long instructorUserId, Long studentProfileId) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        StudentProfile studentProfile = requireManagedStudent(instructor.getId(), studentProfileId);
        return new InstructorStudentHealthForm(
                studentProfile.getHeightCm(),
                studentProfile.getWeightKg(),
                studentProfile.getMedicalNotes()
        );
    }

    @Override
    @Transactional
    public void updateStudentHealthMetrics(
            Long instructorUserId,
            Long studentProfileId,
            InstructorStudentHealthForm form
    ) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        StudentProfile studentProfile = requireManagedStudent(instructor.getId(), studentProfileId);

        // Chỉ cập nhật đúng 3 chỉ số thể trạng & sức khỏe (ADR-006)
        studentProfile.setHeightCm(form.getHeightCm());
        studentProfile.setWeightKg(form.getWeightKg());
        studentProfile.setMedicalNotes(blankToNull(form.getMedicalNotes()));
        studentProfileRepository.save(studentProfile);
    }

    private InstructorProfile requireInstructorProfile(Long instructorUserId) {
        return instructorProfileRepository.findByUserId(instructorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Huấn luyện viên."));
    }

    private StudentProfile requireManagedStudent(Long instructorProfileId, Long studentProfileId) {
        StudentProfile studentProfile = studentProfileRepository.findByIdWithUser(studentProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Hồ sơ Học viên", studentProfileId));
        if (studentProfile.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new AccessDeniedException(
                    "Tài khoản học viên này đã bị khoá và được loại khỏi danh sách lớp do bạn phụ trách.");
        }

        boolean inManagedEnrollment = enrollmentRepository.existsManagedByInstructor(
                instructorProfileId, studentProfileId, MANAGED_ENROLLMENT_STATUSES);
        boolean inManagedPrivate = !inManagedEnrollment
                && privateSessionRepository.existsByInstructorProfileIdAndStudentProfileIdAndStatusIn(
                        instructorProfileId, studentProfileId, MANAGED_PRIVATE_STATUSES);
        boolean inSubstituteSession = !inManagedEnrollment && !inManagedPrivate
                && classSessionRepository.existsManagedStudentViaSession(
                        instructorProfileId,
                        studentProfileId,
                        MANAGED_ENROLLMENT_STATUSES,
                        ClassSessionStatus.CANCELLED
                );

        if (!inManagedEnrollment && !inManagedPrivate && !inSubstituteSession) {
            throw new AccessDeniedException(
                    "Bạn chỉ được phép xem và cập nhật thể trạng cho học viên thuộc lớp, buổi dạy thay hoặc lịch kèm 1-1 do mình phụ trách.");
        }
        return studentProfile;
    }

    private Map<Long, ManagedStudentBucket> collectManagedStudentBuckets(Long instructorProfileId, Long classIdFilter) {
        Map<Long, ManagedStudentBucket> buckets = new LinkedHashMap<>();

        for (Enrollment enr : enrollmentRepository.findManagedByInstructorWithStudent(
                instructorProfileId, MANAGED_ENROLLMENT_STATUSES)) {
            if (classIdFilter != null) {
                if (enr.getMartialClass() == null || !enr.getMartialClass().getId().equals(classIdFilter)) {
                    continue;
                }
            }
            StudentProfile sp = enr.getStudentProfile();
            ManagedStudentBucket bucket = buckets.computeIfAbsent(
                    sp.getId(), id -> new ManagedStudentBucket(sp, new LinkedHashSet<>()));
            bucket.trainingLabels().add(buildEnrollmentLabel(enr));
        }

        if (classIdFilter == null) {
            for (PrivateSession ps : privateSessionRepository.findByInstructorProfileIdWithDetails(instructorProfileId)) {
                if (!MANAGED_PRIVATE_STATUSES.contains(ps.getStatus())) {
                    continue;
                }
                StudentProfile sp = ps.getStudentProfile();
                ManagedStudentBucket bucket = buckets.computeIfAbsent(
                        sp.getId(), id -> new ManagedStudentBucket(sp, new LinkedHashSet<>()));
                bucket.trainingLabels().add("Kèm riêng 1-1 · " + ps.getMartialArt().getName());
            }
        }

        return buckets;
    }

    private InstructorStudentSummaryDto toSummaryDto(ManagedStudentBucket bucket) {
        StudentProfile sp = bucket.studentProfile();
        User u = sp.getUser();
        BigDecimal bmi = calculateBmi(sp.getHeightCm(), sp.getWeightKg());
        boolean hasMedicalAlert = sp.getMedicalNotes() != null && !sp.getMedicalNotes().isBlank();
        return new InstructorStudentSummaryDto(
                sp.getId(),
                sp.getStudentCode(),
                u.getFullName(),
                u.getPhone(),
                List.copyOf(bucket.trainingLabels()),
                loadCurrentBelts(u.getId()),
                sp.getHeightCm(),
                sp.getWeightKg(),
                bmi,
                classifyBmi(bmi),
                sp.getMedicalNotes(),
                hasMedicalAlert
        );
    }

    private List<UserBeltSummaryDto> loadCurrentBelts(Long userId) {
        return userBeltRepository.findCurrentBeltsByUserId(userId).stream()
                .map(ub -> new UserBeltSummaryDto(
                        ub.getBeltRank().getMartialArt().getName(),
                        ub.getBeltRank().getName(),
                        ub.getBeltRank().getColorHex(),
                        ub.getAchievedDate(),
                        ub.getCertificateCode(),
                        ub.isCurrent()
                ))
                .toList();
    }

    private String buildEnrollmentLabel(Enrollment enrollment) {
        if (enrollment.getMartialClass() != null) {
            return enrollment.getMartialClass().getName();
        }
        return "Gói Kèm riêng 1-1";
    }

    private BigDecimal calculateBmi(BigDecimal heightCm, BigDecimal weightKg) {
        if (heightCm == null || weightKg == null
                || heightCm.compareTo(BigDecimal.ZERO) <= 0
                || weightKg.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal heightM = heightCm.divide(HUNDRED, 4, RoundingMode.HALF_UP);
        BigDecimal denominator = heightM.multiply(heightM);
        if (denominator.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return weightKg.divide(denominator, 1, RoundingMode.HALF_UP);
    }

    private String classifyBmi(BigDecimal bmi) {
        if (bmi == null) {
            return null;
        }
        if (bmi.compareTo(BMI_UNDERWEIGHT) < 0) {
            return "Thiếu cân";
        }
        if (bmi.compareTo(BMI_NORMAL_UPPER) < 0) {
            return "Cân đối";
        }
        if (bmi.compareTo(BMI_OVERWEIGHT_UPPER) < 0) {
            return "Hơi thừa cân";
        }
        return "Cần điều chỉnh thể trạng";
    }

    private boolean matchesKeyword(StudentProfile sp, String normalized) {
        if (normalized.isEmpty()) {
            return true;
        }
        User u = sp.getUser();
        return containsIgnoreCase(sp.getStudentCode(), normalized)
                || containsIgnoreCase(u.getFullName(), normalized)
                || containsIgnoreCase(u.getPhone(), normalized);
    }

    private boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private record ManagedStudentBucket(
            StudentProfile studentProfile,
            Set<String> trainingLabels
    ) {
    }
}
