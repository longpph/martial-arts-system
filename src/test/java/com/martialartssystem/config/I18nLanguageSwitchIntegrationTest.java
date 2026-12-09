package com.martialartssystem.config;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.security.CustomUserDetailsService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class I18nLanguageSwitchIntegrationTest {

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
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void publicHomeShouldDefaultToVietnameseAndShowFlagSwitcher() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"vi\"")))
                .andExpect(content().string(containsString("Bộ môn võ")))
                .andExpect(content().string(containsString("/images/flags/vn.svg")))
                .andExpect(content().string(containsString("/images/flags/gb.svg")))
                .andExpect(content().string(containsString("lang-switcher")));
    }

    @Test
    void switchingToEnglishShouldSetCookieRenderEnglishAndPreserveQueryParams() throws Exception {
        mockMvc.perform(get("/packages?type=GROUP_MONTHLY&lang=en"))
                .andExpect(status().isOk())
                .andExpect(cookie().value(AppConstants.LANGUAGE_COOKIE_NAME, "en"))
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("Transparent Tuition Plans")))
                .andExpect(content().string(containsString("Monthly group class")))
                .andExpect(content().string(containsString("/packages?type=GROUP_MONTHLY&amp;lang=vi")));

        // Subsequent request with cookie only (no ?lang=) stays in English
        mockMvc.perform(get("/login").cookie(new Cookie(AppConstants.LANGUAGE_COOKIE_NAME, "en")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("Log in")));
    }

    @Test
    void unsupportedLanguageParamShouldFallbackToVietnamese() throws Exception {
        mockMvc.perform(get("/").param("lang", "fr"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"vi\"")))
                .andExpect(content().string(containsString("Bộ môn võ")));
    }

    @Test
    void portalsShouldRespectEnglishCookieWhileBackOfficeRemainsVietnamese() throws Exception {
        CustomUserDetails student = createUser("i18n.student@lacviet.vn", "Võ Sinh I18n", RoleCode.ROLE_STUDENT);
        CustomUserDetails instructor = createUser("i18n.coach@lacviet.vn", "HLV I18n", RoleCode.ROLE_INSTRUCTOR);
        CustomUserDetails admin = createUser("i18n.admin@lacviet.vn", "Admin I18n", RoleCode.ROLE_ADMIN);
        Cookie enCookie = new Cookie(AppConstants.LANGUAGE_COOKIE_NAME, "en");

        mockMvc.perform(get("/student/dashboard").with(user(student)).cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("Welcome, Student Võ Sinh I18n")))
                .andExpect(content().string(containsString("Belt Progress")));

        mockMvc.perform(get("/instructor/dashboard").with(user(instructor)).cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("Welcome, Coach HLV I18n")))
                .andExpect(content().string(containsString("1-on-1 Availability")));

        mockMvc.perform(get("/profile").with(user(student)).cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("My Profile")));

        // Back-office must always remain Vietnamese even with LACVIET_LANG=en cookie
        mockMvc.perform(get("/admin/dashboard").with(user(admin)).cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"vi\"")))
                .andExpect(content().string(not(containsString("lang-switcher"))));
    }

    @Test
    void flagSvgAssetsShouldBePubliclyAccessible() throws Exception {
        mockMvc.perform(get("/images/flags/vn.svg"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/images/flags/gb.svg"))
                .andExpect(status().isOk());
    }

    private CustomUserDetails createUser(String email, String fullName, RoleCode roleCode) {
        Role role = roleRepository.findByCode(roleCode)
                .orElseGet(() -> roleRepository.save(new Role(roleCode, roleCode.getDisplayName(), null)));
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);
        userRoleRepository.save(new UserRole(user, role));

        if (roleCode == RoleCode.ROLE_STUDENT) {
            StudentProfile sp = new StudentProfile();
            sp.setUser(user);
            sp.setStudentCode("HV-I18N-01");
            sp.setJoinedDate(LocalDate.now());
            studentProfileRepository.save(sp);
        } else if (roleCode == RoleCode.ROLE_INSTRUCTOR) {
            InstructorProfile ip = new InstructorProfile();
            ip.setUser(user);
            ip.setInstructorCode("HLV-I18N-01");
            ip.setYearsOfExperience(5);
            instructorProfileRepository.save(ip);
        }

        entityManager.flush();
        entityManager.clear();
        return (CustomUserDetails) customUserDetailsService.loadUserByUsername(email);
    }
}
