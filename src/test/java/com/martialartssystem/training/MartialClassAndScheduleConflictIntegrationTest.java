package com.martialartssystem.training;

import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.SessionGenerationResultDto;
import com.martialartssystem.dto.training.SubstituteInstructorForm;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ScheduleConflictException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.training.MartialClassService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MartialClassAndScheduleConflictIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MartialClassService martialClassService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private InstructorProfileRepository instructorProfileRepository;

    @Autowired
    private InstructorSpecialtyRepository instructorSpecialtyRepository;

    @Autowired
    private MartialArtRepository martialArtRepository;

    @Autowired
    private BeltRankRepository beltRankRepository;

    @Autowired
    private TrainingRoomRepository trainingRoomRepository;

    @Autowired
    private ClassSessionRepository classSessionRepository;

    @Autowired
    private MartialClassRepository martialClassRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User staffUser;
    private MartialArt tkd;
    private MartialArt boxing;
    private BeltRank tkdWhite;
    private BeltRank tkdYellow;
    private TrainingRoom roomA;
    private TrainingRoom roomB;
    private InstructorProfile hlvTkd1;
    private InstructorProfile hlvTkd2;
    private InstructorProfile hlvBoxing;

    @BeforeEach
    void setUp() {
        for (RoleCode code : RoleCode.values()) {
            roleRepository.findByCode(code)
                    .orElseGet(() -> roleRepository.save(new Role(code, code.getDisplayName(), code.getDisplayName())));
        }

        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();

        adminUser = userRepository.save(new User("admin.cls@lacviet.vn", passwordEncoder.encode("Secret@123"), "Admin Võ Đường"));
        userRoleRepository.save(new UserRole(adminUser, adminRole));

        staffUser = userRepository.save(new User("staff.cls@lacviet.vn", passwordEncoder.encode("Secret@123"), "Lễ Tân Điều Phối"));
        userRoleRepository.save(new UserRole(staffUser, staffRole));

        User hlv1User = userRepository.save(new User("hlv1.cls@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV TKD Một"));
        userRoleRepository.save(new UserRole(hlv1User, instructorRole));
        hlvTkd1 = instructorProfileRepository.save(new InstructorProfile(hlv1User, "HLV-T1"));

        User hlv2User = userRepository.save(new User("hlv2.cls@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV TKD Hai"));
        userRoleRepository.save(new UserRole(hlv2User, instructorRole));
        hlvTkd2 = instructorProfileRepository.save(new InstructorProfile(hlv2User, "HLV-T2"));

        User hlv3User = userRepository.save(new User("hlv3.cls@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Boxing Ba"));
        userRoleRepository.save(new UserRole(hlv3User, instructorRole));
        hlvBoxing = instructorProfileRepository.save(new InstructorProfile(hlv3User, "HLV-B3"));

        tkd = martialArtRepository.save(new MartialArt("TKD-TEST", "Taekwondo Test", true));
        boxing = martialArtRepository.save(new MartialArt("BOX-TEST", "Boxing Test", false));

        tkdWhite = beltRankRepository.save(new BeltRank(tkd, "Đai Trắng", "#F8FAFC", 1));
        tkdYellow = beltRankRepository.save(new BeltRank(tkd, "Đai Vàng", "#EAB308", 2));

        roomA = new TrainingRoom("ROOM-A", "Sàn Tatami A", RoomType.TATAMI, 25);
        roomA.setStatus(RoomStatus.ACTIVE);
        roomA = trainingRoomRepository.save(roomA);

        roomB = new TrainingRoom("ROOM-B", "Đài Boxing B", RoomType.BOXING_RING, 15);
        roomB.setStatus(RoomStatus.ACTIVE);
        roomB = trainingRoomRepository.save(roomB);

        instructorSpecialtyRepository.save(new InstructorSpecialty(hlvTkd1, tkd));
        instructorSpecialtyRepository.save(new InstructorSpecialty(hlvTkd2, tkd));
        instructorSpecialtyRepository.save(new InstructorSpecialty(hlvBoxing, boxing));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void classCreationShouldEnforceSpecialtyRoomCapacityAndBeltRules() {
        // BR-003: HLV Boxing không được đứng lớp Taekwondo
        MartialClassForm wrongSpecialty = baseForm("TKD-ERR-1", tkd.getId(), hlvBoxing.getId(), roomA.getId());
        assertThatThrownBy(() -> martialClassService.createClass(wrongSpecialty))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("chuyên môn bộ môn");

        // Sức chứa phòng: maxStudents > room.maxCapacity phải bị chặn
        MartialClassForm overCapacity = baseForm("TKD-ERR-2", tkd.getId(), hlvTkd1.getId(), roomA.getId());
        overCapacity.setMaxStudents(30);
        assertThatThrownBy(() -> martialClassService.createClass(overCapacity))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("vượt quá sức chứa");

        // ADR-010: Môn không dùng đai (Boxing) không được gắn min/max belt
        MartialClassForm nonBeltWithBelt = baseForm("BOX-ERR-1", boxing.getId(), hlvBoxing.getId(), roomB.getId());
        nonBeltWithBelt.setMaxStudents(12);
        nonBeltWithBelt.setMinBeltRankId(tkdWhite.getId());
        assertThatThrownBy(() -> martialClassService.createClass(nonBeltWithBelt))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("không sử dụng hệ thống đai");

        // Không được chọn phòng kèm riêng 1-1 (PRIVATE_ZONE) cho lớp nhóm
        TrainingRoom privateZone = new TrainingRoom("ZONE-TEST", "Khu Kèm Riêng Test", RoomType.PRIVATE_ZONE, 4);
        privateZone.setStatus(RoomStatus.ACTIVE);
        privateZone = trainingRoomRepository.save(privateZone);
        MartialClassForm privateZoneClass = baseForm("TKD-ERR-PRIV", tkd.getId(), hlvTkd1.getId(), privateZone.getId());
        privateZoneClass.setMaxStudents(4);
        assertThatThrownBy(() -> martialClassService.createClass(privateZoneClass))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("khu kèm riêng 1-1");
    }

    @Test
    void scheduleGenerationShouldBeIdempotentAndBlockInstructorOrRoomConflictsBR002() {
        // Lớp 1: Taekwondo T2 & T4, 18:00-19:30, HLV 1, Phòng A
        MartialClassForm class1Form = baseForm("TKD-24-A", tkd.getId(), hlvTkd1.getId(), roomA.getId());
        class1Form.setMinBeltRankId(tkdWhite.getId());
        class1Form.setMaxBeltRankId(tkdYellow.getId());
        Long class1Id = martialClassService.createClass(class1Form);

        // Không thể chuyển sang OPEN khi chưa có lịch học tuần
        assertThatThrownBy(() -> martialClassService.changeStatus(class1Id, MartialClassStatus.OPEN))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("lịch học cố định");

        ClassScheduleForm monSchedule = new ClassScheduleForm();
        monSchedule.setDayOfWeek(1); // Thứ 2
        monSchedule.setStartTime(LocalTime.of(18, 0));
        monSchedule.setEndTime(LocalTime.of(19, 30));
        martialClassService.addSchedule(class1Id, monSchedule);

        // Chuyển OPEN thành công sau khi có lịch tuần
        martialClassService.changeStatus(class1Id, MartialClassStatus.OPEN);

        // Sinh buổi học trong 2 tuần (đúng 2 ngày Thứ 2: 2026-12-07 & 2026-12-14)
        GenerateSessionsForm genForm = new GenerateSessionsForm();
        genForm.setFromDate(LocalDate.of(2026, 12, 7));
        genForm.setToDate(LocalDate.of(2026, 12, 14));

        SessionGenerationResultDto firstRun = martialClassService.generateSessions(class1Id, genForm);
        assertThat(firstRun.createdCount()).isEqualTo(2);
        assertThat(firstRun.skippedCount()).isEqualTo(0);

        // Sinh lại cùng khoảng ngày -> Idempotent (0 tạo mới, 2 bỏ qua)
        SessionGenerationResultDto secondRun = martialClassService.generateSessions(class1Id, genForm);
        assertThat(secondRun.createdCount()).isEqualTo(0);
        assertThat(secondRun.skippedCount()).isEqualTo(2);

        // Lớp 2: Cùng HLV 1, khác phòng (Phòng B), khung giờ chồng lấn 19:00-20:30 Thứ 2 -> chặn ngay khi thêm lịch tuần (BR-002)
        MartialClassForm class2Form = baseForm("TKD-CONFLICT-HLV", tkd.getId(), hlvTkd1.getId(), roomB.getId());
        class2Form.setMaxStudents(10);
        Long class2Id = martialClassService.createClass(class2Form);

        ClassScheduleForm conflictSchedule = new ClassScheduleForm();
        conflictSchedule.setDayOfWeek(1);
        conflictSchedule.setStartTime(LocalTime.of(19, 0));
        conflictSchedule.setEndTime(LocalTime.of(20, 30));
        assertThatThrownBy(() -> martialClassService.addSchedule(class2Id, conflictSchedule))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("HLV TKD Một");

        // Lớp 3: Khác HLV (HLV 2), cùng phòng A, khung giờ chồng lấn 18:30-20:00 Thứ 2 -> chặn ngay khi thêm lịch tuần (BR-002)
        MartialClassForm class3Form = baseForm("TKD-CONFLICT-ROOM", tkd.getId(), hlvTkd2.getId(), roomA.getId());
        Long class3Id = martialClassService.createClass(class3Form);

        ClassScheduleForm roomConflictSchedule = new ClassScheduleForm();
        roomConflictSchedule.setDayOfWeek(1);
        roomConflictSchedule.setStartTime(LocalTime.of(18, 30));
        roomConflictSchedule.setEndTime(LocalTime.of(20, 0));
        assertThatThrownBy(() -> martialClassService.addSchedule(class3Id, roomConflictSchedule))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("Sàn Tatami A");

        // Gán HLV 2 dạy thay cho buổi đầu tiên của Lớp 1 -> thành công
        List<ClassSession> class1Sessions = classSessionRepository.findByMartialClassIdWithDetails(class1Id);
        assertThat(class1Sessions).hasSize(2);
        ClassSession firstSession = class1Sessions.get(0);

        SubstituteInstructorForm subForm = new SubstituteInstructorForm();
        subForm.setInstructorProfileId(hlvTkd2.getId());
        subForm.setNote("HLV chính đi công tác giải đấu");
        martialClassService.assignSubstituteInstructor(firstSession.getId(), subForm);

        ClassSession updatedSession = classSessionRepository.findByIdWithDetails(firstSession.getId()).orElseThrow();
        assertThat(updatedSession.getInstructorProfile().getId()).isEqualTo(hlvTkd2.getId());
        assertThat(updatedSession.getStatus()).isEqualTo(ClassSessionStatus.SCHEDULED);
    }

    @Test
    void adminStaffAndPublicClassPagesShouldRenderCleanlyWithOpenInViewFalse() throws Exception {
        MartialClassForm form = baseForm("BOX-OPEN-01", boxing.getId(), hlvBoxing.getId(), roomB.getId());
        form.setName("Boxing Thực Chiến Tối");
        form.setMaxStudents(12);
        form.setSkillLevel(SkillLevel.BEGINNER);
        Long classId = martialClassService.createClass(form);

        ClassScheduleForm schedule = new ClassScheduleForm();
        schedule.setDayOfWeek(2); // Thứ 3
        schedule.setStartTime(LocalTime.of(19, 0));
        schedule.setEndTime(LocalTime.of(20, 30));
        martialClassService.addSchedule(classId, schedule);
        martialClassService.changeStatus(classId, MartialClassStatus.OPEN);

        GenerateSessionsForm genForm = new GenerateSessionsForm();
        genForm.setFromDate(LocalDate.of(2026, 12, 8));
        genForm.setToDate(LocalDate.of(2026, 12, 15));
        martialClassService.generateSessions(classId, genForm);

        entityManager.flush();
        entityManager.clear();

        // Public /classes (thời khóa biểu cố định T2->CN) và /classes/{id} truy cập ẩn danh thành công
        mockMvc.perform(get("/classes"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/classes"))
                .andExpect(content().string(containsString("Thứ 2")))
                .andExpect(content().string(containsString("Chủ Nhật")))
                .andExpect(content().string(containsString("Tối · Ca 1")))
                .andExpect(content().string(containsString("Boxing Thực Chiến Tối")));

        // Lọc theo bộ môn khác: khung lịch T2->CN vẫn cố định, chỉ thay đổi nội dung lớp bên trong
        mockMvc.perform(get("/classes").param("martialArtId", tkd.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("public/classes"))
                .andExpect(content().string(containsString("Thứ 2")))
                .andExpect(content().string(containsString("Chủ Nhật")))
                .andExpect(content().string(containsString("Tối · Ca 1")));

        mockMvc.perform(get("/classes/" + classId))
                .andExpect(status().isOk())
                .andExpect(view().name("public/class-detail"))
                .andExpect(content().string(containsString("BOX-OPEN-01")))
                .andExpect(content().string(containsString("19:00 - 20:30")));

        // Admin xem /admin/classes (chỉ danh sách + nút mở lớp mới), /admin/classes/new và /admin/classes/{id}/edit
        User loadedAdmin = userRepository.findByEmailIgnoreCaseWithRoles("admin.cls@lacviet.vn").orElseThrow();
        CustomUserDetails adminPrincipal = new CustomUserDetails(loadedAdmin);

        mockMvc.perform(get("/admin/classes").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/classes"))
                .andExpect(content().string(containsString("Boxing Thực Chiến Tối")))
                .andExpect(content().string(containsString("/admin/classes/new")));

        mockMvc.perform(get("/admin/classes/new").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/class-form"))
                .andExpect(content().string(containsString("data-martial-art-ids")));

        mockMvc.perform(get("/admin/classes/" + classId + "/edit").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/class-form"))
                .andExpect(content().string(containsString("BOX-OPEN-01")));

        mockMvc.perform(get("/admin/classes/" + classId).with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/class-detail"))
                .andExpect(content().string(containsString("BOX-OPEN-01")));

        // Staff xem /staff/sessions
        User loadedStaff = userRepository.findByEmailIgnoreCaseWithRoles("staff.cls@lacviet.vn").orElseThrow();
        CustomUserDetails staffPrincipal = new CustomUserDetails(loadedStaff);

        mockMvc.perform(get("/staff/sessions").param("fromDate", "2026-12-01").with(user(staffPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/sessions"))
                .andExpect(content().string(containsString("Boxing Thực Chiến Tối")));

        // Staff POST đổi HLV dạy thay (gán lại chính HLV Boxing) -> redirect PRG
        Long sessionId = classSessionRepository.findByMartialClassIdWithDetails(classId).get(0).getId();
        mockMvc.perform(post("/staff/sessions/" + sessionId + "/substitute")
                        .with(user(staffPrincipal))
                        .with(csrf())
                        .param("instructorProfileId", hlvBoxing.getId().toString())
                        .param("note", "Xác nhận lịch dạy"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/sessions"));
    }

    @Test
    void oneStepClassCreationShouldOpenGenerateSessionsAndAvoidOrphanDraftOnConflict() {
        MartialClassForm oneStepForm = baseForm("TKD-1STEP-01", tkd.getId(), hlvTkd1.getId(), roomA.getId());
        oneStepForm.setScheduleDays(List.of(1, 3, 5));
        oneStepForm.setScheduleStartTime(LocalTime.of(18, 0));
        oneStepForm.setScheduleEndTime(LocalTime.of(19, 30));
        oneStepForm.setOpenImmediately(true);
        oneStepForm.setAutoGenerateSessions(true);

        Long createdId = martialClassService.createClass(oneStepForm);
        assertThat(martialClassRepository.findById(createdId).orElseThrow().getStatus())
                .isEqualTo(MartialClassStatus.OPEN);
        assertThat(classSessionRepository.findByMartialClassIdWithDetails(createdId)).isNotEmpty();

        // Tạo lớp thứ 2 trùng phòng A vào Thứ 4 (18:30-20:00) -> chặn ngay và KHÔNG sinh lớp DRAFT rác
        MartialClassForm conflictOneStep = baseForm("TKD-1STEP-CONFLICT", tkd.getId(), hlvTkd2.getId(), roomA.getId());
        conflictOneStep.setScheduleDays(List.of(3));
        conflictOneStep.setScheduleStartTime(LocalTime.of(18, 30));
        conflictOneStep.setScheduleEndTime(LocalTime.of(20, 0));
        conflictOneStep.setOpenImmediately(true);
        conflictOneStep.setAutoGenerateSessions(true);

        assertThatThrownBy(() -> martialClassService.createClass(conflictOneStep))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("Sàn Tatami A");
        assertThat(martialClassRepository.existsByClassCodeIgnoreCase("TKD-1STEP-CONFLICT")).isFalse();
    }

    private MartialClassForm baseForm(String code, Long martialArtId, Long instructorId, Long roomId) {
        MartialClassForm form = new MartialClassForm();
        form.setClassCode(code);
        form.setName("Lớp " + code);
        form.setMartialArtId(martialArtId);
        form.setInstructorProfileId(instructorId);
        form.setRoomId(roomId);
        form.setSkillLevel(SkillLevel.ALL_LEVELS);
        form.setMaxStudents(20);
        form.setStartDate(LocalDate.of(2026, 12, 1));
        form.setEndDate(LocalDate.of(2027, 3, 1));
        return form;
    }
}
