package com.martialartssystem.service.iam.impl;

import com.martialartssystem.dto.iam.AdminCreateUserForm;
import com.martialartssystem.dto.iam.AdminInstructorProfileForm;
import com.martialartssystem.dto.iam.AdminUserDetailDto;
import com.martialartssystem.dto.iam.AdminUserSummaryDto;
import com.martialartssystem.dto.iam.AdminUserUpdateForm;
import com.martialartssystem.dto.iam.InstructorCertificationForm;
import com.martialartssystem.dto.iam.InstructorSpecialtyForm;
import com.martialartssystem.dto.iam.UserBeltForm;
import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorCertification;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorCertificationRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.iam.AdminUserService;
import com.martialartssystem.util.CodeGeneratorUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final String INSTRUCTOR_PORTRAIT_FOLDER = "instructors";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final MartialArtRepository martialArtRepository;
    private final BeltRankRepository beltRankRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final InstructorCertificationRepository instructorCertificationRepository;
    private final UserBeltRepository userBeltRepository;
    private final MartialClassRepository martialClassRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;
    private final ClassSessionRepository classSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;

    public AdminUserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            StudentProfileRepository studentProfileRepository,
            InstructorProfileRepository instructorProfileRepository,
            StaffProfileRepository staffProfileRepository,
            MartialArtRepository martialArtRepository,
            BeltRankRepository beltRankRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            InstructorCertificationRepository instructorCertificationRepository,
            UserBeltRepository userBeltRepository,
            MartialClassRepository martialClassRepository,
            PrivateSessionRepository privateSessionRepository,
            PasswordEncoder passwordEncoder,
            ImageStorageService imageStorageService,
            ClassSessionRepository classSessionRepository,
            EnrollmentRepository enrollmentRepository,
            InvoiceRepository invoiceRepository,
            InvoiceService invoiceService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.martialArtRepository = martialArtRepository;
        this.beltRankRepository = beltRankRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.instructorCertificationRepository = instructorCertificationRepository;
        this.userBeltRepository = userBeltRepository;
        this.martialClassRepository = martialClassRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.imageStorageService = imageStorageService;
        this.classSessionRepository = classSessionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserSummaryDto> findAllUsers() {
        return findAllUsers(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserSummaryDto> findAllUsers(RoleCode role) {
        Map<Long, String> portraitByUserId = new HashMap<>();
        for (InstructorProfile ip : instructorProfileRepository.findAllWithUser()) {
            if (ip.getPortraitUrl() != null && !ip.getPortraitUrl().isBlank()) {
                portraitByUserId.put(ip.getUser().getId(), ip.getPortraitUrl());
            }
        }
        return userRepository.findAllWithRoles().stream()
                .filter(u -> role == null || u.getUserRoles().stream()
                        .anyMatch(ur -> ur.getRole().getCode() == role))
                .map(u -> new AdminUserSummaryDto(
                        u.getId(),
                        u.getEmail(),
                        u.getFullName(),
                        u.getPhone(),
                        u.getStatus(),
                        extractSortedRoles(u),
                        portraitByUserId.get(u.getId())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserDetailDto getUserDetail(Long userId) {
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        Optional<StudentProfile> studentOpt = studentProfileRepository.findByUserId(userId);
        Optional<InstructorProfile> instructorOpt = instructorProfileRepository.findByUserId(userId);
        Optional<StaffProfile> staffOpt = staffProfileRepository.findByUserId(userId);

        List<AdminUserDetailDto.SpecialtyItemDto> specialties = instructorOpt
                .map(ip -> instructorSpecialtyRepository.findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                        .map(s -> new AdminUserDetailDto.SpecialtyItemDto(
                                s.getId(),
                                s.getMartialArt().getCode(),
                                s.getMartialArt().getName(),
                                s.isCanTeachGroup(),
                                s.isCanTeachPrivate(),
                                s.getQualificationNote()
                        ))
                        .toList())
                .orElse(List.of());

        List<AdminUserDetailDto.CertificationItemDto> certifications = instructorOpt
                .map(ip -> instructorCertificationRepository.findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                        .map(c -> new AdminUserDetailDto.CertificationItemDto(
                                c.getId(),
                                c.getMartialArt() != null ? c.getMartialArt().getName() : "Chung",
                                c.getTitle(),
                                c.getIssuingOrganization(),
                                c.getCertificateCode(),
                                c.getIssuedDate(),
                                c.getExpiryDate()
                        ))
                        .toList())
                .orElse(List.of());

        List<RoleCode> roles = extractSortedRoles(user);
        boolean isInstructor = roles.contains(RoleCode.ROLE_INSTRUCTOR);

        List<AdminUserDetailDto.BeltItemDto> belts = userBeltRepository.findByUserIdWithBeltRankAndMartialArt(userId).stream()
                .map(ub -> new AdminUserDetailDto.BeltItemDto(
                        ub.getId(),
                        ub.getBeltRank().getMartialArt().getName(),
                        ub.getBeltRank().getName(),
                        ub.getBeltRank().getColorHex(),
                        ub.getAchievedDate(),
                        ub.getCertificateCode(),
                        ub.isCurrent(),
                        isInstructor && ub.getBeltPromotion() == null
                ))
                .toList();

        return new AdminUserDetailDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getAuthProvider(),
                user.getStatus(),
                roles,
                studentOpt.map(StudentProfile::getStudentCode).orElse(null),
                studentOpt.map(StudentProfile::getJoinedDate).orElse(null),
                instructorOpt.map(InstructorProfile::getId).orElse(null),
                instructorOpt.map(InstructorProfile::getInstructorCode).orElse(null),
                instructorOpt.map(InstructorProfile::getYearsOfExperience).orElse(null),
                instructorOpt.map(InstructorProfile::getPrivateHourlyRate).orElse(null),
                instructorOpt.map(InstructorProfile::isAcceptingPrivate).orElse(false),
                instructorOpt.map(InstructorProfile::getBio).orElse(null),
                instructorOpt.map(InstructorProfile::getPortraitUrl).orElse(null),
                staffOpt.map(StaffProfile::getStaffCode).orElse(null),
                staffOpt.map(StaffProfile::getPosition).orElse(null),
                staffOpt.map(StaffProfile::getWorkShift).orElse(null),
                specialties,
                certifications,
                belts
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserUpdateForm buildUpdateForm(Long userId) {
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        AdminUserUpdateForm form = new AdminUserUpdateForm();
        form.setStatus(user.getStatus());
        form.setRoleCodes(new HashSet<>(extractSortedRoles(user)));

        staffProfileRepository.findByUserId(userId).ifPresent(sp -> {
            form.setStaffPosition(sp.getPosition());
            form.setWorkShift(sp.getWorkShift());
        });

        instructorProfileRepository.findByUserId(userId).ifPresent(ip -> {
            form.setYearsOfExperience(ip.getYearsOfExperience());
            form.setPrivateHourlyRate(ip.getPrivateHourlyRate());
            form.setAcceptingPrivate(ip.isAcceptingPrivate());
            form.setInstructorBio(ip.getBio());
        });

        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminInstructorProfileForm buildInstructorProfileForm(Long userId) {
        AdminInstructorProfileForm form = new AdminInstructorProfileForm();
        instructorProfileRepository.findByUserId(userId).ifPresent(ip -> {
            form.setYearsOfExperience(ip.getYearsOfExperience());
            form.setPrivateHourlyRate(ip.getPrivateHourlyRate());
            form.setAcceptingPrivate(ip.isAcceptingPrivate());
            form.setBio(ip.getBio());
        });
        return form;
    }

    @Override
    @Transactional
    public User createUser(AdminCreateUserForm form) {
        return createUser(form, null);
    }

    @Override
    @Transactional
    public User createUser(AdminCreateUserForm form, MultipartFile instructorPortrait) {
        String email = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("EMAIL_EXISTS", "Email '" + email + "' đã tồn tại.");
        }

        User user = new User(email, passwordEncoder.encode(form.getPassword()), form.getFullName().trim());
        user.setPhone(blankToNull(form.getPhone()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setStatus(UserStatus.ACTIVE);
        User savedUser = userRepository.save(user);

        for (RoleCode code : form.getRoleCodes()) {
            Role role = roleRepository.findByCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("Vai trò", code));
            UserRole savedRole = userRoleRepository.save(new UserRole(savedUser, role));
            savedUser.getUserRoles().add(savedRole);
        }

        ensureProfilesForRoles(savedUser, form.getRoleCodes(),
                form.getStaffPosition(), null,
                form.getYearsOfExperience(), form.getPrivateHourlyRate(), true, form.getInstructorBio());

        if (form.getRoleCodes().contains(RoleCode.ROLE_INSTRUCTOR)
                && instructorPortrait != null && !instructorPortrait.isEmpty()) {
            InstructorProfile instructor = instructorProfileRepository.findByUserId(savedUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hồ sơ Huấn luyện viên", savedUser.getId()));
            String portraitUrl = imageStorageService.storeImage(
                    instructorPortrait, INSTRUCTOR_PORTRAIT_FOLDER, "hlv-" + savedUser.getId());
            registerImageCleanup(null, portraitUrl);
            instructor.setPortraitUrl(portraitUrl);
            instructorProfileRepository.save(instructor);
        }

        return savedUser;
    }

    @Override
    @Transactional
    public String updateUserStatus(Long targetUserId, Long actingAdminId, UserStatus status) {
        if (status == null) {
            throw new BusinessRuleException("INVALID_STATUS", "Vui lòng chọn trạng thái tài khoản hợp lệ.");
        }
        User user = userRepository.findByIdForUpdate(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", targetUserId));
        if (targetUserId.equals(actingAdminId) && status != UserStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "SELF_LOCKOUT",
                    "Bạn không thể tự khoá tài khoản Quản trị viên đang đăng nhập."
            );
        }
        if (user.getStatus() == status) {
            return status == UserStatus.LOCKED
                    ? "Tài khoản này đang ở trạng thái Khoá tài khoản."
                    : "Tài khoản này đang hoạt động.";
        }

        List<String> notes = status == UserStatus.LOCKED
                ? applyAccountLock(user, actingAdminId)
                : List.of();
        user.setStatus(status);
        userRepository.save(user);

        StringBuilder message = new StringBuilder(status == UserStatus.LOCKED
                ? "Đã khoá tài khoản " + user.getFullName() + ". Phiên đăng nhập hiện tại (nếu có) đã bị thu hồi."
                : "Đã mở khoá tài khoản " + user.getFullName() + ".");
        if (status == UserStatus.ACTIVE && studentProfileRepository.findByUserId(user.getId()).isPresent()) {
            message.append(" Học viên tự động hiển thị lại trong danh sách các lớp đang theo học.");
        }
        for (String note : notes) {
            message.append(' ').append(note);
        }
        return message.toString();
    }

    /**
     * Kiểm tra ràng buộc &amp; xử lý dữ liệu nghiệp vụ liên quan trước khi chuyển tài khoản sang LOCKED.
     * Toàn bộ kiểm tra chặn được thực hiện trước, chỉ khi hợp lệ mới thay đổi dữ liệu.
     *
     * <ul>
     *   <li><b>HLV:</b> chặn khi còn phụ trách lớp OPEN/IN_PROGRESS, buổi dạy thay sắp tới hoặc buổi 1-1
     *       đã xác nhận chưa diễn ra; tự từ chối yêu cầu 1-1 đang chờ &amp; hủy buổi 1-1 chờ thanh toán.</li>
     *   <li><b>Học viên:</b> chặn khi còn buổi 1-1 đã xác nhận chưa diễn ra; tự hủy yêu cầu 1-1 đang chờ
     *       &amp; hóa đơn chưa thanh toán (ghi danh chờ thanh toán / buổi 1-1 chờ thanh toán). Ghi danh lớp nhóm
     *       đang học/bảo lưu được giữ nguyên (giữ chỗ &amp; học phí) nhưng ẩn khỏi danh sách lớp, điểm danh.</li>
     * </ul>
     */
    private List<String> applyAccountLock(User user, Long actingAdminId) {
        LocalDateTime now = LocalDateTime.now();
        Optional<InstructorProfile> instructorOpt = instructorProfileRepository.findByUserId(user.getId());
        Optional<StudentProfile> studentOpt = studentProfileRepository.findByUserId(user.getId());

        List<PrivateSession> instructorSessions = instructorOpt
                .map(ip -> privateSessionRepository.findByInstructorProfileIdWithDetails(ip.getId()))
                .orElse(List.of());
        List<PrivateSession> studentSessions = studentOpt
                .map(sp -> privateSessionRepository.findByStudentProfileIdWithDetails(sp.getId()))
                .orElse(List.of());

        // ===== 1. Kiểm tra chặn (không thay đổi dữ liệu) =====
        List<String> blockers = new ArrayList<>();
        if (instructorOpt.isPresent()) {
            InstructorProfile instructor = instructorOpt.get();
            List<MartialClass> teachingClasses = martialClassRepository
                    .findByInstructorProfileIdWithMartialArt(instructor.getId()).stream()
                    .filter(mc -> mc.getStatus() == MartialClassStatus.OPEN
                            || mc.getStatus() == MartialClassStatus.IN_PROGRESS)
                    .toList();
            if (!teachingClasses.isEmpty()) {
                blockers.add("đang phụ trách " + teachingClasses.size() + " lớp ("
                        + teachingClasses.stream().map(MartialClass::getClassCode).collect(Collectors.joining(", "))
                        + ") — hãy đổi HLV phụ trách lớp trước");
            }
            Set<Long> teachingClassIds = teachingClasses.stream().map(MartialClass::getId).collect(Collectors.toSet());
            List<ClassSession> substituteSessions = classSessionRepository
                    .findByInstructorProfileIdFromDateWithDetails(instructor.getId(), now.toLocalDate()).stream()
                    .filter(s -> s.getStatus() == ClassSessionStatus.SCHEDULED)
                    .filter(s -> LocalDateTime.of(s.getSessionDate(), s.getEndTime()).isAfter(now))
                    .filter(s -> !teachingClassIds.contains(s.getMartialClass().getId()))
                    .toList();
            if (!substituteSessions.isEmpty()) {
                blockers.add("còn " + substituteSessions.size()
                        + " buổi dạy thay sắp tới — hãy đổi HLV dạy thay cho các buổi này");
            }
            long confirmedPrivate = countUpcomingConfirmed(instructorSessions, now);
            if (confirmedPrivate > 0) {
                blockers.add("còn " + confirmedPrivate
                        + " buổi kèm 1-1 đã xác nhận chưa diễn ra — hãy báo bận/hủy các buổi này trước");
            }
        }
        if (studentOpt.isPresent()) {
            long confirmedPrivate = countUpcomingConfirmed(studentSessions, now);
            if (confirmedPrivate > 0) {
                blockers.add("học viên còn " + confirmedPrivate
                        + " buổi kèm 1-1 đã xác nhận chưa diễn ra — hãy hủy/điều chỉnh các buổi này trước");
            }
        }
        if (!blockers.isEmpty()) {
            throw new BusinessRuleException(
                    "ACCOUNT_LOCK_BLOCKED",
                    "Không thể khoá tài khoản " + user.getFullName() + ": " + String.join("; ", blockers) + "."
            );
        }

        // ===== 2. Xử lý dữ liệu liên quan =====
        List<String> notes = new ArrayList<>();
        if (instructorOpt.isPresent()) {
            InstructorProfile instructor = instructorOpt.get();
            int rejected = 0;
            int cancelled = 0;
            for (PrivateSession ps : instructorSessions) {
                if (ps.getStatus() == PrivateSessionStatus.PENDING) {
                    ps.setStatus(PrivateSessionStatus.REJECTED);
                    ps.setCancelReason("Tự động từ chối do tài khoản HLV đã bị khoá");
                    privateSessionRepository.save(ps);
                    rejected++;
                } else if (ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT) {
                    ps.setStatus(PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR);
                    ps.setCancelReason("Tự động hủy do tài khoản HLV đã bị khoá");
                    privateSessionRepository.save(ps);
                    cancelInvoiceOfPrivateSession(ps.getId(), actingAdminId,
                            "Tự động hủy do tài khoản HLV đã bị khoá");
                    cancelled++;
                }
            }
            if (rejected > 0) {
                notes.add("Đã tự động từ chối " + rejected + " yêu cầu kèm 1-1 đang chờ HLV xác nhận.");
            }
            if (cancelled > 0) {
                notes.add("Đã tự động hủy " + cancelled + " buổi kèm 1-1 chờ thanh toán (kèm hóa đơn).");
            }
            long privatePackages = enrollmentRepository.findManagedByInstructorWithStudent(
                            instructor.getId(), EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED)).stream()
                    .filter(e -> e.getMartialClass() == null
                            && e.getPreferredInstructor() != null
                            && e.getPreferredInstructor().getId().equals(instructor.getId()))
                    .count();
            if (privatePackages > 0) {
                notes.add("Lưu ý: còn " + privatePackages
                        + " gói kèm 1-1 đang chỉ định HLV này — học viên không thể đặt thêm buổi cho tới khi mở khoá.");
            }
            notes.add("HLV đã được ẩn khỏi trang công khai, danh sách đặt lịch 1-1 và danh sách phân công lớp.");
        }
        if (studentOpt.isPresent()) {
            StudentProfile student = studentOpt.get();
            int cancelledRequests = 0;
            for (PrivateSession ps : studentSessions) {
                if (ps.getStatus() == PrivateSessionStatus.PENDING) {
                    ps.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
                    ps.setCancelReason("Tự động hủy do tài khoản học viên đã bị khoá");
                    privateSessionRepository.save(ps);
                    cancelledRequests++;
                }
            }
            int cancelledInvoices = 0;
            for (Invoice invoice : invoiceRepository.findByStudentProfileIdWithDetails(student.getId())) {
                if (invoice.getStatus() == InvoiceStatus.UNPAID) {
                    invoiceService.cancelUnpaidInvoice(invoice.getId(), actingAdminId,
                            "Tự động hủy do tài khoản học viên đã bị khoá");
                    cancelledInvoices++;
                }
            }
            if (cancelledRequests > 0) {
                notes.add("Đã tự động hủy " + cancelledRequests + " yêu cầu kèm 1-1 đang chờ xác nhận.");
            }
            if (cancelledInvoices > 0) {
                notes.add("Đã tự động hủy " + cancelledInvoices
                        + " hóa đơn chưa thanh toán (ghi danh / buổi 1-1 chờ thanh toán).");
            }
            long groupEnrollments = enrollmentRepository.findByStudentProfileIdWithDetails(student.getId()).stream()
                    .filter(e -> e.getMartialClass() != null)
                    .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE || e.getStatus() == EnrollmentStatus.PAUSED)
                    .count();
            if (groupEnrollments > 0) {
                notes.add("Học viên đã được loại khỏi danh sách " + groupEnrollments
                        + " lớp đang theo học (điểm danh, danh sách học viên của HLV, đề xuất lên đai); "
                        + "ghi danh & học phí được giữ nguyên, sẽ hiển thị lại khi mở khoá.");
            }
        }
        return notes;
    }

    private long countUpcomingConfirmed(List<PrivateSession> sessions, LocalDateTime now) {
        return sessions.stream()
                .filter(ps -> ps.getStatus() == PrivateSessionStatus.CONFIRMED)
                .filter(ps -> LocalDateTime.of(ps.getSessionDate(), ps.getEndTime()).isAfter(now))
                .count();
    }

    private void cancelInvoiceOfPrivateSession(Long privateSessionId, Long actingAdminId, String reason) {
        invoiceRepository.findByPrivateSessionId(privateSessionId)
                .filter(inv -> inv.getStatus() == InvoiceStatus.UNPAID)
                .ifPresent(inv -> invoiceService.cancelUnpaidInvoice(inv.getId(), actingAdminId, reason));
    }

    @Override
    @Transactional
    public void updateUserRolesAndProfiles(Long targetUserId, Long actingAdminId, AdminUserUpdateForm form) {
        User user = userRepository.findByIdWithRoles(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", targetUserId));

        List<UserRole> currentUserRoles = userRoleRepository.findByUserIdWithRole(targetUserId);
        Set<RoleCode> currentRoleCodes = currentUserRoles.stream()
                .map(ur -> ur.getRole().getCode())
                .collect(Collectors.toSet());

        boolean targetIsStaffOrAdmin = currentRoleCodes.contains(RoleCode.ROLE_STAFF)
                || currentRoleCodes.contains(RoleCode.ROLE_ADMIN);
        if (!targetIsStaffOrAdmin) {
            throw new BusinessRuleException(
                    "ROLE_CHANGE_NOT_ALLOWED",
                    "Chỉ tài khoản Nhân viên / Quản trị viên mới hỗ trợ phân vai trò."
            );
        }

        Set<RoleCode> requestedRoles = form.getRoleCodes();
        if (requestedRoles.contains(RoleCode.ROLE_INSTRUCTOR) || requestedRoles.contains(RoleCode.ROLE_STUDENT)) {
            throw new BusinessRuleException(
                    "STAFF_ROLE_RESTRICTED",
                    "Đối với tài khoản Staff chỉ được chọn vai trò Quản trị viên hoặc Nhân viên / Lễ tân."
            );
        }

        // Giữ nguyên vai trò HLV nếu tài khoản Quản trị vốn kiêm Võ sư giảng dạy
        Set<RoleCode> desiredRoles = new HashSet<>(requestedRoles);
        if (currentRoleCodes.contains(RoleCode.ROLE_INSTRUCTOR)) {
            desiredRoles.add(RoleCode.ROLE_INSTRUCTOR);
        }

        if (targetUserId.equals(actingAdminId)) {
            if (!desiredRoles.contains(RoleCode.ROLE_ADMIN)) {
                throw new BusinessRuleException("SELF_ADMIN_REVOKE",
                        "Bạn không thể tự gỡ quyền Quản trị viên khỏi tài khoản đang đăng nhập.");
            }
            if (form.getStatus() != UserStatus.ACTIVE) {
                throw new BusinessRuleException("SELF_LOCKOUT",
                        "Bạn không thể tự khoá tài khoản đang đăng nhập.");
            }
        }

        if (form.getStatus() == UserStatus.LOCKED && user.getStatus() != UserStatus.LOCKED) {
            applyAccountLock(user, actingAdminId);
        }
        user.setStatus(form.getStatus());
        userRepository.save(user);

        for (UserRole existingUr : currentUserRoles) {
            if (!desiredRoles.contains(existingUr.getRole().getCode())) {
                userRoleRepository.deleteByIdUserIdAndRoleId(targetUserId, existingUr.getRole().getId());
                user.getUserRoles().remove(existingUr);
            }
        }
        for (RoleCode code : desiredRoles) {
            if (!currentRoleCodes.contains(code)) {
                Role role = roleRepository.findByCode(code)
                        .orElseThrow(() -> new ResourceNotFoundException("Vai trò", code));
                UserRole savedRole = userRoleRepository.save(new UserRole(user, role));
                user.getUserRoles().add(savedRole);
            }
        }

        if (desiredRoles.contains(RoleCode.ROLE_STAFF)) {
            StaffProfile staffProfile = staffProfileRepository.findByUserId(user.getId())
                    .orElseGet(() -> new StaffProfile(
                            user,
                            nextStaffCode(),
                            form.getStaffPosition() != null ? form.getStaffPosition() : StaffPosition.RECEPTIONIST,
                            LocalDate.now()
                    ));
            if (form.getStaffPosition() != null) {
                staffProfile.setPosition(form.getStaffPosition());
            }
            if (form.getWorkShift() != null) {
                staffProfile.setWorkShift(blankToNull(form.getWorkShift()));
            }
            staffProfileRepository.save(staffProfile);
        }
    }

    @Override
    @Transactional
    public void updateInstructorProfile(Long targetUserId, AdminInstructorProfileForm form) {
        InstructorProfile instructor = requireInstructorProfile(targetUserId);
        instructor.setYearsOfExperience(form.getYearsOfExperience() != null ? form.getYearsOfExperience() : 0);
        instructor.setPrivateHourlyRate(form.getPrivateHourlyRate());
        instructor.setAcceptingPrivate(form.isAcceptingPrivate());
        instructor.setBio(blankToNull(form.getBio()));
        instructorProfileRepository.save(instructor);
    }

    @Override
    @Transactional
    public void updateInstructorPortrait(Long targetUserId, MultipartFile portraitFile) {
        InstructorProfile instructor = requireInstructorProfile(targetUserId);
        String oldPortrait = instructor.getPortraitUrl();
        String newPortrait = imageStorageService.storeImage(
                portraitFile, INSTRUCTOR_PORTRAIT_FOLDER, "hlv-" + targetUserId);
        registerImageCleanup(oldPortrait, newPortrait);
        instructor.setPortraitUrl(newPortrait);
        instructorProfileRepository.save(instructor);
    }

    @Override
    @Transactional
    public void removeInstructorPortrait(Long targetUserId) {
        InstructorProfile instructor = requireInstructorProfile(targetUserId);
        String oldPortrait = instructor.getPortraitUrl();
        if (oldPortrait != null) {
            instructor.setPortraitUrl(null);
            instructorProfileRepository.save(instructor);
            registerImageCleanup(oldPortrait, null);
        }
    }

    @Override
    @Transactional
    public void addSpecialty(Long userId, InstructorSpecialtyForm form) {
        InstructorProfile instructor = requireInstructorProfile(userId);
        MartialArt art = martialArtRepository.findById(form.getMartialArtId())
                .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", form.getMartialArtId()));

        if (instructorSpecialtyRepository.existsByInstructorProfileIdAndMartialArtId(instructor.getId(), art.getId())) {
            throw new BusinessRuleException("SPECIALTY_EXISTS",
                    "Huấn luyện viên đã có chuyên môn bộ môn " + art.getName() + ".");
        }

        InstructorSpecialty specialty = new InstructorSpecialty(instructor, art);
        specialty.setCanTeachGroup(form.isCanTeachGroup());
        specialty.setCanTeachPrivate(form.isCanTeachPrivate());
        specialty.setQualificationNote(blankToNull(form.getQualificationNote()));
        instructorSpecialtyRepository.save(specialty);
    }

    @Override
    @Transactional
    public void removeSpecialty(Long userId, Long specialtyId) {
        InstructorProfile instructor = requireInstructorProfile(userId);
        InstructorSpecialty specialty = instructorSpecialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new ResourceNotFoundException("Chuyên môn HLV", specialtyId));
        if (!specialty.getInstructorProfile().getId().equals(instructor.getId())) {
            throw new BusinessRuleException("OWNERSHIP_MISMATCH", "Chuyên môn không thuộc về HLV này.");
        }
        Long martialArtId = specialty.getMartialArt().getId();
        boolean hasActiveGroupClasses = martialClassRepository.existsByInstructorProfileIdAndMartialArtIdAndStatusIn(
                instructor.getId(),
                martialArtId,
                EnumSet.of(MartialClassStatus.DRAFT, MartialClassStatus.OPEN, MartialClassStatus.IN_PROGRESS)
        );
        if (hasActiveGroupClasses) {
            throw new BusinessRuleException(
                    "SPECIALTY_IN_USE_BY_CLASS",
                    "Không thể gỡ chuyên môn này vì HLV đang phụ trách lớp học hoạt động của bộ môn tương ứng."
            );
        }
        boolean hasActivePrivateSessions = privateSessionRepository.existsByInstructorProfileIdAndMartialArtIdAndStatusIn(
                instructor.getId(),
                martialArtId,
                EnumSet.of(PrivateSessionStatus.PENDING, PrivateSessionStatus.AWAITING_PAYMENT, PrivateSessionStatus.CONFIRMED)
        );
        if (hasActivePrivateSessions) {
            throw new BusinessRuleException(
                    "SPECIALTY_IN_USE_BY_PRIVATE_SESSION",
                    "Không thể gỡ chuyên môn này vì HLV đang có buổi kèm riêng 1-1 chưa hoàn tất ở bộ môn tương ứng."
            );
        }
        instructorSpecialtyRepository.delete(specialty);
    }

    @Override
    @Transactional
    public void addCertification(Long userId, InstructorCertificationForm form) {
        InstructorProfile instructor = requireInstructorProfile(userId);
        if (form.getIssuedDate() != null && form.getExpiryDate() != null
                && form.getIssuedDate().isAfter(form.getExpiryDate())) {
            throw new BusinessRuleException("INVALID_CERT_DATES",
                    "Ngày cấp chứng chỉ phải nhỏ hơn hoặc bằng ngày hết hạn.");
        }

        MartialArt art = null;
        if (form.getMartialArtId() != null) {
            art = martialArtRepository.findById(form.getMartialArtId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", form.getMartialArtId()));
        }

        InstructorCertification cert = new InstructorCertification(
                instructor, form.getTitle().trim(), form.getIssuingOrganization().trim());
        cert.setMartialArt(art);
        cert.setCertificateCode(blankToNull(form.getCertificateCode()));
        cert.setIssuedDate(form.getIssuedDate());
        cert.setExpiryDate(form.getExpiryDate());
        instructorCertificationRepository.save(cert);
    }

    @Override
    @Transactional
    public void removeCertification(Long userId, Long certificationId) {
        InstructorProfile instructor = requireInstructorProfile(userId);
        InstructorCertification cert = instructorCertificationRepository.findById(certificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Chứng chỉ HLV", certificationId));
        if (!cert.getInstructorProfile().getId().equals(instructor.getId())) {
            throw new BusinessRuleException("OWNERSHIP_MISMATCH", "Chứng chỉ không thuộc về HLV này.");
        }
        instructorCertificationRepository.delete(cert);
    }

    @Override
    @Transactional
    public void assignBelt(Long userId, UserBeltForm form) {
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));
        BeltRank beltRank = beltRankRepository.findById(form.getBeltRankId())
                .orElseThrow(() -> new ResourceNotFoundException("Cấp đai", form.getBeltRankId()));

        MartialArt art = beltRank.getMartialArt();
        if (!art.isHasBeltSystem()) {
            throw new BusinessRuleException("NO_BELT_SYSTEM",
                    "Bộ môn '" + art.getName() + "' không có hệ thống thang đai.");
        }

        String certCode = blankToNull(form.getCertificateCode());
        if (certCode != null && userBeltRepository.existsByCertificateCode(certCode)) {
            throw new BusinessRuleException("CERT_CODE_EXISTS", "Mã chứng chỉ đai '" + certCode + "' đã tồn tại.");
        }

        // BR-010: Tại mọi thời điểm, mỗi user chỉ có tối đa 1 bản ghi is_current = true cho mỗi bộ môn
        if (form.isCurrent()) {
            userBeltRepository.findCurrentByUserIdAndMartialArtId(userId, art.getId())
                    .ifPresent(existingCurrent -> {
                        existingCurrent.setCurrent(false);
                        userBeltRepository.save(existingCurrent);
                    });
        }

        UserBelt userBelt = new UserBelt(user, beltRank, form.getAchievedDate(), form.isCurrent());
        userBelt.setCertificateCode(certCode);
        userBelt.setNotes(blankToNull(form.getNotes()));
        userBeltRepository.save(userBelt);
    }

    @Override
    @Transactional
    public void removeInstructorBelt(Long userId, Long userBeltId) {
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));
        boolean isInstructor = user.getUserRoles().stream()
                .anyMatch(ur -> ur.getRole().getCode() == RoleCode.ROLE_INSTRUCTOR);
        if (!isInstructor) {
            throw new BusinessRuleException("NOT_INSTRUCTOR",
                    "Chỉ hỗ trợ gỡ bản ghi đai thủ công cho tài khoản Huấn luyện viên.");
        }

        UserBelt userBelt = userBeltRepository.findByIdWithUserAndBeltRank(userBeltId)
                .orElseThrow(() -> new ResourceNotFoundException("Bản ghi đai", userBeltId));
        if (!userBelt.getUser().getId().equals(userId)) {
            throw new BusinessRuleException("OWNERSHIP_MISMATCH", "Bản ghi đai không thuộc về tài khoản này.");
        }
        // Bảo toàn lịch sử thăng đai chính thức theo BR-012
        if (userBelt.getBeltPromotion() != null) {
            throw new BusinessRuleException("PROMOTION_BELT_LOCKED",
                    "Không thể gỡ bản ghi đai sinh từ quy trình phê duyệt lên đai chính thức.");
        }

        boolean wasCurrent = userBelt.isCurrent();
        Long martialArtId = userBelt.getBeltRank().getMartialArt().getId();

        userBeltRepository.delete(userBelt);
        userBeltRepository.flush();

        // Duy trì bất biến BR-010: nếu gỡ đai hiện tại, khôi phục is_current cho đai cao/gần nhất còn lại cùng bộ môn
        if (wasCurrent) {
            List<UserBelt> remaining = userBeltRepository.findByUserIdAndMartialArtIdOrdered(userId, martialArtId);
            if (!remaining.isEmpty()) {
                UserBelt nextCurrent = remaining.get(0);
                nextCurrent.setCurrent(true);
                userBeltRepository.save(nextCurrent);
            }
        }
    }

    private void ensureProfilesForRoles(
            User user,
            Set<RoleCode> roles,
            StaffPosition staffPosition,
            String workShift,
            Integer yearsOfExperience,
            java.math.BigDecimal hourlyRate,
            boolean acceptingPrivate,
            String instructorBio
    ) {
        if (roles.contains(RoleCode.ROLE_STUDENT) && !studentProfileRepository.existsByUserId(user.getId())) {
            studentProfileRepository.save(new StudentProfile(user, nextStudentCode(), LocalDate.now()));
        }

        if (roles.contains(RoleCode.ROLE_STAFF)) {
            StaffProfile staffProfile = staffProfileRepository.findByUserId(user.getId())
                    .orElseGet(() -> new StaffProfile(
                            user,
                            nextStaffCode(),
                            staffPosition != null ? staffPosition : StaffPosition.RECEPTIONIST,
                            LocalDate.now()
                    ));
            if (staffPosition != null) {
                staffProfile.setPosition(staffPosition);
            }
            if (workShift != null) {
                staffProfile.setWorkShift(blankToNull(workShift));
            }
            staffProfileRepository.save(staffProfile);
        }

        if (roles.contains(RoleCode.ROLE_INSTRUCTOR)) {
            InstructorProfile instructorProfile = instructorProfileRepository.findByUserId(user.getId())
                    .orElseGet(() -> new InstructorProfile(user, nextInstructorCode()));
            if (yearsOfExperience != null) {
                instructorProfile.setYearsOfExperience(yearsOfExperience);
            }
            instructorProfile.setPrivateHourlyRate(hourlyRate);
            instructorProfile.setAcceptingPrivate(acceptingPrivate);
            if (instructorBio != null) {
                instructorProfile.setBio(blankToNull(instructorBio));
            }
            instructorProfileRepository.save(instructorProfile);
        }
    }

    private InstructorProfile requireInstructorProfile(Long userId) {
        return instructorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleException("NOT_INSTRUCTOR",
                        "Tài khoản này chưa có hồ sơ Huấn luyện viên. Vui lòng gán vai trò Huấn luyện viên trước."));
    }

    private List<RoleCode> extractSortedRoles(User user) {
        return user.getUserRoles().stream()
                .map(ur -> ur.getRole().getCode())
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .toList();
    }

    private String nextStudentCode() {
        long seq = studentProfileRepository.count() + 1;
        String candidate = CodeGeneratorUtil.generateStudentCode(seq);
        while (studentProfileRepository.existsByStudentCode(candidate)) {
            seq++;
            candidate = CodeGeneratorUtil.generateStudentCode(seq);
        }
        return candidate;
    }

    private String nextInstructorCode() {
        long seq = instructorProfileRepository.count() + 1;
        String candidate = CodeGeneratorUtil.generateInstructorCode(seq);
        while (instructorProfileRepository.existsByInstructorCode(candidate)) {
            seq++;
            candidate = CodeGeneratorUtil.generateInstructorCode(seq);
        }
        return candidate;
    }

    private String nextStaffCode() {
        long seq = staffProfileRepository.count() + 1;
        String candidate = CodeGeneratorUtil.generateStaffCode(seq);
        while (staffProfileRepository.existsByStaffCode(candidate)) {
            seq++;
            candidate = CodeGeneratorUtil.generateStaffCode(seq);
        }
        return candidate;
    }

    private void registerImageCleanup(String oldUrl, String newUrl) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    if (oldUrl != null) {
                        imageStorageService.deleteManagedImage(oldUrl);
                    }
                }

                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED && newUrl != null) {
                        imageStorageService.deleteManagedImage(newUrl);
                    }
                }
            });
        } else if (oldUrl != null) {
            imageStorageService.deleteManagedImage(oldUrl);
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
