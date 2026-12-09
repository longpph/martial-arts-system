package com.martialartssystem.service.finance.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.finance.ClassTransferDto;
import com.martialartssystem.dto.finance.ClassTransferForm;
import com.martialartssystem.dto.finance.EnrollmentSummaryDto;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PauseEnrollmentForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
import com.martialartssystem.dto.finance.StudentOptionDto;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.ClassTransfer;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.ClassTransferRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.finance.EnrollmentService;
import com.martialartssystem.service.finance.InvoiceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Set<MartialClassStatus> ENROLLABLE_CLASS_STATUSES =
            EnumSet.of(MartialClassStatus.OPEN, MartialClassStatus.IN_PROGRESS);
    private static final Set<EnrollmentStatus> DUPLICATE_BLOCK_STATUSES =
            EnumSet.of(EnrollmentStatus.PENDING_PAYMENT, EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED);
    private static final int DEFAULT_PRIVATE_PACKAGE_VALID_DAYS = 90;

    private final EnrollmentRepository enrollmentRepository;
    private final ClassTransferRepository classTransferRepository;
    private final MartialClassRepository martialClassRepository;
    private final TuitionPackageRepository tuitionPackageRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final BeltRankRepository beltRankRepository;
    private final BeltPromotionRepository beltPromotionRepository;
    private final UserBeltRepository userBeltRepository;
    private final UserRepository userRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public EnrollmentServiceImpl(
            EnrollmentRepository enrollmentRepository,
            ClassTransferRepository classTransferRepository,
            MartialClassRepository martialClassRepository,
            TuitionPackageRepository tuitionPackageRepository,
            StudentProfileRepository studentProfileRepository,
            InstructorProfileRepository instructorProfileRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            BeltRankRepository beltRankRepository,
            BeltPromotionRepository beltPromotionRepository,
            UserBeltRepository userBeltRepository,
            UserRepository userRepository,
            InvoiceRepository invoiceRepository,
            InvoiceService invoiceService
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.classTransferRepository = classTransferRepository;
        this.martialClassRepository = martialClassRepository;
        this.tuitionPackageRepository = tuitionPackageRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.beltRankRepository = beltRankRepository;
        this.beltPromotionRepository = beltPromotionRepository;
        this.userBeltRepository = userBeltRepository;
        this.userRepository = userRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
    }

    @Override
    @Transactional
    public Long enrollGroupClass(GroupEnrollmentForm form, Long actorUserId, boolean staffOperation) {
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng thực hiện thao tác."));
        StudentProfile student = resolveTargetStudent(form.getStudentProfileId(), actorUserId, staffOperation);

        // BR-013: Khóa bi quan dòng martial_classes chống vượt sĩ số khi nhiều người ghi danh đồng thời
        MartialClass lockedClass = martialClassRepository.findByIdForUpdate(form.getMartialClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học đã chọn."));
        MartialClass targetClass = martialClassRepository.findByIdWithDetails(lockedClass.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết lớp học đã chọn."));

        validateClassAcceptsStudent(targetClass, student);

        if (enrollmentRepository.existsByStudentProfileIdAndMartialClassIdAndStatusIn(
                student.getId(), targetClass.getId(), DUPLICATE_BLOCK_STATUSES)) {
            throw new BusinessRuleException(
                    "ALREADY_ENROLLED",
                    "Học viên đã có ghi danh đang chờ thanh toán, đang học hoặc đang bảo lưu tại lớp này."
            );
        }

        TuitionPackage pkg = tuitionPackageRepository.findById(form.getTuitionPackageId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói học phí đã chọn."));
        if (!pkg.isActive()) {
            throw new BusinessRuleException("PACKAGE_INACTIVE", "Gói học phí này hiện không còn mở bán.");
        }
        if (pkg.getPackageType() != PackageType.GROUP_MONTHLY && pkg.getPackageType() != PackageType.GROUP_COURSE) {
            throw new BusinessRuleException("PACKAGE_TYPE_MISMATCH", "Ghi danh lớp cố định chỉ áp dụng cho gói lớp nhóm.");
        }
        if (pkg.getDurationDays() == null || pkg.getDurationDays() <= 0) {
            throw new BusinessRuleException("INVALID_PACKAGE_DURATION", "Gói lớp nhóm phải có thời hạn sử dụng hợp lệ.");
        }
        if (pkg.getMartialArt() != null
                && !pkg.getMartialArt().getId().equals(targetClass.getMartialArt().getId())) {
            throw new BusinessRuleException(
                    "PACKAGE_MARTIAL_ART_MISMATCH",
                    "Gói học '" + pkg.getName() + "' chỉ áp dụng cho bộ môn " + pkg.getMartialArt().getName() + "."
            );
        }

        LocalDate startDate = form.getStartDate() != null ? form.getStartDate() : LocalDate.now();
        if (startDate.isBefore(targetClass.getStartDate())) {
            startDate = targetClass.getStartDate();
        }
        LocalDate endDate = startDate.plusDays(pkg.getDurationDays());

        Enrollment enrollment = new Enrollment(student, pkg, startDate, endDate, actor);
        enrollment.setMartialClass(targetClass);
        enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
        enrollment = enrollmentRepository.save(enrollment);

        // ADR-006: Học viên tự ghi danh không được tự truyền giảm giá
        BigDecimal discount = staffOperation ? form.getDiscountAmount() : BigDecimal.ZERO;
        Invoice invoice = invoiceService.createForEnrollment(enrollment, discount, actor, form.getNotes());
        return invoice.getId();
    }

    @Override
    @Transactional
    public Long enrollPrivatePackage(PrivatePackageEnrollmentForm form, Long actorUserId, boolean staffOperation) {
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng thực hiện thao tác."));
        StudentProfile student = resolveTargetStudent(form.getStudentProfileId(), actorUserId, staffOperation);

        TuitionPackage pkg = tuitionPackageRepository.findById(form.getTuitionPackageId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói kèm riêng 1-1 đã chọn."));
        if (!pkg.isActive()) {
            throw new BusinessRuleException("PACKAGE_INACTIVE", "Gói học phí này hiện không còn mở bán.");
        }
        if (pkg.getPackageType() != PackageType.PRIVATE_1ON1) {
            throw new BusinessRuleException("PACKAGE_TYPE_MISMATCH", "Vui lòng chọn đúng gói Kèm riêng 1-1.");
        }
        if (pkg.getTotalSessions() == null || pkg.getTotalSessions() <= 0) {
            throw new BusinessRuleException("INVALID_PACKAGE_SESSIONS", "Gói kèm riêng 1-1 phải có số buổi lớn hơn 0.");
        }

        InstructorProfile preferredInstructor = null;
        if (form.getPreferredInstructorId() != null) {
            preferredInstructor = instructorProfileRepository.findByIdWithUser(form.getPreferredInstructorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Huấn luyện viên đã chọn."));
            if (preferredInstructor.getUser().getStatus() != UserStatus.ACTIVE
                    || !preferredInstructor.isAcceptingPrivate()) {
                throw new BusinessRuleException(
                        "INSTRUCTOR_NOT_ACCEPTING_PRIVATE",
                        "Huấn luyện viên này hiện không nhận dạy kèm riêng 1-1."
                );
            }
            if (pkg.getMartialArt() != null) {
                InstructorSpecialty spec = instructorSpecialtyRepository
                        .findByInstructorProfileIdAndMartialArtId(preferredInstructor.getId(), pkg.getMartialArt().getId())
                        .orElseThrow(() -> new BusinessRuleException(
                                "INSTRUCTOR_SPECIALTY_REQUIRED",
                                "Huấn luyện viên chưa có chuyên môn bộ môn " + pkg.getMartialArt().getName() + "."
                        ));
                if (!spec.isCanTeachPrivate()) {
                    throw new BusinessRuleException(
                            "INSTRUCTOR_NO_PRIVATE_PERMISSION",
                            "Huấn luyện viên chưa được cấp quyền dạy kèm 1-1 cho bộ môn này."
                    );
                }
            }
        }

        LocalDate startDate = form.getStartDate() != null ? form.getStartDate() : LocalDate.now();
        int validDays = (pkg.getDurationDays() != null && pkg.getDurationDays() > 0)
                ? pkg.getDurationDays()
                : DEFAULT_PRIVATE_PACKAGE_VALID_DAYS;
        LocalDate endDate = startDate.plusDays(validDays);

        Enrollment enrollment = new Enrollment(student, pkg, startDate, endDate, actor);
        enrollment.setMartialClass(null);
        enrollment.setPreferredInstructor(preferredInstructor);
        // ADR-008 Historical Snapshot: lưu lại tổng số buổi tại thời điểm mua gói
        enrollment.setTotalSessions(pkg.getTotalSessions());
        enrollment.setRemainingSessions(pkg.getTotalSessions());
        enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
        enrollment = enrollmentRepository.save(enrollment);

        BigDecimal discount = staffOperation ? form.getDiscountAmount() : BigDecimal.ZERO;
        Invoice invoice = invoiceService.createForEnrollment(enrollment, discount, actor, form.getNotes());
        return invoice.getId();
    }

    @Override
    @Transactional
    public void pauseEnrollment(Long enrollmentId, PauseEnrollmentForm form) {
        enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));
        Enrollment enrollment = enrollmentRepository.findByIdWithDetails(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));

        if (enrollment.getMartialClass() == null) {
            throw new BusinessRuleException("PAUSE_GROUP_ONLY", "Chức năng bảo lưu chỉ áp dụng cho gói lớp nhóm cố định.");
        }
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException("ENROLLMENT_NOT_ACTIVE", "Chỉ được bảo lưu ghi danh đang ở trạng thái Đang học.");
        }
        LocalDate today = LocalDate.now();
        if (enrollment.getEndDate().isBefore(today)) {
            throw new BusinessRuleException(
                    "ENROLLMENT_EXPIRED",
                    "Gói học đã hết hiệu lực nên không thể thực hiện bảo lưu."
            );
        }
        if (enrollment.getPauseCount() >= AppConstants.MAX_PAUSE_COUNT) {
            throw new BusinessRuleException(
                    "PAUSE_LIMIT_REACHED",
                    "Mỗi gói lớp nhóm chỉ được bảo lưu tối đa " + AppConstants.MAX_PAUSE_COUNT + " lần trong kỳ hạn."
            );
        }
        int days = form.getPauseDays() != null ? form.getPauseDays() : 0;
        if (days < AppConstants.MIN_PAUSE_DAYS || days > AppConstants.MAX_PAUSE_DAYS) {
            throw new BusinessRuleException(
                    "INVALID_PAUSE_DAYS",
                    "Thời gian bảo lưu phải từ " + AppConstants.MIN_PAUSE_DAYS
                            + " đến " + AppConstants.MAX_PAUSE_DAYS + " ngày."
            );
        }

        LocalDate pauseStart = form.getPauseStartDate() != null ? form.getPauseStartDate() : today;
        if (pauseStart.isBefore(today)) {
            throw new BusinessRuleException(
                    "INVALID_PAUSE_START_PAST",
                    "Ngày bắt đầu bảo lưu không được lùi về quá khứ."
            );
        }
        if (pauseStart.isBefore(enrollment.getStartDate())) {
            throw new BusinessRuleException(
                    "INVALID_PAUSE_START_BEFORE_ENROLLMENT",
                    "Ngày bắt đầu bảo lưu không được trước ngày bắt đầu của gói học."
            );
        }
        if (pauseStart.isAfter(enrollment.getEndDate())) {
            throw new BusinessRuleException(
                    "INVALID_PAUSE_START",
                    "Ngày bắt đầu bảo lưu không được sau ngày hết hạn của gói học."
            );
        }
        enrollment.setStatus(EnrollmentStatus.PAUSED);
        enrollment.setPauseStartDate(pauseStart);
        enrollment.setPauseEndDate(pauseStart.plusDays(days));
        enrollment.setPauseCount(enrollment.getPauseCount() + 1);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional
    public void resumeEnrollment(Long enrollmentId, LocalDate resumeDate) {
        enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));
        Enrollment enrollment = enrollmentRepository.findByIdWithDetails(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));

        if (enrollment.getStatus() != EnrollmentStatus.PAUSED) {
            throw new BusinessRuleException("ENROLLMENT_NOT_PAUSED", "Ghi danh hiện không ở trạng thái Đang bảo lưu.");
        }

        // BR-004 & BR-013: Khóa bi quan lớp học, kiểm tra trạng thái & sĩ số trước khi mở lại ACTIVE
        if (enrollment.getMartialClass() != null) {
            MartialClass lockedClass = martialClassRepository.findByIdForUpdate(enrollment.getMartialClass().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học gắn với ghi danh."));
            if (!ENROLLABLE_CLASS_STATUSES.contains(lockedClass.getStatus())) {
                throw new BusinessRuleException(
                        "CLASS_NOT_OPEN",
                        "Lớp " + lockedClass.getName() + " hiện không còn mở hoạt động ("
                                + lockedClass.getStatus().getDisplayName() + "), không thể mở lại bảo lưu."
                );
            }
            long activeCount = enrollmentRepository.countByMartialClassIdAndStatus(
                    lockedClass.getId(), EnrollmentStatus.ACTIVE);
            if (activeCount >= lockedClass.getMaxStudents()) {
                throw new BusinessRuleException(
                        "CLASS_FULL",
                        "Lớp " + lockedClass.getName() + " hiện đã đủ sĩ số tối đa ("
                                + activeCount + "/" + lockedClass.getMaxStudents()
                                + "), không thể mở lại ghi danh bảo lưu."
                );
            }
        }

        LocalDate effectiveResume = resumeDate != null ? resumeDate : LocalDate.now();
        LocalDate pauseStart = enrollment.getPauseStartDate() != null ? enrollment.getPauseStartDate() : effectiveResume;
        LocalDate pauseEnd = enrollment.getPauseEndDate() != null ? enrollment.getPauseEndDate() : effectiveResume;

        long plannedDays = Math.max(0L, ChronoUnit.DAYS.between(pauseStart, pauseEnd));
        long actualDays = ChronoUnit.DAYS.between(pauseStart, effectiveResume);
        long extensionDays = Math.max(0L, Math.min(plannedDays, actualDays));

        enrollment.setEndDate(enrollment.getEndDate().plusDays(extensionDays));
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional
    public void transferClass(Long enrollmentId, ClassTransferForm form, Long actorUserId) {
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng thực hiện chuyển lớp."));

        enrollmentRepository.findByIdForUpdate(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));
        Enrollment enrollment = enrollmentRepository.findByIdWithDetails(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));
        if (enrollment.getMartialClass() == null) {
            throw new BusinessRuleException("TRANSFER_GROUP_ONLY", "Chỉ có thể chuyển lớp cho ghi danh thuộc gói lớp nhóm cố định.");
        }
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException("ENROLLMENT_NOT_ACTIVE", "Chỉ được chuyển lớp khi ghi danh đang ở trạng thái Đang học.");
        }
        if (enrollment.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException(
                    "ENROLLMENT_EXPIRED",
                    "Gói học đã hết hạn sử dụng nên không thể chuyển lớp."
            );
        }

        MartialClass fromClass = enrollment.getMartialClass();
        if (Objects.equals(fromClass.getId(), form.getTargetClassId())) {
            throw new BusinessRuleException("SAME_TARGET_CLASS", "Lớp học đích phải khác lớp hiện tại của học viên.");
        }
        if (enrollmentRepository.existsByStudentProfileIdAndMartialClassIdAndStatusIn(
                enrollment.getStudentProfile().getId(), form.getTargetClassId(), DUPLICATE_BLOCK_STATUSES)) {
            throw new BusinessRuleException(
                    "ALREADY_ENROLLED_IN_TARGET",
                    "Học viên đã có ghi danh đang chờ thanh toán, đang học hoặc bảo lưu tại lớp học đích."
            );
        }

        // BR-013 & BR-006: Khóa bi quan lớp đích chống overbooking trong cùng 1 transaction
        MartialClass lockedTarget = martialClassRepository.findByIdForUpdate(form.getTargetClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học đích."));
        MartialClass targetClass = martialClassRepository.findByIdWithDetails(lockedTarget.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin lớp học đích."));

        TuitionPackage pkg = enrollment.getTuitionPackage();
        if (pkg.getMartialArt() != null
                && !pkg.getMartialArt().getId().equals(targetClass.getMartialArt().getId())) {
            throw new BusinessRuleException(
                    "PACKAGE_MARTIAL_ART_MISMATCH",
                    "Gói học hiện tại chỉ áp dụng cho bộ môn " + pkg.getMartialArt().getName()
                            + ", không thể chuyển sang lớp môn " + targetClass.getMartialArt().getName() + "."
            );
        }

        validateClassAcceptsStudent(targetClass, enrollment.getStudentProfile());

        enrollment.setMartialClass(targetClass);
        enrollmentRepository.save(enrollment);

        // Khởi tạo đai nhập môn nếu chuyển gói đa bộ môn sang lớp môn có hệ thống đai mới
        initializeEntryBeltForTargetArt(enrollment.getStudentProfile().getUser(), targetClass.getMartialArt());

        // Hoàn hồ sơ lên đai SCHEDULED gắn vào buổi học sắp tới của lớp cũ về NOMINATED
        List<BeltPromotion> stalePromotions = beltPromotionRepository.findScheduledOnClassFromDate(
                enrollment.getStudentProfile().getId(),
                fromClass.getId(),
                BeltPromotionStatus.SCHEDULED,
                LocalDate.now()
        );
        for (BeltPromotion promotion : stalePromotions) {
            promotion.setClassSession(null);
            promotion.setStatus(BeltPromotionStatus.NOMINATED);
        }
        if (!stalePromotions.isEmpty()) {
            beltPromotionRepository.saveAll(stalePromotions);
        }

        // ADR-013: Bắt buộc lưu vết chuyển lớp vào class_transfers trong cùng transaction
        ClassTransfer transferLog = new ClassTransfer(
                enrollment,
                fromClass,
                targetClass,
                trimToNull(form.getReason()),
                actor
        );
        classTransferRepository.save(transferLog);
    }

    @Override
    public List<EnrollmentSummaryDto> findAllForStaff(EnrollmentStatus status) {
        List<Enrollment> filtered = enrollmentRepository.findAllWithDetails().stream()
                .filter(e -> status == null || e.getStatus() == status)
                .toList();
        return toSummaryDtos(filtered);
    }

    @Override
    public EnrollmentSummaryDto getSummaryForStaff(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findByIdWithDetails(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh mã #" + enrollmentId + "."));
        Long invoiceId = invoiceRepository.findByEnrollmentId(enrollment.getId()).map(Invoice::getId).orElse(null);
        return toSummaryDto(enrollment, invoiceId);
    }

    @Override
    public List<EnrollmentSummaryDto> findByStudentUserId(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên của tài khoản hiện tại."));
        return toSummaryDtos(enrollmentRepository.findByStudentProfileIdWithDetails(student.getId()));
    }

    @Override
    public List<ClassTransferDto> findTransfersByEnrollmentId(Long enrollmentId) {
        return classTransferRepository.findByEnrollmentIdWithDetails(enrollmentId).stream()
                .map(this::toTransferDto)
                .toList();
    }

    @Override
    public List<ClassTransferDto> findTransfersByStudentUserId(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên của tài khoản hiện tại."));
        return classTransferRepository.findByStudentProfileIdWithDetails(student.getId()).stream()
                .map(this::toTransferDto)
                .toList();
    }

    @Override
    public List<StudentOptionDto> findActiveStudents() {
        return studentProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE).stream()
                .map(sp -> new StudentOptionDto(
                        sp.getId(),
                        sp.getStudentCode(),
                        sp.getUser().getFullName(),
                        sp.getUser().getEmail()
                ))
                .toList();
    }

    private StudentProfile resolveTargetStudent(Long requestedStudentProfileId, Long actorUserId, boolean staffOperation) {
        if (staffOperation) {
            if (requestedStudentProfileId == null) {
                throw new BusinessRuleException("STUDENT_REQUIRED", "Vui lòng chọn học viên cần ghi danh.");
            }
            StudentProfile student = studentProfileRepository.findByIdWithUser(requestedStudentProfileId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên đã chọn."));
            if (student.getUser().getStatus() != UserStatus.ACTIVE) {
                throw new BusinessRuleException("STUDENT_INACTIVE", "Tài khoản học viên hiện không hoạt động.");
            }
            return student;
        }
        return studentProfileRepository.findByUserIdWithUser(actorUserId)
                .orElseThrow(() -> new BusinessRuleException(
                        "STUDENT_PROFILE_NOT_FOUND",
                        "Tài khoản hiện tại chưa có hồ sơ Học viên."
                ));
    }

    private void validateClassAcceptsStudent(MartialClass targetClass, StudentProfile student) {
        if (!targetClass.getMartialArt().isActive()) {
            throw new BusinessRuleException(
                    "MARTIAL_ART_INACTIVE",
                    "Bộ môn " + targetClass.getMartialArt().getName() + " hiện đã ngừng hoạt động."
            );
        }
        if (!ENROLLABLE_CLASS_STATUSES.contains(targetClass.getStatus())) {
            throw new BusinessRuleException(
                    "CLASS_NOT_OPEN",
                    "Lớp " + targetClass.getName() + " hiện không mở nhận học viên ("
                            + targetClass.getStatus().getDisplayName() + ")."
            );
        }
        if (targetClass.getEndDate() != null && targetClass.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException(
                    "CLASS_ALREADY_ENDED",
                    "Lớp " + targetClass.getName() + " đã qua ngày kết thúc khóa học."
            );
        }

        // BR-004: Đếm sĩ số ACTIVE thực tế theo chuẩn 3NF
        long activeCount = enrollmentRepository.countByMartialClassIdAndStatus(
                targetClass.getId(), EnrollmentStatus.ACTIVE);
        if (activeCount >= targetClass.getMaxStudents()) {
            throw new BusinessRuleException(
                    "CLASS_FULL",
                    "Lớp " + targetClass.getName() + " đã đủ sĩ số tối đa ("
                            + activeCount + "/" + targetClass.getMaxStudents() + ")."
            );
        }

        // BR-004: Kiểm tra điều kiện đai cho môn có hệ thống đai (chưa học môn đó xem như level_order = 1)
        MartialArt martialArt = targetClass.getMartialArt();
        if (martialArt.isHasBeltSystem()
                && (targetClass.getMinBeltRank() != null || targetClass.getMaxBeltRank() != null)) {
            int studentBeltLevel = userBeltRepository
                    .findCurrentByUserIdAndMartialArtId(student.getUser().getId(), martialArt.getId())
                    .map(UserBelt::getBeltRank)
                    .map(br -> br.getLevelOrder())
                    .orElse(1);

            if (targetClass.getMinBeltRank() != null
                    && studentBeltLevel < targetClass.getMinBeltRank().getLevelOrder()) {
                throw new BusinessRuleException(
                        "BELT_TOO_LOW",
                        "Lớp " + targetClass.getName() + " yêu cầu tối thiểu " + targetClass.getMinBeltRank().getName()
                                + " (cấp " + targetClass.getMinBeltRank().getLevelOrder() + ")."
                );
            }
            if (targetClass.getMaxBeltRank() != null
                    && studentBeltLevel > targetClass.getMaxBeltRank().getLevelOrder()) {
                throw new BusinessRuleException(
                        "BELT_TOO_HIGH",
                        "Lớp " + targetClass.getName() + " chỉ dành cho học viên tối đa đến "
                                + targetClass.getMaxBeltRank().getName() + "."
                );
            }
        }
    }

    private void initializeEntryBeltForTargetArt(User studentUser, MartialArt martialArt) {
        if (martialArt == null || !martialArt.isHasBeltSystem()) {
            return;
        }
        userRepository.findByIdForUpdate(studentUser.getId());
        if (userBeltRepository.findCurrentByUserIdAndMartialArtId(studentUser.getId(), martialArt.getId()).isPresent()) {
            return;
        }
        List<BeltRank> ranks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(martialArt.getId());
        if (ranks.isEmpty()) {
            return;
        }
        UserBelt userBelt = new UserBelt(studentUser, ranks.get(0), LocalDate.now(), true);
        userBelt.setNotes("Khởi tạo cấp đai nhập môn tự động khi chuyển sang lớp bộ môn mới.");
        userBeltRepository.save(userBelt);
    }

    private List<EnrollmentSummaryDto> toSummaryDtos(List<Enrollment> enrollments) {
        if (enrollments.isEmpty()) {
            return List.of();
        }
        List<Long> ids = enrollments.stream().map(Enrollment::getId).toList();
        Map<Long, Long> invoiceIdByEnrollment = invoiceRepository.findByEnrollmentIdIn(ids).stream()
                .filter(inv -> inv.getEnrollment() != null)
                .collect(Collectors.toMap(
                        inv -> inv.getEnrollment().getId(),
                        Invoice::getId,
                        (first, second) -> first
                ));
        return enrollments.stream()
                .map(e -> toSummaryDto(e, invoiceIdByEnrollment.get(e.getId())))
                .toList();
    }

    private EnrollmentSummaryDto toSummaryDto(Enrollment e, Long invoiceId) {
        MartialClass mc = e.getMartialClass();
        String martialArtName = mc != null
                ? mc.getMartialArt().getName()
                : (e.getTuitionPackage().getMartialArt() != null
                ? e.getTuitionPackage().getMartialArt().getName()
                : "Đa bộ môn");

        return new EnrollmentSummaryDto(
                e.getId(),
                e.getStudentProfile().getId(),
                e.getStudentProfile().getStudentCode(),
                e.getStudentProfile().getUser().getFullName(),
                e.getTuitionPackage().getId(),
                e.getTuitionPackage().getName(),
                e.getTuitionPackage().getPackageType(),
                mc != null ? mc.getId() : null,
                mc != null ? mc.getClassCode() : null,
                mc != null ? mc.getName() : null,
                martialArtName,
                e.getPreferredInstructor() != null ? e.getPreferredInstructor().getUser().getFullName() : null,
                e.getStartDate(),
                e.getEndDate(),
                e.getTotalSessions(),
                e.getRemainingSessions(),
                e.getStatus(),
                e.getPauseStartDate(),
                e.getPauseEndDate(),
                e.getPauseCount(),
                invoiceId
        );
    }

    private ClassTransferDto toTransferDto(ClassTransfer ct) {
        return new ClassTransferDto(
                ct.getId(),
                ct.getEnrollment().getId(),
                ct.getFromClass().getClassCode(),
                ct.getFromClass().getName(),
                ct.getToClass().getClassCode(),
                ct.getToClass().getName(),
                ct.getReason(),
                ct.getTransferredByUser().getFullName(),
                ct.getTransferredAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
