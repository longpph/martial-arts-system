package com.martialartssystem.security;

import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.TrialRequest;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.TrialRequestRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthAndSecurityIntegrationTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private InstructorProfileRepository instructorProfileRepository;

    @Autowired
    private StaffProfileRepository staffProfileRepository;

    @Autowired
    private MartialArtRepository martialArtRepository;

    @Autowired
    private TuitionPackageRepository tuitionPackageRepository;

    @Autowired
    private TrialRequestRepository trialRequestRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUpRoles() {
        for (RoleCode code : RoleCode.values()) {
            roleRepository.findByCode(code)
                    .orElseGet(() -> roleRepository.save(new Role(code, code.getDisplayName(), code.getDisplayName())));
        }
    }

    @Test
    void publicPagesShouldBeAccessibleAnonymously() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(content().string(containsString("Trang chủ")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    void protectedRoutesShouldRedirectAnonymousToLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/admin/martial-arts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registerLoginUpdateProfileAndChangePasswordShouldWorkEndToEnd() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyễn Văn Tân")
                        .param("email", "tan.student@lacviet.vn")
                        .param("phone", "0909123456")
                        .param("password", "Secret@123")
                        .param("confirmPassword", "Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        entityManager.flush();
        entityManager.clear();

        User createdUser = userRepository.findByEmailIgnoreCaseWithRoles("tan.student@lacviet.vn").orElseThrow();
        assertThat(createdUser.getUserRoles()).hasSize(1);
        assertThat(createdUser.getUserRoles().iterator().next().getRole().getCode()).isEqualTo(RoleCode.ROLE_STUDENT);

        StudentProfile profile = studentProfileRepository.findByUserId(createdUser.getId()).orElseThrow();
        assertThat(profile.getStudentCode()).startsWith("HV");

        // Đăng ký trùng email phải báo lỗi trên form
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Trùng Email")
                        .param("email", "TAN.STUDENT@lacviet.vn")
                        .param("phone", "0909222333")
                        .param("password", "Secret@123")
                        .param("confirmPassword", "Secret@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "email"));

        // Form Login thành công bằng email + mật khẩu BCrypt -> Học viên vào thẳng Dashboard Võ sinh
        mockMvc.perform(formLogin("/login")
                        .user("email", "tan.student@lacviet.vn")
                        .password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));

        CustomUserDetails principal = new CustomUserDetails(createdUser);

        // Student truy cập /admin/**, /staff/**, /instructor/** đều bị chặn 403 Forbidden
        mockMvc.perform(get("/admin/martial-arts").with(user(principal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/staff/dashboard").with(user(principal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/instructor/dashboard").with(user(principal)))
                .andExpect(status().isForbidden());

        // Student xem /profile và /student/dashboard dùng Portal layout (không chứa Back-office dashboard-shell)
        mockMvc.perform(get("/profile").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/profile"))
                .andExpect(model().attribute("canEditProfile", false))
                .andExpect(content().string(containsString("portal-subnav")))
                .andExpect(content().string(not(containsString("dashboard-shell"))));

        mockMvc.perform(get("/student/dashboard").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/dashboard"))
                .andExpect(content().string(containsString("portal-subnav")))
                .andExpect(content().string(not(containsString("dashboard-shell"))));

        // Student cố gửi POST /profile tự sửa hồ sơ phải bị chặn 403 Forbidden (Mức 1)
        mockMvc.perform(post("/profile")
                        .with(user(principal))
                        .with(csrf())
                        .param("fullName", "Học Viên Tự Sửa Tên")
                        .param("phone", "0909999888")
                        .param("address", "Quận 1, TP.HCM"))
                .andExpect(status().isForbidden());

        User unchangedUser = userRepository.findById(createdUser.getId()).orElseThrow();
        assertThat(unchangedUser.getFullName()).isEqualTo("Nguyễn Văn Tân");

        // Student đổi mật khẩu vẫn hoạt động bình thường
        mockMvc.perform(post("/profile/change-password")
                        .with(user(principal))
                        .with(csrf())
                        .param("currentPassword", "Secret@123")
                        .param("newPassword", "NewSecret@456")
                        .param("confirmPassword", "NewSecret@456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        User passwordChangedUser = userRepository.findById(createdUser.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("NewSecret@456", passwordChangedUser.getPasswordHash())).isTrue();
    }

    @Test
    void sessionShouldSyncImmediatelyWhenProfileNameOrStatusChanges() throws Exception {
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        User instructor = userRepository.save(new User(
                "hlv.sync@lacviet.vn",
                passwordEncoder.encode("Secret@123"),
                "HLV Tên Cũ"
        ));
        userRoleRepository.save(new UserRole(instructor, instructorRole));
        entityManager.flush();
        entityManager.clear();

        // Đăng nhập bằng session thật
        MvcResult loginResult = mockMvc.perform(formLogin("/login")
                        .user("email", "hlv.sync@lacviet.vn")
                        .password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        // Tự cập nhật tên mới trên /profile
        mockMvc.perform(post("/profile")
                        .session(session)
                        .with(csrf())
                        .param("fullName", "HLV Tên Mới Đã Đồng Bộ")
                        .param("phone", "0908111222"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        // Không cần đăng xuất: Sidebar, Topbar (/profile) và Navbar (/) phải hiện tên mới ngay lập tức
        mockMvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HLV Tên Mới Đã Đồng Bộ")))
                .andExpect(content().string(not(containsString("HLV Tên Cũ"))));

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HLV Tên Mới Đã Đồng Bộ")))
                .andExpect(content().string(not(containsString("HLV Tên Cũ"))));

        // Nếu tài khoản bị khóa trong DB, phiên hiện tại phải bị thu hồi ngay ở request kế tiếp
        User lockedUser = userRepository.findById(instructor.getId()).orElseThrow();
        lockedUser.setStatus(UserStatus.LOCKED);
        userRepository.save(lockedUser);
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/profile").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void roleSeparationShouldIsolateBackOfficeFromInstructorAndStudentPortalsAndEnableStaffStudents() throws Exception {
        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();

        User pureAdmin = userRepository.save(new User("pure.admin@lacviet.vn", passwordEncoder.encode("Secret@123"), "Admin Thuần"));
        userRoleRepository.save(new UserRole(pureAdmin, adminRole));

        User adminInstructor = userRepository.save(new User("admin.hlv@lacviet.vn", passwordEncoder.encode("Secret@123"), "Admin Kiêm HLV"));
        userRoleRepository.save(new UserRole(adminInstructor, adminRole));
        userRoleRepository.save(new UserRole(adminInstructor, instructorRole));
        instructorProfileRepository.save(new InstructorProfile(adminInstructor, "HLV-DUAL-01"));

        User pureInstructor = userRepository.save(new User("pure.hlv@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Thuần"));
        userRoleRepository.save(new UserRole(pureInstructor, instructorRole));
        instructorProfileRepository.save(new InstructorProfile(pureInstructor, "HLV-PURE-01"));

        User pureStaff = userRepository.save(new User("pure.staff@lacviet.vn", passwordEncoder.encode("Secret@123"), "Lễ Tân Thuần"));
        userRoleRepository.save(new UserRole(pureStaff, staffRole));
        staffProfileRepository.save(new StaffProfile(pureStaff, "NV-PURE-01", StaffPosition.RECEPTIONIST, LocalDate.now()));

        User student = userRepository.save(new User("hv.adr015@lacviet.vn", passwordEncoder.encode("Secret@123"), "Võ Sinh ADR015"));
        userRoleRepository.save(new UserRole(student, studentRole));
        studentProfileRepository.save(new StudentProfile(student, "HV-ADR015", LocalDate.now()));

        entityManager.flush();
        entityManager.clear();

        // Kiểm tra điều hướng sau đăng nhập theo vai trò
        mockMvc.perform(formLogin("/login").user("email", "pure.admin@lacviet.vn").password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        mockMvc.perform(formLogin("/login").user("email", "pure.staff@lacviet.vn").password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/dashboard"));

        mockMvc.perform(formLogin("/login").user("email", "pure.hlv@lacviet.vn").password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/instructor/dashboard"));

        mockMvc.perform(formLogin("/login").user("email", "hv.adr015@lacviet.vn").password("Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));

        CustomUserDetails pureAdminPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(pureAdmin.getId()).orElseThrow());
        CustomUserDetails adminInstructorPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(adminInstructor.getId()).orElseThrow());
        CustomUserDetails pureInstructorPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(pureInstructor.getId()).orElseThrow());
        CustomUserDetails pureStaffPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(pureStaff.getId()).orElseThrow());

        // Admin thuần KHÔNG vào được Cổng HLV (/instructor/**) và Cổng Võ sinh (/student/**)
        mockMvc.perform(get("/instructor/dashboard").with(user(pureAdminPrincipal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/student/dashboard").with(user(pureAdminPrincipal)))
                .andExpect(status().isForbidden());

        // Admin kiêm HLV vào được cả Back-office Dashboard lẫn Cổng HLV (Portal layout)
        mockMvc.perform(get("/admin/dashboard").with(user(adminInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("dashboard-shell")));
        mockMvc.perform(get("/instructor/dashboard").with(user(adminInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("portal-subnav")))
                .andExpect(content().string(not(containsString("dashboard-shell"))));

        // HLV thuần không vào được Back-office (/admin/**, /staff/**), dùng Portal layout ở /instructor/**
        mockMvc.perform(get("/admin/dashboard").with(user(pureInstructorPrincipal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/staff/dashboard").with(user(pureInstructorPrincipal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/instructor/dashboard").with(user(pureInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("portal-subnav")))
                .andExpect(content().string(not(containsString("dashboard-shell"))));

        // Lễ tân (ADR-015) xem & cập nhật hồ sơ Học viên tại /staff/students/**
        mockMvc.perform(get("/staff/students").with(user(pureStaffPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/students"))
                .andExpect(content().string(containsString("HV-ADR015")));

        mockMvc.perform(post("/staff/students/" + student.getId() + "/profile")
                        .with(user(pureStaffPrincipal))
                        .with(csrf())
                        .param("fullName", "Võ Sinh Đã Cập Nhật Qua Lễ Tân")
                        .param("phone", "0909888777")
                        .param("guardianName", "Phụ Huynh Mẫu")
                        .param("guardianPhone", "0908111333")
                        .param("heightCm", "168.5")
                        .param("weightKg", "60.0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/students/" + student.getId()));

        User updatedStudent = userRepository.findById(student.getId()).orElseThrow();
        assertThat(updatedStudent.getFullName()).isEqualTo("Võ Sinh Đã Cập Nhật Qua Lễ Tân");
        assertThat(studentProfileRepository.findByUserId(student.getId()).orElseThrow().getGuardianName())
                .isEqualTo("Phụ Huynh Mẫu");
    }

    @Test
    void savedRequestCrossRoleTrialPrefillAndPackagesRegistrationShouldRouteCleanly() throws Exception {
        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();
        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();

        User student = new User("nav.student@lacviet.vn", passwordEncoder.encode("Secret@123"), "Nguyễn Minh Võ");
        student.setPhone("0907123456");
        student = userRepository.save(student);
        userRoleRepository.save(new UserRole(student, studentRole));
        studentProfileRepository.save(new StudentProfile(student, "HV-NAV-01", LocalDate.now()));

        User staff = userRepository.save(new User("nav.staff@lacviet.vn", passwordEncoder.encode("Secret@123"), "Lễ Tân Điều Hướng"));
        userRoleRepository.save(new UserRole(staff, staffRole));
        staffProfileRepository.save(new StaffProfile(staff, "NV-NAV-01", StaffPosition.RECEPTIONIST, LocalDate.now()));

        MartialArt art = martialArtRepository.save(new MartialArt("TKD-NAV", "Taekwondo Nav", true));
        TuitionPackage pkg = new TuitionPackage("PKG-NAV-1M", "Gói Tháng Nav", PackageType.GROUP_MONTHLY, BigDecimal.valueOf(850000));
        pkg.setMartialArt(art);
        pkg.setDurationDays(30);
        pkg = tuitionPackageRepository.save(pkg);

        entityManager.flush();
        entityManager.clear();

        // 1. SavedRequest chéo vai trò: ẩn danh vào /admin/dashboard -> chuyển /login -> đăng nhập bằng STUDENT
        // Phải bỏ qua SavedRequest /admin/dashboard và vào thẳng /student/dashboard (tránh 403)
        MvcResult unauthAdminResult = mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) unauthAdminResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "nav.student@lacviet.vn")
                        .param("password", "Secret@123")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));

        CustomUserDetails studentPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(student.getId()).orElseThrow());
        CustomUserDetails staffPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(staff.getId()).orElseThrow());

        // 2. Học thử: Guest nhận form trống; User đăng nhập được điền sẵn & khóa, POST giả mạo không đổi được thông tin tài khoản
        mockMvc.perform(get("/trial-requests/new"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("accountLocked", false))
                .andExpect(model().attribute("phoneLocked", false));

        mockMvc.perform(get("/trial-requests/new").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("accountLocked", true))
                .andExpect(model().attribute("phoneLocked", true))
                .andExpect(content().string(containsString("Nguyễn Minh Võ")))
                .andExpect(content().string(containsString("0907123456")))
                .andExpect(content().string(containsString("nav.student@lacviet.vn")))
                .andExpect(content().string(containsString("readonly=\"readonly\"")));

        mockMvc.perform(post("/trial-requests")
                        .with(user(studentPrincipal))
                        .with(csrf())
                        .param("fullName", "Tên Giả Mạo")
                        .param("phone", "0999888777")
                        .param("email", "fake@example.com")
                        .param("martialArtId", String.valueOf(art.getId()))
                        .param("preferredScheduleNote", "Tối 2-4-6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/trial-requests/new"));

        List<TrialRequest> trials = trialRequestRepository.findAllWithDetails();
        assertThat(trials).anySatisfy(tr -> {
            assertThat(tr.getFullName()).isEqualTo("Nguyễn Minh Võ");
            assertThat(tr.getPhone()).isEqualTo("0907123456");
            assertThat(tr.getEmail()).isEqualTo("nav.student@lacviet.vn");
            assertThat(tr.getMartialArt().getId()).isEqualTo(art.getId());
        });

        // 3. Trang /packages: Guest thấy nút Đăng ký học -> /login; Student thấy nút -> /student/enrollments?packageId=...
        mockMvc.perform(get("/packages"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đăng ký học")))
                .andExpect(content().string(containsString("href=\"/login\"")));

        mockMvc.perform(get("/packages").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/student/enrollments?packageId=" + pkg.getId() + "\"")));

        mockMvc.perform(get("/student/enrollments").param("packageId", String.valueOf(pkg.getId())).with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/enrollments"));

        // Staff thuần trên /packages trỏ sang /staff/enrollments/new (không dính 403 /student/enrollments)
        mockMvc.perform(get("/packages").with(user(staffPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/staff/enrollments/new?packageId=" + pkg.getId() + "\"")))
                .andExpect(content().string(not(containsString("href=\"/student/enrollments"))));
    }

    @Test
    void accountValidationShouldEnforceStrictEmailPasswordPhoneNameAndBirthDate() throws Exception {
        // 1. Chặn email viết bừa không có tên miền mở rộng (abc@xyz), tên chứa số, SĐT sai định dạng và mật khẩu yếu
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyen 123")
                        .param("email", "abc@xyz")
                        .param("phone", "0123456789")
                        .param("password", "password123")
                        .param("confirmPassword", "password123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "fullName", "email", "phone", "password"));

        // 2. Chặn mật khẩu thiếu ký tự đặc biệt hoặc chứa khoảng trắng, và chặn để trống SĐT khi đăng ký
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyễn Minh Khôi")
                        .param("email", "a..b@gmail.com")
                        .param("phone", "")
                        .param("password", "Password123")
                        .param("confirmPassword", "Password123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "email", "phone", "password"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Nguyễn Minh Khôi")
                        .param("email", "khoi.valid@lacviet.vn")
                        .param("phone", "0909333444")
                        .param("password", "Pass @123")
                        .param("confirmPassword", "Pass @123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "password"));

        // 3. Tự động trim khoảng trắng thừa ở họ tên, email, SĐT và chấp nhận mật khẩu mạnh chuẩn
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "  Nguyễn Minh Khôi  ")
                        .param("email", "  khoi.valid@lacviet.vn  ")
                        .param("phone", "  +84909333444  ")
                        .param("password", "Strong@123")
                        .param("confirmPassword", "Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User registered = userRepository.findByEmailIgnoreCaseWithRoles("khoi.valid@lacviet.vn").orElseThrow();
        assertThat(registered.getFullName()).isEqualTo("Nguyễn Minh Khôi");
        assertThat(registered.getPhone()).isEqualTo("+84909333444");

        // 4. Chặn mật khẩu mới yếu trên /profile/change-password
        CustomUserDetails studentPrincipal = new CustomUserDetails(registered);
        mockMvc.perform(post("/profile/change-password")
                        .with(user(studentPrincipal))
                        .with(csrf())
                        .param("currentPassword", "Strong@123")
                        .param("newPassword", "12345678")
                        .param("confirmPassword", "12345678"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/profile"))
                .andExpect(model().attributeHasFieldErrors("passwordForm", "newPassword"));

        // 5. Chặn ngày sinh bất hợp lý (dưới 4 tuổi hoặc trên 100 tuổi) trên /profile
        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
        User staff = userRepository.save(new User(
                "staff.validate@lacviet.vn", passwordEncoder.encode("Strong@123"), "Lễ Tân Kiểm Tra"));
        userRoleRepository.save(new UserRole(staff, staffRole));
        entityManager.flush();
        entityManager.clear();

        User reloadedStaff = userRepository.findByIdWithRoles(staff.getId()).orElseThrow();
        CustomUserDetails staffPrincipal = new CustomUserDetails(reloadedStaff);

        mockMvc.perform(post("/profile")
                        .with(user(staffPrincipal))
                        .with(csrf())
                        .param("fullName", "Lễ Tân Kiểm Tra")
                        .param("phone", "0908777666")
                        .param("dateOfBirth", LocalDate.now().minusYears(2).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/profile"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "dateOfBirth"));

        mockMvc.perform(post("/profile")
                        .with(user(staffPrincipal))
                        .with(csrf())
                        .param("fullName", "Lễ Tân Kiểm Tra")
                        .param("phone", "0908777666")
                        .param("dateOfBirth", LocalDate.now().minusYears(105).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/profile"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "dateOfBirth"));
    }

    @Test
    void errorHandlingShouldReturnProperHttpStatusesWithoutUnexpected500() throws Exception {
        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        User admin = userRepository.save(new User(
                "admin.err@lacviet.vn", passwordEncoder.encode("Strong@123"), "Quản Trị Lỗi"));
        userRoleRepository.save(new UserRole(admin, adminRole));
        entityManager.flush();
        entityManager.clear();

        CustomUserDetails adminPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(admin.getId()).orElseThrow());

        // 1. Tham số đường dẫn / bộ lọc sai kiểu -> HTTP 400 (không còn 500) & hiển thị đúng mã 400 trên UI
        mockMvc.perform(get("/martial-arts/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/500"))
                .andExpect(model().attribute("errorStatus", 400))
                .andExpect(content().string(containsString(">400<")));

        mockMvc.perform(get("/admin/promotions").param("status", "INVALID").with(user(adminPrincipal)))
                .andExpect(status().isBadRequest())
                .andExpect(model().attribute("errorStatus", 400));

        mockMvc.perform(get("/admin/sessions").param("fromDate", "not-a-date").with(user(adminPrincipal)))
                .andExpect(status().isBadRequest())
                .andExpect(model().attribute("errorStatus", 400));

        // 2. API sai kiểu hoặc thiếu param bắt buộc -> HTTP 400 JSON
        mockMvc.perform(get("/api/v1/instructors/abc/available-slots")
                        .param("date", LocalDate.now().plusDays(1).toString())
                        .with(user(adminPrincipal)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("INVALID_PARAMETER")));

        mockMvc.perform(get("/api/v1/instructors/1/available-slots").with(user(adminPrincipal)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("MISSING_PARAMETER")));

        // 3. Gọi GET vào endpoint chỉ hỗ trợ POST -> HTTP 405 Method Not Allowed (không còn 500)
        mockMvc.perform(get("/admin/martial-arts/1/toggle-active").with(user(adminPrincipal)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(view().name("error/500"))
                .andExpect(model().attribute("errorStatus", 405))
                .andExpect(content().string(containsString(">405<")));

        // 4. Guest gọi API cần xác thực -> HTTP 401 JSON thay vì 302 redirect HTML
        mockMvc.perform(get("/api/v1/admin/reports/revenue"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("UNAUTHORIZED")));

        // 5. Truy cập trực tiếp các trang /error/* trả đúng mã 403 / 404 / 500
        mockMvc.perform(get("/error/403"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
        mockMvc.perform(get("/error/404"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
        mockMvc.perform(get("/error/500"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"));

        // 6. Đường dẫn lạ hoặc ID không tồn tại -> HTTP 404
        mockMvc.perform(get("/khong-ton-tai-xyz").with(user(adminPrincipal)))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
        mockMvc.perform(get("/martial-arts/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void adminShouldLockAndUnlockStudentAndInstructorAccountsWhilePreventingSelfLockout() throws Exception {
        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();

        User admin = userRepository.save(new User("admin.status@lacviet.vn", passwordEncoder.encode("Secret@123"), "Quản Trị Status"));
        userRoleRepository.save(new UserRole(admin, adminRole));

        User instructor = userRepository.save(new User("hlv.status@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Status"));
        userRoleRepository.save(new UserRole(instructor, instructorRole));
        instructorProfileRepository.save(new InstructorProfile(instructor, "HLV-ST-01"));

        User student = userRepository.save(new User("hv.status@lacviet.vn", passwordEncoder.encode("Secret@123"), "HV Status"));
        userRoleRepository.save(new UserRole(student, studentRole));
        studentProfileRepository.save(new StudentProfile(student, "HV-ST-01", LocalDate.now()));

        entityManager.flush();
        entityManager.clear();

        CustomUserDetails adminPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("admin.status@lacviet.vn").orElseThrow());

        // 1. Admin khóa & mở khóa thành công tài khoản Học viên và HLV
        mockMvc.perform(post("/admin/users/" + student.getId() + "/status")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("status", "LOCKED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/" + student.getId()))
                .andExpect(flash().attributeExists("successMessage"));
        assertThat(userRepository.findById(student.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.LOCKED);

        mockMvc.perform(post("/admin/users/" + instructor.getId() + "/status")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("status", "INACTIVE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"));
        assertThat(userRepository.findById(instructor.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.INACTIVE);

        mockMvc.perform(post("/admin/users/" + student.getId() + "/status")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("status", "ACTIVE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"));
        assertThat(userRepository.findById(student.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.ACTIVE);

        // 2. Chặn Admin tự khóa chính mình
        mockMvc.perform(post("/admin/users/" + admin.getId() + "/status")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("status", "LOCKED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.findById(admin.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
