package com.martialartssystem.service.iam.impl;

import com.martialartssystem.dto.auth.ChangePasswordForm;
import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.dto.iam.UserBeltSummaryDto;
import com.martialartssystem.dto.iam.UserProfileViewDto;
import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.iam.ProfileService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ProfileServiceImpl implements ProfileService {

    private static final String AVATAR_FOLDER = "avatars";

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final UserBeltRepository userBeltRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorageService imageStorageService;

    public ProfileServiceImpl(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            InstructorProfileRepository instructorProfileRepository,
            StaffProfileRepository staffProfileRepository,
            UserBeltRepository userBeltRepository,
            PasswordEncoder passwordEncoder,
            ImageStorageService imageStorageService
    ) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.userBeltRepository = userBeltRepository;
        this.passwordEncoder = passwordEncoder;
        this.imageStorageService = imageStorageService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileViewDto getProfileView(Long userId) {
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        List<RoleCode> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getCode())
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .toList();

        Optional<StudentProfile> studentOpt = roles.contains(RoleCode.ROLE_STUDENT)
                ? studentProfileRepository.findByUserId(userId)
                : Optional.empty();
        Optional<InstructorProfile> instructorOpt = roles.contains(RoleCode.ROLE_INSTRUCTOR)
                ? instructorProfileRepository.findByUserId(userId)
                : Optional.empty();
        Optional<StaffProfile> staffOpt = roles.contains(RoleCode.ROLE_STAFF)
                ? staffProfileRepository.findByUserId(userId)
                : Optional.empty();

        List<UserBeltSummaryDto> currentBelts = userBeltRepository.findCurrentBeltsByUserId(userId).stream()
                .map(ub -> new UserBeltSummaryDto(
                        ub.getBeltRank().getMartialArt().getName(),
                        ub.getBeltRank().getName(),
                        ub.getBeltRank().getColorHex(),
                        ub.getAchievedDate(),
                        ub.getCertificateCode(),
                        ub.isCurrent()
                ))
                .toList();

        return new UserProfileViewDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getDateOfBirth(),
                user.getGender(),
                user.getAddress(),
                user.getAuthProvider(),
                user.getStatus(),
                roles,
                studentOpt.isPresent(),
                studentOpt.map(StudentProfile::getStudentCode).orElse(null),
                studentOpt.map(StudentProfile::getJoinedDate).orElse(null),
                studentOpt.map(StudentProfile::getHeightCm).orElse(null),
                studentOpt.map(StudentProfile::getWeightKg).orElse(null),
                studentOpt.map(StudentProfile::getMedicalNotes).orElse(null),
                studentOpt.map(StudentProfile::getGuardianName).orElse(null),
                studentOpt.map(StudentProfile::getGuardianPhone).orElse(null),
                instructorOpt.isPresent(),
                instructorOpt.map(InstructorProfile::getInstructorCode).orElse(null),
                instructorOpt.map(InstructorProfile::getYearsOfExperience).orElse(null),
                instructorOpt.map(InstructorProfile::getPrivateHourlyRate).orElse(null),
                staffOpt.isPresent(),
                staffOpt.map(StaffProfile::getStaffCode).orElse(null),
                staffOpt.map(StaffProfile::getPosition).orElse(null),
                staffOpt.map(StaffProfile::getWorkShift).orElse(null),
                currentBelts
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileUpdateForm buildUpdateForm(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        form.setDateOfBirth(user.getDateOfBirth());
        form.setGender(user.getGender());
        form.setAddress(user.getAddress());

        studentProfileRepository.findByUserId(userId).ifPresent(sp -> {
            form.setHeightCm(sp.getHeightCm());
            form.setWeightKg(sp.getWeightKg());
            form.setMedicalNotes(sp.getMedicalNotes());
            form.setGuardianName(sp.getGuardianName());
            form.setGuardianPhone(sp.getGuardianPhone());
        });

        instructorProfileRepository.findByUserId(userId).ifPresent(ip -> form.setInstructorBio(ip.getBio()));

        return form;
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, ProfileUpdateForm form) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        // Chỉ sao chép tường minh các trường người dùng được phép tự cập nhật (ADR-006)
        user.setFullName(form.getFullName().trim());
        user.setPhone(blankToNull(form.getPhone()));
        user.setDateOfBirth(form.getDateOfBirth());
        user.setGender(form.getGender());
        user.setAddress(blankToNull(form.getAddress()));
        userRepository.save(user);

        studentProfileRepository.findByUserId(userId).ifPresent(sp -> {
            sp.setHeightCm(form.getHeightCm());
            sp.setWeightKg(form.getWeightKg());
            sp.setMedicalNotes(blankToNull(form.getMedicalNotes()));
            sp.setGuardianName(blankToNull(form.getGuardianName()));
            sp.setGuardianPhone(blankToNull(form.getGuardianPhone()));
            studentProfileRepository.save(sp);
        });

        // Chỉ cập nhật tiểu sử HLV khi form có gửi trường instructorBio (tránh ghi đè từ form không có field này)
        if (form.getInstructorBio() != null) {
            instructorProfileRepository.findByUserId(userId).ifPresent(ip -> {
                ip.setBio(blankToNull(form.getInstructorBio()));
                instructorProfileRepository.save(ip);
            });
        }
    }

    @Override
    @Transactional
    public void updateAvatar(Long userId, MultipartFile avatarFile) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));
        String oldAvatar = user.getAvatarUrl();
        String newAvatar = imageStorageService.storeImage(avatarFile, AVATAR_FOLDER, "user-" + userId);
        registerImageCleanup(oldAvatar, newAvatar);
        user.setAvatarUrl(newAvatar);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void removeAvatar(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));
        String oldAvatar = user.getAvatarUrl();
        if (oldAvatar != null) {
            user.setAvatarUrl(null);
            userRepository.save(user);
            registerImageCleanup(oldAvatar, null);
        }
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

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordForm form) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản", userId));

        if (user.getAuthProvider() != AuthProvider.LOCAL || user.getPasswordHash() == null) {
            throw new BusinessRuleException("OAUTH_PASSWORD_UNSUPPORTED",
                    "Tài khoản đăng nhập qua mạng xã hội không hỗ trợ đổi mật khẩu trực tiếp tại đây.");
        }
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("CURRENT_PASSWORD_INVALID", "Mật khẩu hiện tại không chính xác.");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessRuleException("PASSWORD_MISMATCH", "Mật khẩu xác nhận không khớp.");
        }
        if (passwordEncoder.matches(form.getNewPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("PASSWORD_UNCHANGED", "Mật khẩu mới phải khác mật khẩu hiện tại.");
        }

        user.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
