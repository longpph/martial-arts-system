package com.martialartssystem.service.iam.impl;

import com.martialartssystem.dto.auth.RegisterForm;
import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.service.iam.AuthService;
import com.martialartssystem.util.CodeGeneratorUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            StudentProfileRepository studentProfileRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User registerStudent(RegisterForm form) {
        String normalizedEmail = form.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("EMAIL_EXISTS", "Email này đã được đăng ký trong hệ thống.");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessRuleException("PASSWORD_MISMATCH", "Mật khẩu xác nhận không khớp.");
        }

        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("Vai trò mặc định Học viên chưa được khởi tạo."));

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setFullName(form.getFullName().trim());
        user.setPhone(blankToNull(form.getPhone()));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setStatus(UserStatus.ACTIVE);
        User savedUser = userRepository.save(user);

        UserRole savedUserRole = userRoleRepository.save(new UserRole(savedUser, studentRole));
        savedUser.getUserRoles().add(savedUserRole);

        StudentProfile studentProfile = new StudentProfile(
                savedUser,
                generateUniqueStudentCode(),
                LocalDate.now()
        );
        studentProfileRepository.save(studentProfile);

        return savedUser;
    }

    private String generateUniqueStudentCode() {
        long nextSeq = studentProfileRepository.count() + 1;
        String candidate = CodeGeneratorUtil.generateStudentCode(nextSeq);
        while (studentProfileRepository.existsByStudentCode(candidate)) {
            nextSeq++;
            candidate = CodeGeneratorUtil.generateStudentCode(nextSeq);
        }
        return candidate;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
