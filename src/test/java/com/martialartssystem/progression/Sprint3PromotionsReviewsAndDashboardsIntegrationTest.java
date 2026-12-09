package com.martialartssystem.progression;

import com.martialartssystem.dto.dashboard.RevenueReportDto;
import com.martialartssystem.dto.progression.BeltPromotionGradeForm;
import com.martialartssystem.dto.progression.RatingSummaryDto;
import com.martialartssystem.dto.progression.ReviewForm;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.Attendance;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.dashboard.DashboardService;
import com.martialartssystem.service.progression.BeltPromotionService;
import com.martialartssystem.service.progression.ReviewService;
import com.martialartssystem.service.training.MartialClassService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Sprint3PromotionsReviewsAndDashboardsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private BeltPromotionService beltPromotionService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private MartialClassService martialClassService;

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
    private InstructorSpecialtyRepository instructorSpecialtyRepository;

    @Autowired
    private MartialArtRepository martialArtRepository;

    @Autowired
    private BeltRankRepository beltRankRepository;

    @Autowired
    private TrainingRoomRepository trainingRoomRepository;

    @Autowired
    private TuitionPackageRepository tuitionPackageRepository;

    @Autowired
    private MartialClassRepository martialClassRepository;

    @Autowired
    private ClassSessionRepository classSessionRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PrivateSessionRepository privateSessionRepository;

    @Autowired
    private UserBeltRepository userBeltRepository;

    @Autowired
    private BeltPromotionRepository beltPromotionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User staffUser;
    private User instructorUser;
    private User studentUser;
    private InstructorProfile instructorProfile;
    private StudentProfile studentProfile;
    private MartialArt tkd;
    private MartialArt boxing;
    private BeltRank tkdWhite;
    private BeltRank tkdYellow;
    private TrainingRoom room;
    private MartialClass tkdClass;
    private ClassSession session1;
    private ClassSession session2;
    private ClassSession session3;
    private ClassSession futureSession;
    private Enrollment activeEnrollment;

    @BeforeEach
    void setUp() {
        for (RoleCode code : RoleCode.values()) {
            roleRepository.findByCode(code)
                    .orElseGet(() -> roleRepository.save(new Role(code, code.getDisplayName(), code.getDisplayName())));
        }

        Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();

        adminUser = userRepository.save(new User("admin.s3bc@lacviet.vn", passwordEncoder.encode("Secret@123"), "Admin S3BC"));
        userRoleRepository.save(new UserRole(adminUser, adminRole));

        staffUser = userRepository.save(new User("staff.s3bc@lacviet.vn", passwordEncoder.encode("Secret@123"), "Staff S3BC"));
        userRoleRepository.save(new UserRole(staffUser, staffRole));
        staffProfileRepository.save(new StaffProfile(staffUser, "NV-S3BC", StaffPosition.RECEPTIONIST, LocalDate.now()));

        instructorUser = userRepository.save(new User("hlv.s3bc@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Võ Sư S3BC"));
        userRoleRepository.save(new UserRole(instructorUser, instructorRole));
        instructorProfile = new InstructorProfile(instructorUser, "HLV-S3BC");
        instructorProfile.setAcceptingPrivate(true);
        instructorProfile.setPrivateHourlyRate(new BigDecimal("450000.00"));
        instructorProfile = instructorProfileRepository.save(instructorProfile);

        studentUser = userRepository.save(new User("student.s3bc@lacviet.vn", passwordEncoder.encode("Secret@123"), "Võ Sinh S3BC"));
        userRoleRepository.save(new UserRole(studentUser, studentRole));
        studentProfile = studentProfileRepository.save(new StudentProfile(studentUser, "HV-S3BC-01", LocalDate.now().minusMonths(6)));

        tkd = martialArtRepository.save(new MartialArt("TKD-3BC", "Taekwondo 3BC", true));
        boxing = martialArtRepository.save(new MartialArt("BOX-3BC", "Boxing 3BC", false));

        tkdWhite = beltRankRepository.save(new BeltRank(tkd, "Đai Trắng 3BC", "#F8FAFC", 1));
        tkdYellow = new BeltRank(tkd, "Đai Vàng 3BC", "#EAB308", 2);
        tkdYellow.setMinSessionsRequired(3);
        tkdYellow.setMinMonthsRequired(2);
        tkdYellow = beltRankRepository.save(tkdYellow);

        instructorSpecialtyRepository.save(new InstructorSpecialty(instructorProfile, tkd));
        instructorSpecialtyRepository.save(new InstructorSpecialty(instructorProfile, boxing));

        room = new TrainingRoom("ROOM-3BC", "Sàn 3BC", RoomType.TATAMI, 20);
        room.setStatus(RoomStatus.ACTIVE);
        room = trainingRoomRepository.save(room);

        TuitionPackage pkg = new TuitionPackage("PKG-3BC", "Gói TKD 3BC", PackageType.GROUP_MONTHLY, new BigDecimal("1200000.00"));
        pkg.setMartialArt(tkd);
        pkg.setDurationDays(90);
        pkg = tuitionPackageRepository.save(pkg);

        tkdClass = new MartialClass("CLS-3BC-01", "Lớp TKD Nâng Cao 3BC", tkd, instructorProfile, room, 20, LocalDate.now().minusMonths(4));
        tkdClass.setStatus(MartialClassStatus.IN_PROGRESS);
        tkdClass = martialClassRepository.save(tkdClass);

        activeEnrollment = new Enrollment(studentProfile, pkg, LocalDate.now().minusMonths(3), LocalDate.now().plusMonths(3), staffUser);
        activeEnrollment.setMartialClass(tkdClass);
        activeEnrollment.setStatus(EnrollmentStatus.ACTIVE);
        activeEnrollment = enrollmentRepository.save(activeEnrollment);

        Invoice paidInv = new Invoice("INV-3BC-PAID", studentProfile, new BigDecimal("1200000.00"), BigDecimal.ZERO, new BigDecimal("1200000.00"), LocalDateTime.now().plusDays(1));
        paidInv.setEnrollment(activeEnrollment);
        paidInv.setStatus(InvoiceStatus.PAID);
        invoiceRepository.save(paidInv);

        // Học viên đạt Đai Trắng cách đây 4 tháng
        userBeltRepository.save(new UserBelt(studentUser, tkdWhite, LocalDate.now().minusMonths(4), true));

        // 3 buổi đã hoàn thành (session3 trong hạn 48h để chấm kiểm tra BR-008) + 1 buổi tương lai
        session1 = saveSession(LocalDate.now().minusDays(20), ClassSessionStatus.COMPLETED);
        session2 = saveSession(LocalDate.now().minusDays(15), ClassSessionStatus.COMPLETED);
        session3 = saveSession(LocalDate.now().minusDays(1), ClassSessionStatus.COMPLETED);
        futureSession = saveSession(LocalDate.now().plusDays(5), ClassSessionStatus.SCHEDULED);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void beltPromotionShouldEnforceBR009BR010AndEdgeCases567() {
        // Edge Case #5: Môn không có đai (Boxing) bị chặn tuyệt đối
        assertThatThrownBy(() -> beltPromotionService.nominateStudent(
                instructorUser.getId(), studentProfile.getId(), boxing.getId(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("không sử dụng hệ thống đai");

        // BR-009: Mới có 2 buổi điểm danh (< minSessionsRequired = 3) -> bị chặn
        attendanceRepository.save(new Attendance(session1, studentProfile, AttendanceStatus.PRESENT, instructorUser));
        attendanceRepository.save(new Attendance(session2, studentProfile, AttendanceStatus.LATE, instructorUser));
        assertThatThrownBy(() -> beltPromotionService.nominateStudent(
                instructorUser.getId(), studentProfile.getId(), tkd.getId(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("cần đủ 3 buổi");

        // Đủ 3 buổi điểm danh -> Đề xuất thành công (NOMINATED)
        attendanceRepository.save(new Attendance(session3, studentProfile, AttendanceStatus.PRESENT, instructorUser));
        Long promoId = beltPromotionService.nominateStudent(
                instructorUser.getId(), studentProfile.getId(), tkd.getId(), false);

        // Edge Case #7: Chặn tạo trùng đề xuất đang mở cùng bộ môn
        assertThatThrownBy(() -> beltPromotionService.nominateStudent(
                instructorUser.getId(), studentProfile.getId(), tkd.getId(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("hồ sơ lên đai đang mở");

        // Gắn kiểm tra cuối buổi học futureSession -> SCHEDULED
        beltPromotionService.schedulePromotion(
                instructorUser.getId(), promoId, futureSession.getId(), null, false);
        assertThat(beltPromotionRepository.findById(promoId).orElseThrow().getStatus())
                .isEqualTo(BeltPromotionStatus.SCHEDULED);

        // Chưa đến giờ buổi kiểm tra tương lai -> CẤM chấm điểm trước!
        BeltPromotionGradeForm prematureForm = new BeltPromotionGradeForm();
        prematureForm.setTechniqueScore(new BigDecimal("8.00"));
        prematureForm.setSparringScore(new BigDecimal("8.00"));
        prematureForm.setTheoryScore(new BigDecimal("8.00"));
        assertThatThrownBy(() -> beltPromotionService.gradePromotion(
                instructorUser.getId(), promoId, prematureForm, false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Chưa đến giờ buổi kiểm tra");

        // Edge Case #6: Hủy buổi học futureSession -> belt_promotion tự động quay về NOMINATED & classSession = null!
        martialClassService.cancelSession(tkdClass.getId(), futureSession.getId(), "Bảo trì sàn");
        BeltPromotion reverted = beltPromotionRepository.findByIdWithDetails(promoId).orElseThrow();
        assertThat(reverted.getStatus()).isEqualTo(BeltPromotionStatus.NOMINATED);
        assertThat(reverted.getClassSession()).isNull();

        // BR-008: Buổi đã qua quá hạn 48h (session1 cách đây 20 ngày) bị chặn gắn kiểm tra cho HLV thường
        assertThatThrownBy(() -> beltPromotionService.schedulePromotion(
                instructorUser.getId(), promoId, session1.getId(), null, false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("48 giờ");

        // Hẹn lại vào session3 (trong hạn 48h) & kiểm tra quá hạn 48h khi chấm điểm bằng mốc thời gian giả lập
        beltPromotionService.schedulePromotion(
                instructorUser.getId(), promoId, session3.getId(), null, false);

        BeltPromotionGradeForm passForm = new BeltPromotionGradeForm();
        passForm.setTechniqueScore(new BigDecimal("8.50"));
        passForm.setSparringScore(new BigDecimal("8.00"));
        passForm.setTheoryScore(new BigDecimal("9.00"));
        passForm.setExaminerComment("Đạt xuất sắc");

        LocalDateTime after48h = LocalDateTime.of(session3.getSessionDate(), session3.getEndTime()).plusHours(49);
        assertThatThrownBy(() -> beltPromotionService.gradePromotion(
                instructorUser.getId(), promoId, passForm, false, after48h))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("48 giờ");

        BeltPromotionStatus graded = beltPromotionService.gradePromotion(
                instructorUser.getId(), promoId, passForm, false);
        assertThat(graded).isEqualTo(BeltPromotionStatus.PENDING_APPROVAL);

        // Đai hiện tại vẫn là Đai Trắng cho tới khi Admin phê duyệt (BR-010)
        assertThat(userBeltRepository.findCurrentByUserIdAndMartialArtId(studentUser.getId(), tkd.getId())
                .orElseThrow().getBeltRank().getId()).isEqualTo(tkdWhite.getId());

        // Trang Admin Promotions hiển thị dropdown Phê duyệt & cấp đai / Từ chối với placeholder động
        CustomUserDetails adminPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("admin.s3bc@lacviet.vn").orElseThrow());
        try {
            mockMvc.perform(get("/admin/promotions").with(user(adminPrincipal)))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("data-promotion-decision-form")))
                    .andExpect(content().string(containsString("Phê duyệt &amp; cấp đai")))
                    .andExpect(content().string(containsString("data-reject-placeholder")));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

        // Admin phê duyệt -> cấp Đai Vàng nguyên tử + sinh certificate_code + hạ cờ đai cũ (BR-010)
        String certCode = beltPromotionService.approvePromotion(adminUser.getId(), promoId, "Duyệt thăng đai");
        assertThat(certCode).startsWith("CERT-TKD-3BC-");

        List<UserBelt> allBelts = userBeltRepository.findByUserIdWithBeltRankAndMartialArt(studentUser.getId());
        assertThat(allBelts).hasSize(2);
        long currentCount = allBelts.stream().filter(UserBelt::isCurrent).count();
        assertThat(currentCount).isEqualTo(1);

        UserBelt currentBelt = userBeltRepository.findCurrentByUserIdAndMartialArtId(studentUser.getId(), tkd.getId())
                .orElseThrow();
        assertThat(currentBelt.getBeltRank().getId()).isEqualTo(tkdYellow.getId());
        assertThat(currentBelt.getCertificateCode()).isEqualTo(certCode);
        assertThat(currentBelt.getBeltPromotion().getId()).isEqualTo(promoId);
    }

    @Test
    void promotionShouldRestrictToDirectInstructorValidateClassEnrollmentAndPreventStaleApproval() {
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();

        // Tạo HLV khác cũng có chuyên môn TKD nhưng KHÔNG trực tiếp dạy studentProfile
        User otherHlvUser = userRepository.save(new User(
                "other.hlv.s3bc@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV TKD Khác"));
        userRoleRepository.save(new UserRole(otherHlvUser, instructorRole));
        InstructorProfile otherHlvProfile = instructorProfileRepository.save(
                new InstructorProfile(otherHlvUser, "HLV-S3BC-OTHER"));
        instructorSpecialtyRepository.save(new InstructorSpecialty(otherHlvProfile, tkd));

        // Tạo lớp TKD khác (do instructorProfile dạy nhưng studentProfile KHÔNG ghi danh)
        MartialClass otherTkdClass = new MartialClass(
                "CLS-3BC-OTHER", "Lớp TKD Khác", tkd, instructorProfile, room, 20, LocalDate.now().minusMonths(2));
        otherTkdClass.setStatus(MartialClassStatus.IN_PROGRESS);
        otherTkdClass = martialClassRepository.save(otherTkdClass);
        ClassSession otherClassSession = new ClassSession(
                otherTkdClass, instructorProfile, room,
                LocalDate.now().plusDays(2), LocalTime.of(19, 45), LocalTime.of(21, 15));
        otherClassSession.setStatus(ClassSessionStatus.SCHEDULED);
        otherClassSession = classSessionRepository.save(otherClassSession);

        attendanceRepository.save(new Attendance(session1, studentProfile, AttendanceStatus.PRESENT, instructorUser));
        attendanceRepository.save(new Attendance(session2, studentProfile, AttendanceStatus.PRESENT, instructorUser));
        attendanceRepository.save(new Attendance(session3, studentProfile, AttendanceStatus.PRESENT, instructorUser));

        entityManager.flush();
        entityManager.clear();

        // 1. HLV cùng chuyên môn nhưng KHÔNG trực tiếp dạy học viên -> không thấy trong danh sách & bị chặn 403 khi đề xuất
        var otherView = beltPromotionService.getInstructorPromotionsView(otherHlvUser.getId());
        assertThat(otherView.candidates()).noneMatch(c -> c.studentProfileId().equals(studentProfile.getId()));

        assertThatThrownBy(() -> beltPromotionService.nominateStudent(
                otherHlvUser.getId(), studentProfile.getId(), tkd.getId(), false))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("trực tiếp giảng dạy");

        // 2. HLV trực tiếp dạy thấy học viên và đề xuất thành công
        var directView = beltPromotionService.getInstructorPromotionsView(instructorUser.getId());
        assertThat(directView.candidates()).anyMatch(c -> c.studentProfileId().equals(studentProfile.getId()) && c.eligible());

        Long promoId = beltPromotionService.nominateStudent(
                instructorUser.getId(), studentProfile.getId(), tkd.getId(), false);

        // 3. Chặn gắn buổi kiểm tra của lớp nhóm mà học viên không ghi danh ACTIVE
        Long otherSessionId = otherClassSession.getId();
        assertThatThrownBy(() -> beltPromotionService.schedulePromotion(
                instructorUser.getId(), promoId, otherSessionId, null, false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("không có ghi danh Đang học tại lớp");

        // Gắn đúng buổi lớp của học viên & chấm đạt -> PENDING_APPROVAL
        beltPromotionService.schedulePromotion(instructorUser.getId(), promoId, session3.getId(), null, false);
        BeltPromotionGradeForm passForm = new BeltPromotionGradeForm();
        passForm.setTechniqueScore(new BigDecimal("8.50"));
        passForm.setSparringScore(new BigDecimal("8.50"));
        passForm.setTheoryScore(new BigDecimal("8.50"));
        beltPromotionService.gradePromotion(instructorUser.getId(), promoId, passForm, false);

        // 4. Giả lập đai hiện tại của học viên đã đổi thủ công lên Đai Vàng trước khi Admin duyệt hồ sơ cũ
        UserBelt oldWhite = userBeltRepository
                .findCurrentByUserIdAndMartialArtId(studentUser.getId(), tkd.getId()).orElseThrow();
        oldWhite.setCurrent(false);
        userBeltRepository.save(oldWhite);
        userBeltRepository.save(new UserBelt(
                userRepository.findById(studentUser.getId()).orElseThrow(),
                beltRankRepository.findById(tkdYellow.getId()).orElseThrow(),
                LocalDate.now(),
                true));

        assertThatThrownBy(() -> beltPromotionService.approvePromotion(adminUser.getId(), promoId, "Thử duyệt hồ sơ cũ"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("đã thay đổi so với lúc lập hồ sơ");
    }

    @Test
    void reviewsShouldEnforceBR011Dynamic3NFRatingAndAdminModeration() throws Exception {
        // Chỉ mới có 2 buổi điểm danh -> bị chặn đánh giá lớp nhóm (BR-011 yêu cầu >= 3 buổi)
        attendanceRepository.save(new Attendance(session1, studentProfile, AttendanceStatus.PRESENT, instructorUser));
        attendanceRepository.save(new Attendance(session2, studentProfile, AttendanceStatus.PRESENT, instructorUser));

        ReviewForm classReviewForm = new ReviewForm();
        classReviewForm.setMartialClassId(tkdClass.getId());
        classReviewForm.setRating(5);
        classReviewForm.setComment("Lớp học tuyệt vời");

        assertThatThrownBy(() -> reviewService.submitReview(studentUser.getId(), classReviewForm))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("điểm danh tối thiểu");

        // Đủ 3 buổi -> gửi đánh giá lớp nhóm thành công (5 sao)
        attendanceRepository.save(new Attendance(session3, studentProfile, AttendanceStatus.LATE, instructorUser));
        Long classReviewId = reviewService.submitReview(studentUser.getId(), classReviewForm);

        // Buổi 1-1 đã COMPLETED -> gửi đánh giá thành công (3 sao)
        PrivateSession completedPs = new PrivateSession(
                studentProfile, instructorProfile, tkd, LocalDate.now().minusDays(2), LocalTime.of(9, 0), LocalTime.of(10, 0));
        completedPs.setStatus(PrivateSessionStatus.COMPLETED);
        completedPs = privateSessionRepository.save(completedPs);

        ReviewForm psReviewForm = new ReviewForm();
        psReviewForm.setPrivateSessionId(completedPs.getId());
        psReviewForm.setRating(3);
        psReviewForm.setComment("Tạm ổn");
        Long psReviewId = reviewService.submitReview(studentUser.getId(), psReviewForm);

        // Tính động rating HLV (3NF): (5 + 3) / 2 = 4.0 (2 lượt)
        RatingSummaryDto summaryBeforeHide = reviewService.getInstructorRatingSummary(instructorProfile.getId());
        assertThat(summaryBeforeHide.totalReviews()).isEqualTo(2);
        assertThat(summaryBeforeHide.averageRating()).isEqualByComparingTo("4.0");

        // Admin ẩn đánh giá 3 sao -> rating công khai động lập tức cập nhật thành 5.0 (1 lượt)
        boolean visibleAfterToggle = reviewService.toggleVisibility(psReviewId);
        assertThat(visibleAfterToggle).isFalse();

        RatingSummaryDto summaryAfterHide = reviewService.getInstructorRatingSummary(instructorProfile.getId());
        assertThat(summaryAfterHide.totalReviews()).isEqualTo(1);
        assertThat(summaryAfterHide.averageRating()).isEqualByComparingTo("5.0");

        entityManager.flush();
        entityManager.clear();

        // Kiểm tra trang Public hiển thị rating động 5.0 / 5
        mockMvc.perform(get("/instructors/" + instructorProfile.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5.0 / 5 (1 lượt)")))
                .andExpect(content().string(containsString("Lớp học tuyệt vời")));

        mockMvc.perform(get("/classes/" + tkdClass.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5.0 / 5 (1 lượt)")));

        assertThat(classReviewId).isNotNull();
    }

    @Test
    void allFourDashboardsPromotionReviewViewsAndRevenueApiShouldRenderAndEnforceRbac() throws Exception {
        RevenueReportDto report = dashboardService.getRevenueReport();
        assertThat(report.totalPaidRevenue()).isEqualByComparingTo("1200000.00");

        CustomUserDetails adminPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("admin.s3bc@lacviet.vn").orElseThrow());
        CustomUserDetails staffPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("staff.s3bc@lacviet.vn").orElseThrow());
        CustomUserDetails instructorPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("hlv.s3bc@lacviet.vn").orElseThrow());
        CustomUserDetails studentPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("student.s3bc@lacviet.vn").orElseThrow());

        mockMvc.perform(get("/admin/dashboard").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("1,200,000")));

        mockMvc.perform(get("/api/v1/admin/reports/revenue").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPaidRevenue").value(1200000.0));

        // RBAC: Học viên không được gọi API báo cáo doanh thu Admin
        mockMvc.perform(get("/api/v1/admin/reports/revenue").with(user(studentPrincipal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/staff/dashboard").with(user(staffPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/dashboard"));

        mockMvc.perform(get("/instructor/dashboard").with(user(instructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/dashboard"));

        mockMvc.perform(get("/student/dashboard").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/dashboard"));

        mockMvc.perform(get("/instructor/promotions").with(user(instructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/promotions"));

        mockMvc.perform(get("/admin/promotions").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/promotions"));

        mockMvc.perform(get("/student/belts").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/belts"));

        mockMvc.perform(get("/student/reviews").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/reviews"));

        mockMvc.perform(get("/admin/reviews").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reviews"));

        // BR-008: Admin mở trang tổng hợp Điểm danh & Buổi tập (/admin/sessions) và sửa điểm danh buổi quá 48h
        mockMvc.perform(get("/admin/sessions").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sessions"));
        mockMvc.perform(get("/admin/sessions").with(user(staffPrincipal)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/sessions/" + session1.getId() + "/attendance").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/session-attendance"));

        // RBAC chặt: Admin thuần không có ROLE_INSTRUCTOR bị chặn 403 trên /instructor/**
        mockMvc.perform(get("/instructor/dashboard").with(user(adminPrincipal)))
                .andExpect(status().isForbidden());
    }

    @Test
    void instructorShouldManageOwnStudentsHealthMetricsAndBlockIdorAccess() throws Exception {
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        User otherInstructor = userRepository.save(
                new User("hlv.other@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Khác"));
        userRoleRepository.save(new UserRole(otherInstructor, instructorRole));
        instructorProfileRepository.save(new InstructorProfile(otherInstructor, "HLV-OTHER-01"));
        entityManager.flush();
        entityManager.clear();

        CustomUserDetails ownInstructorPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("hlv.s3bc@lacviet.vn").orElseThrow());
        CustomUserDetails otherInstructorPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("hlv.other@lacviet.vn").orElseThrow());

        // 1. HLV chính xem danh sách & chi tiết học viên lớp mình dạy
        mockMvc.perform(get("/instructor/students").with(user(ownInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/students"))
                .andExpect(content().string(containsString("HV-S3BC-01")));

        mockMvc.perform(get("/instructor/students/" + studentProfile.getId()).with(user(ownInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/student-detail"))
                .andExpect(content().string(containsString("Võ Sinh S3BC")));

        // 2. HLV chính cập nhật chiều cao, cân nặng & ghi chú sức khỏe
        mockMvc.perform(post("/instructor/students/" + studentProfile.getId() + "/health")
                        .with(user(ownInstructorPrincipal))
                        .with(csrf())
                        .param("heightCm", "170.0")
                        .param("weightKg", "64.0")
                        .param("medicalNotes", "Cần khởi động kỹ cổ chân phải trước khi đá xoay"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/instructor/students/" + studentProfile.getId()));

        StudentProfile updatedProfile = studentProfileRepository.findByIdWithUser(studentProfile.getId()).orElseThrow();
        assertThat(updatedProfile.getHeightCm()).isEqualByComparingTo("170.00");
        assertThat(updatedProfile.getWeightKg()).isEqualByComparingTo("64.00");
        assertThat(updatedProfile.getMedicalNotes()).isEqualTo("Cần khởi động kỹ cổ chân phải trước khi đá xoay");
        assertThat(updatedProfile.getUser().getFullName()).isEqualTo("Võ Sinh S3BC");

        // Kiểm tra BMI động (64 / 1.7^2 = 22.1) & cảnh báo sức khỏe hiển thị trên trang chi tiết và danh sách
        mockMvc.perform(get("/instructor/students/" + studentProfile.getId()).with(user(ownInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BMI 22.1")))
                .andExpect(content().string(containsString("Cân đối")));

        mockMvc.perform(get("/instructor/students").with(user(ownInstructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("BMI 22.1")))
                .andExpect(content().string(containsString("Lưu ý y tế")));

        // 3. Chống IDOR: HLV khác KHÔNG dạy học viên này bị chặn 403 Forbidden cả khi xem lẫn sửa
        mockMvc.perform(get("/instructor/students/" + studentProfile.getId()).with(user(otherInstructorPrincipal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/instructor/students/" + studentProfile.getId() + "/health")
                        .with(user(otherInstructorPrincipal))
                        .with(csrf())
                        .param("heightCm", "180.0")
                        .param("weightKg", "75.0")
                        .param("medicalNotes", "Cố tình sửa trái phép"))
                .andExpect(status().isForbidden());
    }

    private ClassSession saveSession(LocalDate date, ClassSessionStatus status) {
        ClassSession cs = new ClassSession(tkdClass, instructorProfile, room, date, LocalTime.of(18, 0), LocalTime.of(19, 30));
        cs.setStatus(status);
        return classSessionRepository.save(cs);
    }
}
