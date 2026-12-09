package com.martialartssystem.catalog;

import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.security.CustomUserDetails;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Sprint1AdminAndPublicIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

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
    private MartialArtRepository martialArtRepository;

    @Autowired
    private BeltRankRepository beltRankRepository;

    @Autowired
    private TrainingRoomRepository trainingRoomRepository;

    @Autowired
    private TuitionPackageRepository tuitionPackageRepository;

    @Autowired
    private UserBeltRepository userBeltRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private CustomUserDetails adminPrincipal;

    @BeforeEach
    void setUpAdmin() {
        for (RoleCode code : RoleCode.values()) {
            roleRepository.findByCode(code)
                    .orElseGet(() -> roleRepository.save(new Role(code, code.getDisplayName(), code.getDisplayName())));
        }
        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        User admin = userRepository.save(new User("admin.test@lacviet.vn", passwordEncoder.encode("Admin@123"), "Admin Test"));
        UserRole ur = userRoleRepository.save(new UserRole(admin, adminRole));
        admin.getUserRoles().add(ur);
        entityManager.flush();
        entityManager.clear();
        adminPrincipal = new CustomUserDetails(userRepository.findByIdWithRoles(admin.getId()).orElseThrow());
    }

    @Test
    void adminCatalogCrudShouldEnforceBeltSystemAndPackageRules() throws Exception {
        // 1. Tạo môn có đai (Taekwondo) và môn không đai (Boxing)
        mockMvc.perform(post("/admin/martial-arts")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("code", "TKD")
                        .param("name", "Taekwondo")
                        .param("hasBeltSystem", "true")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/martial-arts"));

        mockMvc.perform(post("/admin/martial-arts")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("code", "BOXING")
                        .param("name", "Boxing")
                        .param("hasBeltSystem", "false")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        MartialArt tkd = martialArtRepository.findByCodeIgnoreCase("TKD").orElseThrow();
        MartialArt boxing = martialArtRepository.findByCodeIgnoreCase("BOXING").orElseThrow();

        // 2. Tạo đai cho Taekwondo thành công
        mockMvc.perform(post("/admin/belt-ranks")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("martialArtId", tkd.getId().toString())
                        .param("name", "Đai Trắng")
                        .param("colorHex", "#F8FAFC")
                        .param("levelOrder", "1")
                        .param("minSessionsRequired", "0")
                        .param("minMonthsRequired", "0"))
                .andExpect(status().is3xxRedirection());

        // 3. Chặn tạo đai cho Boxing (has_belt_system = false)
        mockMvc.perform(post("/admin/belt-ranks")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("martialArtId", boxing.getId().toString())
                        .param("name", "Đai Giả")
                        .param("colorHex", "#111827")
                        .param("levelOrder", "1")
                        .param("minSessionsRequired", "0")
                        .param("minMonthsRequired", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/belt-ranks"))
                .andExpect(model().attributeHasFieldErrors("beltRankForm", "martialArtId"));

        // 4. Tạo phòng tập & gói học phí (chặn gói 1-1 thiếu totalSessions)
        mockMvc.perform(post("/admin/rooms")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("code", "FLOOR-A")
                        .param("name", "Sàn Tatami A")
                        .param("roomType", "TATAMI")
                        .param("maxCapacity", "30")
                        .param("status", "ACTIVE"))
                .andExpect(status().is3xxRedirection());
        assertThat(trainingRoomRepository.existsByCodeIgnoreCase("FLOOR-A")).isTrue();

        mockMvc.perform(post("/admin/packages")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("code", "PKG-PT-BAD")
                        .param("name", "Gói 1-1 thiếu số buổi")
                        .param("packageType", "PRIVATE_1ON1")
                        .param("price", "3000000"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("packageForm", "totalSessions"));

        mockMvc.perform(post("/admin/packages")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("code", "PKG-PT-10")
                        .param("name", "Gói 1-1 10 buổi")
                        .param("packageType", "PRIVATE_1ON1")
                        .param("durationDays", "90")
                        .param("totalSessions", "10")
                        .param("price", "4500000")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());
        assertThat(tuitionPackageRepository.existsByCodeIgnoreCase("PKG-PT-10")).isTrue();
    }

    @Test
    void adminMultiRoleUserBeltsAndPublicCatalogPagesShouldWork() throws Exception {
        MartialArt tkd = martialArtRepository.save(new MartialArt("TKD", "Taekwondo", true));
        BeltRank whiteBelt = beltRankRepository.save(new BeltRank(tkd, "Đai Trắng", "#F8FAFC", 1));
        BeltRank yellowBelt = beltRankRepository.save(new BeltRank(tkd, "Đai Vàng", "#EAB308", 2));

        // 1. Tạo tài khoản đa vai trò (INSTRUCTOR + STUDENT) kèm tiểu sử HLV
        mockMvc.perform(post("/admin/users")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("fullName", "Thầy Kiêm Võ Sinh")
                        .param("email", "dual@lacviet.vn")
                        .param("phone", "0905123456")
                        .param("password", "DualPass@123")
                        .param("roleCodes", "ROLE_INSTRUCTOR", "ROLE_STUDENT")
                        .param("yearsOfExperience", "8")
                        .param("privateHourlyRate", "500000")
                        .param("instructorBio", "HLV khởi tạo có 8 năm huấn luyện Taekwondo."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/users/*"));

        entityManager.flush();
        entityManager.clear();

        User dualUser = userRepository.findByEmailIgnoreCaseWithRoles("dual@lacviet.vn").orElseThrow();
        assertThat(dualUser.getUserRoles()).hasSize(2);
        assertThat(studentProfileRepository.existsByUserId(dualUser.getId())).isTrue();
        InstructorProfile instructorProfile = instructorProfileRepository.findByUserId(dualUser.getId()).orElseThrow();
        assertThat(instructorProfile.getBio()).isEqualTo("HLV khởi tạo có 8 năm huấn luyện Taekwondo.");

        // 2. Thêm chuyên môn & chứng chỉ cho HLV
        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/specialties")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("martialArtId", tkd.getId().toString())
                        .param("canTeachGroup", "true")
                        .param("canTeachPrivate", "true"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/certifications")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("martialArtId", tkd.getId().toString())
                        .param("title", "HLV Quốc gia")
                        .param("issuingOrganization", "Liên đoàn Taekwondo VN")
                        .param("issuedDate", "2022-05-01"))
                .andExpect(status().is3xxRedirection());

        // 3. Cấp Đai Trắng rồi Đai Vàng -> chỉ duy nhất Đai Vàng có is_current = true (BR-010)
        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/belts")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("beltRankId", whiteBelt.getId().toString())
                        .param("achievedDate", "2025-01-10")
                        .param("current", "true"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/belts")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("beltRankId", yellowBelt.getId().toString())
                        .param("achievedDate", "2026-01-10")
                        .param("current", "true"))
                .andExpect(status().is3xxRedirection());

        entityManager.flush();
        entityManager.clear();

        List<UserBelt> currentBelts = userBeltRepository.findCurrentBeltsByUserId(dualUser.getId());
        assertThat(currentBelts).hasSize(1);
        assertThat(currentBelts.get(0).getBeltRank().getName()).isEqualTo("Đai Vàng");

        // 3b. Admin gỡ Đai Vàng (đai hiện tại) của HLV -> tự khôi phục Đai Trắng thành is_current = true (BR-010)
        Long yellowBeltRecordId = currentBelts.get(0).getId();
        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/belts/" + yellowBeltRecordId + "/delete")
                        .with(user(adminPrincipal)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/" + dualUser.getId()));

        entityManager.flush();
        entityManager.clear();

        List<UserBelt> remainingCurrentBelts = userBeltRepository.findCurrentBeltsByUserId(dualUser.getId());
        assertThat(remainingCurrentBelts).hasSize(1);
        assertThat(remainingCurrentBelts.get(0).getBeltRank().getName()).isEqualTo("Đai Trắng");

        // 4. Admin cập nhật thông tin cá nhân & hồ sơ học viên cho user
        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/personal-profile")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("fullName", "Thầy Kiêm Võ Sinh Đã Cập Nhật")
                        .param("phone", "0905888999")
                        .param("address", "Quận 3, TP.HCM")
                        .param("heightCm", "174.00")
                        .param("weightKg", "70.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/" + dualUser.getId()));

        User updatedDualUser = userRepository.findById(dualUser.getId()).orElseThrow();
        assertThat(updatedDualUser.getFullName()).isEqualTo("Thầy Kiêm Võ Sinh Đã Cập Nhật");
        assertThat(studentProfileRepository.findByUserId(dualUser.getId()).orElseThrow().getHeightCm())
                .isEqualByComparingTo("174.00");
        // Đảm bảo lưu form thông tin cá nhân không vô tình xóa mất bio của HLV
        assertThat(instructorProfileRepository.findByUserId(dualUser.getId()).orElseThrow().getBio())
                .isEqualTo("HLV khởi tạo có 8 năm huấn luyện Taekwondo.");

        // 4b. Admin cập nhật hồ sơ & tiểu sử HLV trực tiếp tại /admin/users/{id}/instructor-profile
        mockMvc.perform(post("/admin/users/" + dualUser.getId() + "/instructor-profile")
                        .with(user(adminPrincipal)).with(csrf())
                        .param("yearsOfExperience", "10")
                        .param("privateHourlyRate", "550000")
                        .param("acceptingPrivate", "true")
                        .param("bio", "Võ sư 10 năm kinh nghiệm, chuyên đào tạo quyền và đối kháng."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/" + dualUser.getId()));

        InstructorProfile updatedInstructor = instructorProfileRepository.findByUserId(dualUser.getId()).orElseThrow();
        assertThat(updatedInstructor.getYearsOfExperience()).isEqualTo(10);
        assertThat(updatedInstructor.getPrivateHourlyRate()).isEqualByComparingTo("550000");
        assertThat(updatedInstructor.getBio()).isEqualTo("Võ sư 10 năm kinh nghiệm, chuyên đào tạo quyền và đối kháng.");

        // 4c. Admin tải ảnh chân dung công khai HLV (WebP) -> đồng bộ ra /admin/users & /instructors; chặn HLV tự sửa
        MockMultipartFile portraitWebp = new MockMultipartFile(
                "portraitFile", "hlv-portrait.webp", "image/webp", "RIFFwebpdata".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/admin/users/" + dualUser.getId() + "/instructor-portrait")
                        .file(portraitWebp)
                        .with(user(adminPrincipal)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users/" + dualUser.getId()));

        String savedPortraitUrl = instructorProfileRepository.findByUserId(dualUser.getId())
                .orElseThrow().getPortraitUrl();
        assertThat(savedPortraitUrl).startsWith("/uploads/instructors/").endsWith(".webp");

        CustomUserDetails dualPrincipal = new CustomUserDetails(
                userRepository.findByIdWithRoles(dualUser.getId()).orElseThrow());
        mockMvc.perform(multipart("/admin/users/" + dualUser.getId() + "/instructor-portrait")
                        .file(portraitWebp)
                        .with(user(dualPrincipal)).with(csrf()))
                .andExpect(status().isForbidden());

        // 4d. HLV tự cập nhật ảnh đại diện cá nhân (AVIF) tập trung tại /profile/avatar -> lưu users.avatar_url, không đè portrait_url
        MockMultipartFile avatarAvif = new MockMultipartFile(
                "avatarFile", "my-avatar.avif", "image/avif", "avifdata".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/profile/avatar")
                        .file(avatarAvif)
                        .with(user(dualPrincipal)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        User refreshedDualUser = userRepository.findById(dualUser.getId()).orElseThrow();
        assertThat(refreshedDualUser.getAvatarUrl()).startsWith("/uploads/avatars/").endsWith(".avif");
        assertThat(instructorProfileRepository.findByUserId(dualUser.getId()).orElseThrow().getPortraitUrl())
                .isEqualTo(savedPortraitUrl);

        // Chặn tải tệp SVG (chống Stored XSS)
        MockMultipartFile badSvg = new MockMultipartFile(
                "avatarFile", "xss.svg", "image/svg+xml", "<svg></svg>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/profile/avatar")
                        .file(badSvg)
                        .with(user(dualPrincipal)).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(userRepository.findById(dualUser.getId()).orElseThrow().getAvatarUrl())
                .isEqualTo(refreshedDualUser.getAvatarUrl());

        // 5. Các trang Public & Admin detail render 200 OK sạch sẽ
        mockMvc.perform(get("/admin/users/" + dualUser.getId()).with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-detail"));

        mockMvc.perform(get("/martial-arts"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/martial-arts"));

        mockMvc.perform(get("/martial-arts/" + tkd.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("public/martial-art-detail"))
                .andExpect(content().string(containsString("<model-viewer")))
                .andExpect(content().string(containsString("/models/martial-arts/tkd.glb")));

        mockMvc.perform(get("/admin/users").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(savedPortraitUrl)));

        mockMvc.perform(get("/instructors"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/instructors"))
                .andExpect(content().string(containsString(savedPortraitUrl)))
                .andExpect(content().string(containsString("Võ sư 10 năm kinh nghiệm, chuyên đào tạo quyền và đối kháng.")));

        mockMvc.perform(get("/instructors/" + instructorProfile.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("public/instructor-detail"))
                .andExpect(content().string(containsString(savedPortraitUrl)))
                .andExpect(content().string(containsString("Võ sư 10 năm kinh nghiệm, chuyên đào tạo quyền và đối kháng.")));

        mockMvc.perform(get("/packages"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/packages"));
    }
}
