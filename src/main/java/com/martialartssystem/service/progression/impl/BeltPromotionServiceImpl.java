package com.martialartssystem.service.progression.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.iam.UserBeltSummaryDto;
import com.martialartssystem.dto.progression.BeltPromotionDto;
import com.martialartssystem.dto.progression.BeltPromotionGradeForm;
import com.martialartssystem.dto.progression.InstructorPromotionsViewDto;
import com.martialartssystem.dto.progression.PromotionCandidateDto;
import com.martialartssystem.dto.progression.PromotionSessionOptionDto;
import com.martialartssystem.dto.progression.StudentBeltsViewDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.service.progression.BeltPromotionService;
import com.martialartssystem.util.CodeGeneratorUtil;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class BeltPromotionServiceImpl implements BeltPromotionService {

    private static final Set<AttendanceStatus> COUNTED_ATTENDANCE_STATUSES =
            EnumSet.of(AttendanceStatus.PRESENT, AttendanceStatus.LATE);
    private static final Set<BeltPromotionStatus> OPEN_PROMOTION_STATUSES =
            EnumSet.of(BeltPromotionStatus.NOMINATED, BeltPromotionStatus.SCHEDULED, BeltPromotionStatus.PENDING_APPROVAL);
    private static final Set<EnrollmentStatus> DIRECT_TEACHING_ENROLLMENT_STATUSES =
            EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED);
    private static final Set<PrivateSessionStatus> DIRECT_TEACHING_PRIVATE_STATUSES =
            EnumSet.of(PrivateSessionStatus.CONFIRMED, PrivateSessionStatus.COMPLETED);

    private final BeltPromotionRepository beltPromotionRepository;
    private final UserBeltRepository userBeltRepository;
    private final BeltRankRepository beltRankRepository;
    private final MartialArtRepository martialArtRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClassSessionRepository classSessionRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;

    public BeltPromotionServiceImpl(
            BeltPromotionRepository beltPromotionRepository,
            UserBeltRepository userBeltRepository,
            BeltRankRepository beltRankRepository,
            MartialArtRepository martialArtRepository,
            StudentProfileRepository studentProfileRepository,
            InstructorProfileRepository instructorProfileRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            AttendanceRepository attendanceRepository,
            ClassSessionRepository classSessionRepository,
            PrivateSessionRepository privateSessionRepository,
            EnrollmentRepository enrollmentRepository,
            InvoiceRepository invoiceRepository,
            UserRepository userRepository
    ) {
        this.beltPromotionRepository = beltPromotionRepository;
        this.userBeltRepository = userBeltRepository;
        this.beltRankRepository = beltRankRepository;
        this.martialArtRepository = martialArtRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.attendanceRepository = attendanceRepository;
        this.classSessionRepository = classSessionRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public InstructorPromotionsViewDto getInstructorPromotionsView(Long instructorUserId) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);

        List<MartialArt> beltMartialArts = instructorSpecialtyRepository
                .findByInstructorProfileIdWithMartialArt(instructor.getId())
                .stream()
                .map(InstructorSpecialty::getMartialArt)
                .filter(ma -> ma.isActive() && ma.isHasBeltSystem())
                .toList();

        Map<Long, Map<Long, StudentProfile>> taughtStudentsByArt = collectDirectlyTaughtStudentsByMartialArt(instructor.getId());
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<PromotionCandidateDto> candidates = new ArrayList<>();
        for (MartialArt art : beltMartialArts) {
            Map<Long, StudentProfile> taughtStudents = taughtStudentsByArt.get(art.getId());
            if (taughtStudents == null || taughtStudents.isEmpty()) {
                continue;
            }
            List<BeltRank> ranks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
            if (ranks.size() < 2) {
                continue;
            }
            for (StudentProfile sp : taughtStudents.values()) {
                if (sp.getUser().getStatus() != UserStatus.ACTIVE) {
                    continue;
                }
                Optional<UserBelt> currentBeltOpt = userBeltRepository
                        .findCurrentByUserIdAndMartialArtId(sp.getUser().getId(), art.getId());
                if (currentBeltOpt.isEmpty()) {
                    continue;
                }
                UserBelt currentBelt = currentBeltOpt.get();
                BeltRank nextBelt = findNextBeltRank(ranks, currentBelt.getBeltRank().getLevelOrder()).orElse(null);
                if (nextBelt == null) {
                    continue;
                }

                EligibilityEvaluation eval = evaluateEligibility(sp, art, currentBelt, nextBelt, today, now);
                candidates.add(new PromotionCandidateDto(
                        sp.getId(),
                        sp.getStudentCode(),
                        sp.getUser().getFullName(),
                        art.getId(),
                        art.getName(),
                        currentBelt.getBeltRank().getId(),
                        currentBelt.getBeltRank().getName(),
                        currentBelt.getBeltRank().getColorHex(),
                        currentBelt.getAchievedDate(),
                        nextBelt.getId(),
                        nextBelt.getName(),
                        nextBelt.getColorHex(),
                        eval.attendedSessions(),
                        nextBelt.getMinSessionsRequired(),
                        eval.monthsElapsed(),
                        nextBelt.getMinMonthsRequired(),
                        eval.hasOverdueInvoice(),
                        eval.hasOpenPromotion(),
                        eval.eligible(),
                        eval.note()
                ));
            }
        }
        candidates.sort(Comparator.comparing(PromotionCandidateDto::eligible).reversed()
                .thenComparing(PromotionCandidateDto::hasOpenPromotion)
                .thenComparing(PromotionCandidateDto::martialArtName)
                .thenComparing(PromotionCandidateDto::studentName));

        List<BeltPromotionDto> promotions = beltPromotionRepository
                .findByNominatedByInstructorIdWithDetails(instructor.getId())
                .stream()
                .map(this::toDto)
                .toList();

        List<PromotionSessionOptionDto> availableSessions = loadSelectableSessions(instructor.getId(), today);

        return new InstructorPromotionsViewDto(candidates, promotions, availableSessions);
    }

    @Override
    @Transactional
    public Long nominateStudent(Long instructorUserId, Long studentProfileId, Long martialArtId, boolean isAdmin) {
        InstructorProfile instructor = requireInstructorProfile(instructorUserId);
        StudentProfile student = studentProfileRepository.findByIdWithUser(studentProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên mã #" + studentProfileId + "."));
        MartialArt martialArt = martialArtRepository.findById(martialArtId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bộ môn võ mã #" + martialArtId + "."));

        // Kiểm tra bộ môn & tài khoản học viên còn đang hoạt động
        if (!martialArt.isActive()) {
            throw new BusinessRuleException(
                    "MARTIAL_ART_INACTIVE",
                    "Bộ môn " + martialArt.getName() + " hiện đã ngừng hoạt động."
            );
        }
        if (student.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "STUDENT_INACTIVE",
                    "Tài khoản học viên hiện không hoạt động nên không thể đề xuất lên đai."
            );
        }

        // Edge Case #5 & ADR-010: Môn không có thang đai (Boxing, MMA, Sanda...) bị chặn lên đai
        if (!martialArt.isHasBeltSystem()) {
            throw new BusinessRuleException(
                    "NO_BELT_SYSTEM",
                    "Bộ môn " + martialArt.getName() + " không sử dụng hệ thống đai."
            );
        }

        // BR-003: Kiểm tra chuyên môn HLV và quyền trực tiếp giảng dạy học viên ở bộ môn này
        if (!isAdmin && !instructorSpecialtyRepository
                .existsByInstructorProfileIdAndMartialArtId(instructor.getId(), martialArt.getId())) {
            throw new BusinessRuleException(
                    "INSTRUCTOR_SPECIALTY_MISMATCH",
                    "Bạn không có chuyên môn bộ môn " + martialArt.getName() + " để đề xuất lên đai."
            );
        }
        if (!isAdmin && !isDirectlyTeachingStudentInMartialArt(instructor.getId(), student.getId(), martialArt.getId())) {
            throw new AccessDeniedException(
                    "Chỉ Huấn luyện viên trực tiếp giảng dạy học viên (lớp nhóm hoặc kèm 1-1) ở bộ môn "
                            + martialArt.getName() + " mới được phép đề xuất lên đai."
            );
        }

        // Edge Case #7: Chặn tạo trùng đề xuất đang mở cho cùng bộ môn
        if (beltPromotionRepository.existsOpenPromotionForStudentAndMartialArt(
                student.getId(), martialArt.getId(), OPEN_PROMOTION_STATUSES)) {
            throw new BusinessRuleException(
                    "OPEN_PROMOTION_EXISTS",
                    "Học viên đã có một hồ sơ lên đai đang mở cho bộ môn " + martialArt.getName() + "."
            );
        }

        UserBelt currentBelt = userBeltRepository
                .findCurrentByUserIdAndMartialArtId(student.getUser().getId(), martialArt.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "MISSING_CURRENT_BELT",
                        "Học viên chưa có cấp đai hiện tại cho bộ môn " + martialArt.getName() + "."
                ));

        List<BeltRank> ranks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(martialArt.getId());
        BeltRank targetBelt = findNextBeltRank(ranks, currentBelt.getBeltRank().getLevelOrder())
                .orElseThrow(() -> new BusinessRuleException(
                        "MAX_BELT_REACHED",
                        "Học viên đã đạt cấp đai cao nhất hiện có của bộ môn " + martialArt.getName() + "."
                ));

        // BR-009: Xác minh đủ số buổi (tính theo martial_art_id từ achieved_date), đủ số tháng & không nợ quá hạn
        EligibilityEvaluation eval = evaluateEligibility(
                student, martialArt, currentBelt, targetBelt, LocalDate.now(), LocalDateTime.now());
        if (!eval.eligible()) {
            throw new BusinessRuleException("NOT_ELIGIBLE_FOR_PROMOTION", eval.note());
        }

        BeltPromotion promotion = new BeltPromotion(student, currentBelt.getBeltRank(), targetBelt, instructor);
        promotion.setStatus(BeltPromotionStatus.NOMINATED);
        return beltPromotionRepository.save(promotion).getId();
    }

    @Override
    @Transactional
    public void schedulePromotion(
            Long instructorUserId,
            Long promotionId,
            Long classSessionId,
            Long privateSessionId,
            boolean isAdmin
    ) {
        BeltPromotion promotion = getPromotionForInstructorAction(promotionId, instructorUserId, isAdmin);
        if (promotion.getStatus() != BeltPromotionStatus.NOMINATED
                && promotion.getStatus() != BeltPromotionStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "PROMOTION_NOT_SCHEDULABLE",
                    "Chỉ có thể chọn buổi kiểm tra cho hồ sơ đang ở trạng thái Đề xuất hoặc Đã hẹn."
            );
        }

        // BR-014 XOR: Bắt buộc đúng 1 trong 2 cột class_session_id hoặc private_session_id khác NULL
        boolean hasClass = classSessionId != null;
        boolean hasPrivate = privateSessionId != null;
        if (hasClass == hasPrivate) {
            throw new BusinessRuleException(
                    "INVALID_SESSION_XOR",
                    "Vui lòng chọn đúng 1 buổi tập (hoặc buổi lớp nhóm, hoặc buổi kèm 1-1) để kiểm tra cuối giờ."
            );
        }

        Long targetArtId = promotion.getTargetBeltRank().getMartialArt().getId();

        if (hasClass) {
            ClassSession cs = classSessionRepository.findByIdWithDetails(classSessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi lớp nhóm mã #" + classSessionId + "."));
            if (cs.getStatus() == ClassSessionStatus.CANCELLED) {
                throw new BusinessRuleException("SESSION_CANCELLED", "Không thể gắn kiểm tra lên đai vào buổi học đã hủy.");
            }
            if (!cs.getMartialClass().getMartialArt().getId().equals(targetArtId)) {
                throw new BusinessRuleException("SESSION_ART_MISMATCH", "Buổi học được chọn không cùng bộ môn lên đai.");
            }
            if (!isAdmin && !cs.getInstructorProfile().getUser().getId().equals(instructorUserId)) {
                throw new AccessDeniedException("Bạn chỉ được gắn kiểm tra vào buổi học do mình phụ trách.");
            }
            boolean enrolledInClass = enrollmentRepository.existsByStudentProfileIdAndMartialClassIdAndStatusIn(
                    promotion.getStudentProfile().getId(),
                    cs.getMartialClass().getId(),
                    EnumSet.of(EnrollmentStatus.ACTIVE)
            );
            if (!enrolledInClass) {
                throw new BusinessRuleException(
                        "STUDENT_NOT_IN_CLASS",
                        "Học viên không có ghi danh Đang học tại lớp " + cs.getMartialClass().getName()
                                + ", không thể gắn kiểm tra lên đai vào buổi này."
                );
            }
            if (!isAdmin) {
                LocalDateTime gradingDeadline = LocalDateTime.of(cs.getSessionDate(), cs.getEndTime())
                        .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
                if (LocalDateTime.now().isAfter(gradingDeadline)) {
                    throw new BusinessRuleException(
                            "ATTENDANCE_WINDOW_CLOSED",
                            "Buổi học đã quá hạn chấm kiểm tra " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                                    + " giờ sau khi kết thúc; vui lòng chọn buổi tập khác."
                    );
                }
            }
            promotion.setClassSession(cs);
            promotion.setPrivateSession(null);
        } else {
            PrivateSession ps = privateSessionRepository.findByIdWithDetails(privateSessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm 1-1 mã #" + privateSessionId + "."));
            if (ps.getStatus() != PrivateSessionStatus.CONFIRMED && ps.getStatus() != PrivateSessionStatus.COMPLETED) {
                throw new BusinessRuleException(
                        "PRIVATE_SESSION_INVALID",
                        "Buổi kèm riêng 1-1 phải ở trạng thái Đã xác nhận hoặc Đã hoàn thành."
                );
            }
            if (!ps.getMartialArt().getId().equals(targetArtId)) {
                throw new BusinessRuleException("SESSION_ART_MISMATCH", "Buổi kèm 1-1 không cùng bộ môn lên đai.");
            }
            if (!ps.getStudentProfile().getId().equals(promotion.getStudentProfile().getId())) {
                throw new BusinessRuleException("SESSION_STUDENT_MISMATCH", "Buổi kèm 1-1 không thuộc học viên này.");
            }
            if (!isAdmin && !ps.getInstructorProfile().getUser().getId().equals(instructorUserId)) {
                throw new AccessDeniedException("Bạn chỉ được gắn kiểm tra vào buổi 1-1 do mình phụ trách.");
            }
            if (!isAdmin) {
                LocalDateTime gradingDeadline = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime())
                        .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
                if (LocalDateTime.now().isAfter(gradingDeadline)) {
                    throw new BusinessRuleException(
                            "ATTENDANCE_WINDOW_CLOSED",
                            "Buổi kèm riêng 1-1 đã quá hạn chấm kiểm tra " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                                    + " giờ sau khi kết thúc; vui lòng chọn buổi tập khác."
                    );
                }
            }
            promotion.setPrivateSession(ps);
            promotion.setClassSession(null);
        }

        promotion.setStatus(BeltPromotionStatus.SCHEDULED);
        beltPromotionRepository.save(promotion);
    }

    @Override
    @Transactional
    public BeltPromotionStatus gradePromotion(
            Long instructorUserId,
            Long promotionId,
            BeltPromotionGradeForm form,
            boolean isAdmin
    ) {
        return gradePromotion(instructorUserId, promotionId, form, isAdmin, LocalDateTime.now());
    }

    @Override
    @Transactional
    public BeltPromotionStatus gradePromotion(
            Long instructorUserId,
            Long promotionId,
            BeltPromotionGradeForm form,
            boolean isAdmin,
            LocalDateTime now
    ) {
        LocalDateTime effectiveNow = now != null ? now : LocalDateTime.now();
        BeltPromotion promotion = getPromotionForInstructorAction(promotionId, instructorUserId, isAdmin);
        if (promotion.getStatus() != BeltPromotionStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "PROMOTION_NOT_SCHEDULED",
                    "Chỉ có thể chấm điểm cho hồ sơ đã được hẹn buổi kiểm tra cuối giờ."
            );
        }

        validateExamSessionReadyForGrading(promotion, effectiveNow, isAdmin);

        validateScore(form.getTechniqueScore(), "Điểm kỹ thuật");
        validateScore(form.getSparringScore(), "Điểm đối kháng");
        validateScore(form.getTheoryScore(), "Điểm lý thuyết");

        promotion.setTechniqueScore(form.getTechniqueScore().setScale(2, RoundingMode.HALF_UP));
        promotion.setSparringScore(form.getSparringScore().setScale(2, RoundingMode.HALF_UP));
        promotion.setTheoryScore(form.getTheoryScore().setScale(2, RoundingMode.HALF_UP));
        promotion.setExaminerComment(trimToNull(form.getExaminerComment()));

        BigDecimal avg = computeAverageScore(
                promotion.getTechniqueScore(),
                promotion.getSparringScore(),
                promotion.getTheoryScore()
        );
        boolean passed = avg != null
                && avg.compareTo(AppConstants.PROMOTION_PASSING_AVG_SCORE) >= 0
                && promotion.getTechniqueScore().compareTo(AppConstants.PROMOTION_MIN_COMPONENT_PASS_SCORE) >= 0
                && promotion.getSparringScore().compareTo(AppConstants.PROMOTION_MIN_COMPONENT_PASS_SCORE) >= 0
                && promotion.getTheoryScore().compareTo(AppConstants.PROMOTION_MIN_COMPONENT_PASS_SCORE) >= 0;

        // BR-010: Thầy chấm đạt -> PENDING_APPROVAL chờ Admin duyệt (Thầy không tự cấp đai)
        BeltPromotionStatus nextStatus = passed ? BeltPromotionStatus.PENDING_APPROVAL : BeltPromotionStatus.FAILED;
        promotion.setStatus(nextStatus);
        beltPromotionRepository.save(promotion);
        return nextStatus;
    }

    @Override
    @Transactional
    public void cancelPromotion(Long instructorUserId, Long promotionId, boolean isAdmin) {
        BeltPromotion promotion = getPromotionForInstructorAction(promotionId, instructorUserId, isAdmin);
        if (promotion.getStatus() != BeltPromotionStatus.NOMINATED
                && promotion.getStatus() != BeltPromotionStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "PROMOTION_CANNOT_CANCEL",
                    "Chỉ được hủy đề xuất đang ở trạng thái Đề xuất hoặc Đã hẹn buổi kiểm tra."
            );
        }
        promotion.setStatus(BeltPromotionStatus.CANCELLED);
        beltPromotionRepository.save(promotion);
    }

    @Override
    public List<BeltPromotionDto> findAllForAdmin(BeltPromotionStatus status) {
        return beltPromotionRepository.findAllWithDetails().stream()
                .filter(bp -> status == null || bp.getStatus() == status)
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public String approvePromotion(Long adminUserId, Long promotionId, String adminNote) {
        beltPromotionRepository.findByIdForUpdate(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ lên đai mã #" + promotionId + "."));
        BeltPromotion promotion = beltPromotionRepository.findByIdWithDetails(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ lên đai mã #" + promotionId + "."));

        if (promotion.getStatus() != BeltPromotionStatus.PENDING_APPROVAL) {
            throw new BusinessRuleException(
                    "PROMOTION_NOT_PENDING_APPROVAL",
                    "Chỉ có thể phê duyệt hồ sơ đang ở trạng thái Chờ Quản trị viên duyệt."
            );
        }

        MartialArt martialArt = promotion.getTargetBeltRank().getMartialArt();
        if (!martialArt.isHasBeltSystem()) {
            throw new BusinessRuleException(
                    "NO_BELT_SYSTEM",
                    "Bộ môn " + martialArt.getName() + " không sử dụng hệ thống đai."
            );
        }

        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản Quản trị viên."));
        User studentUser = promotion.getStudentProfile().getUser();
        // BR-010: Khóa bi quan dòng User để bảo toàn duy nhất 1 đai is_current = true mỗi bộ môn
        userRepository.findByIdForUpdate(studentUser.getId());

        // Xác minh cấp đai hiện tại của học viên vẫn khớp với hồ sơ đề xuất (tránh duyệt hồ sơ cũ sau khi sửa đai thủ công)
        UserBelt currentBelt = userBeltRepository
                .findCurrentByUserIdAndMartialArtId(studentUser.getId(), martialArt.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "CURRENT_BELT_MISSING",
                        "Học viên hiện không có bản ghi cấp đai đang hiệu lực cho bộ môn " + martialArt.getName() + "."
                ));
        if (!currentBelt.getBeltRank().getId().equals(promotion.getCurrentBeltRank().getId())) {
            throw new BusinessRuleException(
                    "CURRENT_BELT_CHANGED",
                    "Cấp đai hiện tại của học viên (" + currentBelt.getBeltRank().getName()
                            + ") đã thay đổi so với lúc lập hồ sơ (" + promotion.getCurrentBeltRank().getName()
                            + "). Vui lòng từ chối hồ sơ cũ này."
            );
        }

        // BR-010: Cập nhật nguyên tử trong 1 @Transactional — hạ cờ is_current của đai cũ cùng bộ môn
        List<UserBelt> allUserBelts = userBeltRepository.findByUserIdWithBeltRankAndMartialArt(studentUser.getId());
        for (UserBelt existing : allUserBelts) {
            if (existing.isCurrent() && existing.getBeltRank().getMartialArt().getId().equals(martialArt.getId())) {
                existing.setCurrent(false);
                userBeltRepository.save(existing);
            }
        }

        String certificateCode = generateUniqueCertificateCode(martialArt.getCode());
        UserBelt newBelt = new UserBelt(studentUser, promotion.getTargetBeltRank(), LocalDate.now(), true);
        newBelt.setBeltPromotion(promotion);
        newBelt.setCertificateCode(certificateCode);
        newBelt.setNotes("Thăng đai chính thức sau kiểm tra cuối buổi tập (Hồ sơ #" + promotion.getId() + ").");
        userBeltRepository.save(newBelt);

        promotion.setStatus(BeltPromotionStatus.APPROVED);
        promotion.setApprovedByAdmin(adminUser);
        promotion.setApprovedAt(LocalDateTime.now());
        promotion.setAdminNote(trimToNull(adminNote));
        beltPromotionRepository.save(promotion);

        return certificateCode;
    }

    @Override
    @Transactional
    public void rejectPromotion(Long adminUserId, Long promotionId, String adminNote) {
        beltPromotionRepository.findByIdForUpdate(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ lên đai mã #" + promotionId + "."));
        BeltPromotion promotion = beltPromotionRepository.findByIdWithDetails(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ lên đai mã #" + promotionId + "."));

        if (promotion.getStatus() != BeltPromotionStatus.PENDING_APPROVAL) {
            throw new BusinessRuleException(
                    "PROMOTION_NOT_PENDING_APPROVAL",
                    "Chỉ có thể từ chối hồ sơ đang ở trạng thái Chờ Quản trị viên duyệt."
            );
        }

        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản Quản trị viên."));

        promotion.setStatus(BeltPromotionStatus.REJECTED);
        promotion.setApprovedByAdmin(adminUser);
        promotion.setApprovedAt(LocalDateTime.now());
        String cleanNote = trimToNull(adminNote);
        promotion.setAdminNote(cleanNote != null ? cleanNote : "Quản trị viên không phê duyệt hồ sơ lên đai");
        beltPromotionRepository.save(promotion);
    }

    @Override
    public StudentBeltsViewDto getStudentBeltsView(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserIdWithUser(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Học viên."));

        List<UserBelt> allBelts = userBeltRepository.findByUserIdWithBeltRankAndMartialArt(studentUserId);
        LocalDate today = LocalDate.now();

        List<StudentBeltsViewDto.BeltProgressItemDto> progressItems = new ArrayList<>();
        for (UserBelt ub : allBelts) {
            if (!ub.isCurrent()) {
                continue;
            }
            MartialArt art = ub.getBeltRank().getMartialArt();
            List<BeltRank> ranks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId());
            BeltRank nextBelt = findNextBeltRank(ranks, ub.getBeltRank().getLevelOrder()).orElse(null);

            long attended = countTotalAttendedSessions(student.getId(), art.getId(), ub.getAchievedDate());
            long months = Math.max(0, ChronoUnit.MONTHS.between(ub.getAchievedDate(), today));

            progressItems.add(new StudentBeltsViewDto.BeltProgressItemDto(
                    art.getId(),
                    art.getName(),
                    ub.getBeltRank().getName(),
                    ub.getBeltRank().getColorHex(),
                    ub.getBeltRank().getLevelOrder(),
                    ub.getAchievedDate(),
                    ub.getCertificateCode(),
                    nextBelt != null ? nextBelt.getName() : null,
                    nextBelt != null ? nextBelt.getColorHex() : null,
                    attended,
                    nextBelt != null ? nextBelt.getMinSessionsRequired() : 0,
                    months,
                    nextBelt != null ? nextBelt.getMinMonthsRequired() : 0
            ));
        }

        List<UserBeltSummaryDto> history = allBelts.stream()
                .map(ub -> new UserBeltSummaryDto(
                        ub.getBeltRank().getMartialArt().getName(),
                        ub.getBeltRank().getName(),
                        ub.getBeltRank().getColorHex(),
                        ub.getAchievedDate(),
                        ub.getCertificateCode(),
                        ub.isCurrent()
                ))
                .toList();

        List<BeltPromotionDto> promotions = beltPromotionRepository
                .findByStudentProfileIdWithDetails(student.getId())
                .stream()
                .map(this::toDto)
                .toList();

        return new StudentBeltsViewDto(progressItems, history, promotions);
    }

    private EligibilityEvaluation evaluateEligibility(
            StudentProfile student,
            MartialArt art,
            UserBelt currentBelt,
            BeltRank nextBelt,
            LocalDate today,
            LocalDateTime now
    ) {
        long attendedSessions = countTotalAttendedSessions(student.getId(), art.getId(), currentBelt.getAchievedDate());
        long monthsElapsed = Math.max(0, ChronoUnit.MONTHS.between(currentBelt.getAchievedDate(), today));
        boolean hasOverdueInvoice = invoiceRepository.existsByStudentProfileIdAndStatusAndDueDateBefore(
                student.getId(), InvoiceStatus.UNPAID, now);
        boolean hasOpenPromotion = beltPromotionRepository.existsOpenPromotionForStudentAndMartialArt(
                student.getId(), art.getId(), OPEN_PROMOTION_STATUSES);

        List<String> reasons = new ArrayList<>();
        if (attendedSessions < nextBelt.getMinSessionsRequired()) {
            reasons.add("cần đủ " + nextBelt.getMinSessionsRequired() + " buổi (hiện " + attendedSessions + ")");
        }
        if (monthsElapsed < nextBelt.getMinMonthsRequired()) {
            reasons.add("cần đủ " + nextBelt.getMinMonthsRequired() + " tháng (hiện " + monthsElapsed + ")");
        }
        if (hasOverdueInvoice) {
            reasons.add("có hóa đơn quá hạn chưa thanh toán");
        }

        boolean eligible = reasons.isEmpty();
        String note;
        if (eligible && hasOpenPromotion) {
            note = "Đủ điều kiện — đã có hồ sơ lên " + nextBelt.getName() + " đang xử lý.";
        } else if (eligible) {
            note = "Đủ điều kiện để đề xuất lên " + nextBelt.getName() + ".";
        } else {
            note = "Chưa đủ điều kiện: " + String.join("; ", reasons) + ".";
        }

        return new EligibilityEvaluation(attendedSessions, monthsElapsed, hasOverdueInvoice, hasOpenPromotion, eligible, note);
    }

    private long countTotalAttendedSessions(Long studentProfileId, Long martialArtId, LocalDate sinceDate) {
        // Edge Case #3: Đếm theo martialArtId nên học viên chuyển lớp cùng bộ môn vẫn bảo toàn trọn vẹn số buổi tích lũy!
        long groupSessions = attendanceRepository.countAttendedSessionsSince(
                studentProfileId, martialArtId, COUNTED_ATTENDANCE_STATUSES, sinceDate);
        long privateSessions = privateSessionRepository.countCompletedPrivateSessionsSince(
                studentProfileId, martialArtId, PrivateSessionStatus.COMPLETED, sinceDate);
        return groupSessions + privateSessions;
    }

    private Optional<BeltRank> findNextBeltRank(List<BeltRank> orderedRanks, int currentLevelOrder) {
        return orderedRanks.stream()
                .filter(r -> r.getLevelOrder() == currentLevelOrder + 1)
                .findFirst();
    }

    private List<PromotionSessionOptionDto> loadSelectableSessions(Long instructorProfileId, LocalDate today) {
        List<PromotionSessionOptionDto> options = new ArrayList<>();
        LocalDate fromDate = today.minusDays(2);
        LocalDateTime now = LocalDateTime.now();

        for (ClassSession cs : classSessionRepository.findByInstructorProfileIdFromDateWithDetails(instructorProfileId, fromDate)) {
            if (cs.getStatus() == ClassSessionStatus.CANCELLED) {
                continue;
            }
            LocalDateTime deadline = LocalDateTime.of(cs.getSessionDate(), cs.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            if (now.isAfter(deadline)) {
                continue;
            }
            String label = "[Lớp nhóm] " + cs.getMartialClass().getName()
                    + " (" + cs.getMartialClass().getMartialArt().getName() + ") — "
                    + DateTimeUtil.formatDate(cs.getSessionDate()) + " "
                    + DateTimeUtil.formatTimeRange(cs.getStartTime(), cs.getEndTime());
            options.add(new PromotionSessionOptionDto(
                    "CLASS:" + cs.getId(),
                    cs.getId(),
                    false,
                    cs.getMartialClass().getMartialArt().getId(),
                    null,
                    label
            ));
        }

        for (PrivateSession ps : privateSessionRepository.findByInstructorProfileIdWithDetails(instructorProfileId)) {
            if ((ps.getStatus() != PrivateSessionStatus.CONFIRMED && ps.getStatus() != PrivateSessionStatus.COMPLETED)
                    || ps.getSessionDate().isBefore(fromDate)) {
                continue;
            }
            LocalDateTime deadline = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            if (now.isAfter(deadline)) {
                continue;
            }
            String label = "[Kèm 1-1] HV " + ps.getStudentProfile().getUser().getFullName()
                    + " (" + ps.getMartialArt().getName() + ") — "
                    + DateTimeUtil.formatDate(ps.getSessionDate()) + " "
                    + DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime());
            options.add(new PromotionSessionOptionDto(
                    "PRIVATE:" + ps.getId(),
                    ps.getId(),
                    true,
                    ps.getMartialArt().getId(),
                    ps.getStudentProfile().getId(),
                    label
            ));
        }

        return options;
    }

    private boolean isDirectlyTeachingStudentInMartialArt(
            Long instructorProfileId,
            Long studentProfileId,
            Long martialArtId
    ) {
        if (enrollmentRepository.existsDirectGroupTeachingForMartialArt(
                instructorProfileId, studentProfileId, martialArtId, DIRECT_TEACHING_ENROLLMENT_STATUSES)) {
            return true;
        }
        return privateSessionRepository.existsByInstructorProfileIdAndStudentProfileIdAndMartialArtIdAndStatusIn(
                instructorProfileId, studentProfileId, martialArtId, DIRECT_TEACHING_PRIVATE_STATUSES);
    }

    private Map<Long, Map<Long, StudentProfile>> collectDirectlyTaughtStudentsByMartialArt(Long instructorProfileId) {
        Map<Long, Map<Long, StudentProfile>> result = new HashMap<>();

        for (Enrollment enr : enrollmentRepository.findManagedByInstructorWithStudent(
                instructorProfileId, DIRECT_TEACHING_ENROLLMENT_STATUSES)) {
            if (enr.getMartialClass() == null
                    || !enr.getMartialClass().getInstructorProfile().getId().equals(instructorProfileId)) {
                continue;
            }
            Long artId = enr.getMartialClass().getMartialArt().getId();
            StudentProfile sp = enr.getStudentProfile();
            result.computeIfAbsent(artId, k -> new LinkedHashMap<>()).put(sp.getId(), sp);
        }

        for (PrivateSession ps : privateSessionRepository.findByInstructorProfileIdWithDetails(instructorProfileId)) {
            if (!DIRECT_TEACHING_PRIVATE_STATUSES.contains(ps.getStatus())) {
                continue;
            }
            Long artId = ps.getMartialArt().getId();
            StudentProfile sp = ps.getStudentProfile();
            result.computeIfAbsent(artId, k -> new LinkedHashMap<>()).put(sp.getId(), sp);
        }

        return result;
    }

    private InstructorProfile requireInstructorProfile(Long userId) {
        return instructorProfileRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Huấn luyện viên."));
    }

    private BeltPromotion getPromotionForInstructorAction(Long promotionId, Long actorUserId, boolean isAdmin) {
        BeltPromotion promotion = beltPromotionRepository.findByIdWithDetails(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ lên đai mã #" + promotionId + "."));
        if (!isAdmin && !promotion.getNominatedByInstructor().getUser().getId().equals(actorUserId)) {
            throw new AccessDeniedException("Bạn chỉ được thao tác trên hồ sơ lên đai do mình đề xuất.");
        }
        return promotion;
    }

    private void validateScore(BigDecimal score, String label) {
        if (score == null
                || score.compareTo(AppConstants.PROMOTION_MIN_SCORE) < 0
                || score.compareTo(AppConstants.PROMOTION_MAX_SCORE) > 0) {
            throw new BusinessRuleException(
                    "INVALID_PROMOTION_SCORE",
                    label + " phải nằm trong khoảng từ 0.00 đến 10.00."
            );
        }
    }

    private BigDecimal computeAverageScore(BigDecimal tech, BigDecimal sparring, BigDecimal theory) {
        if (tech == null || sparring == null || theory == null) {
            return null;
        }
        return tech.add(sparring).add(theory)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }

    private String generateUniqueCertificateCode(String martialArtCode) {
        String code = CodeGeneratorUtil.generateCertificateCode(martialArtCode);
        while (userBeltRepository.existsByCertificateCode(code)) {
            code = CodeGeneratorUtil.generateCertificateCode(martialArtCode);
        }
        return code;
    }

    private void validateExamSessionReadyForGrading(BeltPromotion promotion, LocalDateTime now, boolean isAdmin) {
        if (promotion.getClassSession() != null) {
            ClassSession cs = promotion.getClassSession();
            if (cs.getStatus() == ClassSessionStatus.CANCELLED) {
                throw new BusinessRuleException(
                        "EXAM_SESSION_CANCELLED",
                        "Buổi học gắn kiểm tra lên đai đã bị hủy; không thể chấm điểm."
                );
            }
            LocalDateTime start = LocalDateTime.of(cs.getSessionDate(), cs.getStartTime());
            if (now.isBefore(start)) {
                throw new BusinessRuleException(
                        "EXAM_SESSION_NOT_STARTED",
                        "Chưa đến giờ buổi kiểm tra lên đai (" + DateTimeUtil.formatDate(cs.getSessionDate())
                                + " " + cs.getStartTime() + ") — chưa thể chấm điểm."
                );
            }
            LocalDateTime deadline = LocalDateTime.of(cs.getSessionDate(), cs.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            if (!isAdmin && now.isAfter(deadline)) {
                throw new BusinessRuleException(
                        "ATTENDANCE_WINDOW_CLOSED",
                        "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                                + " giờ sau khi kết thúc buổi kiểm tra — không thể chấm điểm."
                );
            }
            return;
        }
        if (promotion.getPrivateSession() != null) {
            PrivateSession ps = promotion.getPrivateSession();
            if (ps.getStatus() != PrivateSessionStatus.CONFIRMED && ps.getStatus() != PrivateSessionStatus.COMPLETED) {
                throw new BusinessRuleException(
                        "EXAM_SESSION_INVALID",
                        "Buổi kèm 1-1 gắn kiểm tra lên đai không còn hiệu lực để chấm điểm."
                );
            }
            LocalDateTime start = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
            if (now.isBefore(start)) {
                throw new BusinessRuleException(
                        "EXAM_SESSION_NOT_STARTED",
                        "Chưa đến giờ buổi kiểm tra lên đai (" + DateTimeUtil.formatDate(ps.getSessionDate())
                                + " " + ps.getStartTime() + ") — chưa thể chấm điểm."
                );
            }
            LocalDateTime deadline = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            if (!isAdmin && now.isAfter(deadline)) {
                throw new BusinessRuleException(
                        "ATTENDANCE_WINDOW_CLOSED",
                        "Đã quá thời hạn " + AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS
                                + " giờ sau khi kết thúc buổi kiểm tra 1-1 — không thể chấm điểm."
                );
            }
            return;
        }
        throw new BusinessRuleException("MISSING_EXAM_SESSION", "Hồ sơ lên đai chưa được gắn buổi tập kiểm tra cuối giờ.");
    }

    private BeltPromotionDto toDto(BeltPromotion bp) {
        LocalDateTime now = LocalDateTime.now();
        String sessionSummary = null;
        boolean gradeAllowed = false;
        if (bp.getClassSession() != null) {
            ClassSession cs = bp.getClassSession();
            sessionSummary = "Cuối buổi lớp " + cs.getMartialClass().getName()
                    + " (" + DateTimeUtil.formatDate(cs.getSessionDate())
                    + " " + DateTimeUtil.formatTimeRange(cs.getStartTime(), cs.getEndTime()) + ")";
            LocalDateTime start = LocalDateTime.of(cs.getSessionDate(), cs.getStartTime());
            LocalDateTime deadline = LocalDateTime.of(cs.getSessionDate(), cs.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            gradeAllowed = bp.getStatus() == BeltPromotionStatus.SCHEDULED
                    && cs.getStatus() != ClassSessionStatus.CANCELLED
                    && !now.isBefore(start)
                    && !now.isAfter(deadline);
        } else if (bp.getPrivateSession() != null) {
            PrivateSession ps = bp.getPrivateSession();
            sessionSummary = "Cuối buổi kèm 1-1 (" + DateTimeUtil.formatDate(ps.getSessionDate())
                    + " " + DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime()) + ")";
            LocalDateTime start = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
            LocalDateTime deadline = LocalDateTime.of(ps.getSessionDate(), ps.getEndTime())
                    .plusHours(AppConstants.ATTENDANCE_EDIT_WINDOW_HOURS);
            gradeAllowed = bp.getStatus() == BeltPromotionStatus.SCHEDULED
                    && (ps.getStatus() == PrivateSessionStatus.CONFIRMED || ps.getStatus() == PrivateSessionStatus.COMPLETED)
                    && !now.isBefore(start)
                    && !now.isAfter(deadline);
        }

        return new BeltPromotionDto(
                bp.getId(),
                bp.getStudentProfile().getId(),
                bp.getStudentProfile().getStudentCode(),
                bp.getStudentProfile().getUser().getFullName(),
                bp.getTargetBeltRank().getMartialArt().getId(),
                bp.getTargetBeltRank().getMartialArt().getName(),
                bp.getCurrentBeltRank().getId(),
                bp.getCurrentBeltRank().getName(),
                bp.getCurrentBeltRank().getColorHex(),
                bp.getTargetBeltRank().getId(),
                bp.getTargetBeltRank().getName(),
                bp.getTargetBeltRank().getColorHex(),
                bp.getClassSession() != null ? bp.getClassSession().getId() : null,
                bp.getPrivateSession() != null ? bp.getPrivateSession().getId() : null,
                sessionSummary,
                gradeAllowed,
                bp.getNominatedByInstructor().getId(),
                bp.getNominatedByInstructor().getUser().getFullName(),
                bp.getStatus(),
                bp.getTechniqueScore(),
                bp.getSparringScore(),
                bp.getTheoryScore(),
                computeAverageScore(bp.getTechniqueScore(), bp.getSparringScore(), bp.getTheoryScore()),
                bp.getExaminerComment(),
                bp.getApprovedByAdmin() != null ? bp.getApprovedByAdmin().getFullName() : null,
                bp.getApprovedAt(),
                bp.getAdminNote(),
                bp.getCreatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record EligibilityEvaluation(
            long attendedSessions,
            long monthsElapsed,
            boolean hasOverdueInvoice,
            boolean hasOpenPromotion,
            boolean eligible,
            String note
    ) {
    }
}
