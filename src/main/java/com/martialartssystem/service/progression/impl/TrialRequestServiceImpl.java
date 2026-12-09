package com.martialartssystem.service.progression.impl;

import com.martialartssystem.dto.progression.TrialRequestDto;
import com.martialartssystem.dto.progression.TrialRequestForm;
import com.martialartssystem.dto.progression.TrialRequestPrefillDto;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.TrialRequest;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.TrialRequestRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.service.progression.TrialRequestService;
import com.martialartssystem.util.CodeGeneratorUtil;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TrialRequestServiceImpl implements TrialRequestService {

    private static final String DEFAULT_CONVERTED_PASSWORD = "Password@123";

    private final TrialRequestRepository trialRequestRepository;
    private final MartialArtRepository martialArtRepository;
    private final ClassSessionRepository classSessionRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public TrialRequestServiceImpl(
            TrialRequestRepository trialRequestRepository,
            MartialArtRepository martialArtRepository,
            ClassSessionRepository classSessionRepository,
            StaffProfileRepository staffProfileRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            StudentProfileRepository studentProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.trialRequestRepository = trialRequestRepository;
        this.martialArtRepository = martialArtRepository;
        this.classSessionRepository = classSessionRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public TrialRequestPrefillDto getPrefillForUser(Long userId) {
        if (userId == null) {
            return TrialRequestPrefillDto.guest();
        }
        return userRepository.findById(userId)
                .map(user -> {
                    String phone = trimToNull(user.getPhone());
                    return new TrialRequestPrefillDto(
                            true,
                            user.getFullName(),
                            phone,
                            user.getEmail(),
                            phone != null
                    );
                })
                .orElseGet(TrialRequestPrefillDto::guest);
    }

    @Override
    @Transactional
    public Long submitPublicRequest(TrialRequestForm form) {
        return submitPublicRequest(form, null);
    }

    @Override
    @Transactional
    public Long submitPublicRequest(TrialRequestForm form, Long authenticatedUserId) {
        MartialArt martialArt = martialArtRepository.findById(form.getMartialArtId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bộ môn võ đã chọn."));
        if (!martialArt.isActive()) {
            throw new BusinessRuleException("MARTIAL_ART_INACTIVE", "Bộ môn võ này hiện đang tạm ngưng tiếp nhận học thử.");
        }

        String resolvedFullName;
        String resolvedPhone;
        String resolvedEmail;

        if (authenticatedUserId != null) {
            // ADR-006: Khi đã đăng nhập, luôn lấy họ tên, email và SĐT (nếu tài khoản đã có) trực tiếp từ DB
            User account = userRepository.findById(authenticatedUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", authenticatedUserId));
            resolvedFullName = account.getFullName().trim();
            resolvedEmail = trimToNull(account.getEmail());
            String accountPhone = trimToNull(account.getPhone());
            resolvedPhone = accountPhone != null ? accountPhone : trimToNull(form.getPhone());
            if (resolvedPhone == null) {
                throw new BusinessRuleException("PHONE_REQUIRED", "Vui lòng nhập số điện thoại liên hệ.");
            }
        } else {
            resolvedFullName = form.getFullName().trim();
            resolvedPhone = form.getPhone().trim();
            resolvedEmail = trimToNull(form.getEmail());
        }

        TrialRequest request = new TrialRequest(
                resolvedFullName,
                resolvedPhone,
                martialArt
        );
        request.setEmail(resolvedEmail);
        request.setPreferredScheduleNote(trimToNull(form.getPreferredScheduleNote()));
        request.setStatus(TrialRequestStatus.NEW);

        return trialRequestRepository.save(request).getId();
    }

    @Override
    public List<TrialRequestDto> findAll(TrialRequestStatus status) {
        List<TrialRequest> list = status != null
                ? trialRequestRepository.findByStatusWithDetails(status)
                : trialRequestRepository.findAllWithDetails();
        return list.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public void markContacted(Long requestId, Long staffUserId, String note) {
        TrialRequest request = getOrThrow(requestId);
        if (request.getStatus() != TrialRequestStatus.NEW) {
            throw new BusinessRuleException(
                    "INVALID_TRIAL_STATUS",
                    "Chỉ có thể đánh dấu Đã liên hệ cho yêu cầu đang ở trạng thái Mới tiếp nhận."
            );
        }
        request.setStatus(TrialRequestStatus.CONTACTED);
        assignStaffIfPresent(request, staffUserId);
        updateNoteIfProvided(request, note);
        trialRequestRepository.save(request);
    }

    @Override
    @Transactional
    public void scheduleSession(Long requestId, Long classSessionId, Long staffUserId, String note) {
        TrialRequest request = getOrThrow(requestId);
        if (request.getStatus() == TrialRequestStatus.NEW) {
            throw new BusinessRuleException(
                    "TRIAL_NOT_CONTACTED",
                    "Vui lòng đánh dấu Đã liên hệ tư vấn trước khi xếp buổi học thử."
            );
        }
        if (request.getStatus() != TrialRequestStatus.CONTACTED
                && request.getStatus() != TrialRequestStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "INVALID_TRIAL_STATUS",
                    "Không thể xếp buổi học thử cho yêu cầu đã chuyển đổi hoặc đã hủy."
            );
        }
        ClassSession session = classSessionRepository.findByIdWithDetails(classSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học để xếp lịch học thử."));
        if (session.getStatus() != ClassSessionStatus.SCHEDULED) {
            throw new BusinessRuleException("SESSION_NOT_SCHEDULED", "Buổi học được chọn không còn ở trạng thái Đã lên lịch.");
        }
        LocalDateTime sessionStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (!sessionStart.isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException(
                    "SESSION_ALREADY_STARTED",
                    "Không thể xếp buổi học thử vào buổi học đã bắt đầu hoặc đã diễn ra."
            );
        }
        if (!session.getMartialClass().getMartialArt().getId().equals(request.getMartialArt().getId())) {
            throw new BusinessRuleException(
                    "MARTIAL_ART_MISMATCH",
                    "Buổi học thử phải thuộc đúng bộ môn " + request.getMartialArt().getName() + "."
            );
        }

        request.setScheduledSession(session);
        request.setStatus(TrialRequestStatus.SCHEDULED);
        assignStaffIfPresent(request, staffUserId);
        updateNoteIfProvided(request, note);
        trialRequestRepository.save(request);
    }

    @Override
    @Transactional
    public String convertToStudent(Long requestId, Long staffUserId) {
        TrialRequest request = getOrThrow(requestId);
        if (request.getStatus() == TrialRequestStatus.CONVERTED) {
            throw new BusinessRuleException("ALREADY_CONVERTED", "Yêu cầu học thử này đã được chuyển đổi thành học viên.");
        }
        if (request.getStatus() == TrialRequestStatus.CANCELLED) {
            throw new BusinessRuleException("TRIAL_CANCELLED", "Không thể chuyển đổi yêu cầu học thử đã hủy.");
        }
        if (request.getStatus() != TrialRequestStatus.SCHEDULED) {
            throw new BusinessRuleException(
                    "TRIAL_NOT_SCHEDULED",
                    "Vui lòng liên hệ tư vấn và xếp buổi học thử trước khi chuyển thành Học viên chính thức."
            );
        }

        String resolvedEmail = resolveEmailForStudent(request);
        Optional<User> existingUserOpt = userRepository.findByEmailIgnoreCaseWithRoles(resolvedEmail);
        if (existingUserOpt.isPresent() && existingUserOpt.get().getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "EXISTING_USER_INACTIVE",
                    "Tài khoản gắn với email " + resolvedEmail + " hiện đang bị khóa hoặc ngừng hoạt động, không thể chuyển đổi."
            );
        }

        final User targetUser = existingUserOpt.orElseGet(() -> {
            User created = new User(
                    resolvedEmail,
                    passwordEncoder.encode(DEFAULT_CONVERTED_PASSWORD),
                    request.getFullName()
            );
            created.setPhone(request.getPhone());
            return userRepository.save(created);
        });

        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT)
                .orElseThrow(() -> new BusinessRuleException("ROLE_NOT_FOUND", "Chưa khởi tạo vai trò Học viên trong hệ thống."));
        if (!userRoleRepository.existsByIdUserIdAndRoleCode(targetUser.getId(), RoleCode.ROLE_STUDENT)) {
            userRoleRepository.save(new UserRole(targetUser, studentRole));
        }

        StudentProfile studentProfile = studentProfileRepository.findByUserId(targetUser.getId())
                .orElseGet(() -> {
                    String studentCode = generateUniqueStudentCode();
                    return studentProfileRepository.save(
                            new StudentProfile(targetUser, studentCode, LocalDate.now())
                    );
                });

        request.setStatus(TrialRequestStatus.CONVERTED);
        assignStaffIfPresent(request, staffUserId);
        trialRequestRepository.save(request);

        return studentProfile.getStudentCode() + " (" + targetUser.getEmail() + ")";
    }

    @Override
    @Transactional
    public void cancel(Long requestId, Long staffUserId, String note) {
        TrialRequest request = getOrThrow(requestId);
        if (request.getStatus() == TrialRequestStatus.CONVERTED) {
            throw new BusinessRuleException("ALREADY_CONVERTED", "Không thể hủy yêu cầu học thử đã chuyển thành học viên.");
        }
        request.setStatus(TrialRequestStatus.CANCELLED);
        assignStaffIfPresent(request, staffUserId);
        updateNoteIfProvided(request, note);
        trialRequestRepository.save(request);
    }

    private TrialRequest getOrThrow(Long requestId) {
        return trialRequestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu học thử mã #" + requestId + "."));
    }

    private void assignStaffIfPresent(TrialRequest request, Long staffUserId) {
        if (staffUserId == null) {
            return;
        }
        Optional<StaffProfile> staffProfile = staffProfileRepository.findByUserId(staffUserId);
        staffProfile.ifPresent(request::setAssignedStaff);
    }

    private void updateNoteIfProvided(TrialRequest request, String note) {
        String clean = trimToNull(note);
        if (clean != null) {
            request.setNote(clean);
        }
    }

    private String resolveEmailForStudent(TrialRequest request) {
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            return request.getEmail().trim().toLowerCase();
        }
        String digits = request.getPhone().replaceAll("\\D", "");
        String candidate = "trial." + digits + "@lacviet.vn";
        int suffix = 1;
        while (userRepository.existsByEmailIgnoreCase(candidate)) {
            candidate = "trial." + digits + "." + suffix++ + "@lacviet.vn";
        }
        return candidate;
    }

    private String generateUniqueStudentCode() {
        long seq = studentProfileRepository.count() + 1;
        String code = CodeGeneratorUtil.generateStudentCode(seq);
        while (studentProfileRepository.existsByStudentCode(code)) {
            seq++;
            code = CodeGeneratorUtil.generateStudentCode(seq);
        }
        return code;
    }

    private TrialRequestDto toDto(TrialRequest tr) {
        ClassSession cs = tr.getScheduledSession();
        return new TrialRequestDto(
                tr.getId(),
                tr.getFullName(),
                tr.getPhone(),
                tr.getEmail(),
                tr.getMartialArt().getId(),
                tr.getMartialArt().getName(),
                cs != null ? cs.getId() : null,
                cs != null ? cs.getMartialClass().getName() : null,
                cs != null ? cs.getSessionDate() : null,
                cs != null ? DateTimeUtil.formatTimeRange(cs.getStartTime(), cs.getEndTime()) : null,
                tr.getPreferredScheduleNote(),
                tr.getStatus(),
                tr.getAssignedStaff() != null ? tr.getAssignedStaff().getUser().getFullName() : null,
                tr.getNote(),
                tr.getCreatedAt()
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
