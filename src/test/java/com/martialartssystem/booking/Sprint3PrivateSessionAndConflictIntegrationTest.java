package com.martialartssystem.booking;

import com.martialartssystem.dto.booking.AvailableTimeSlotDto;
import com.martialartssystem.dto.booking.InstructorAvailabilityForm;
import com.martialartssystem.dto.booking.PrivateSessionBookingForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ScheduleConflictException;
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
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.Review;
import com.martialartssystem.model.progression.UserBelt;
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
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.ReviewRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.booking.PrivateSessionService;
import com.martialartssystem.service.finance.EnrollmentService;
import com.martialartssystem.service.finance.PaymentService;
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

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Sprint3PrivateSessionAndConflictIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PrivateSessionService privateSessionService;

    @Autowired
    private MartialClassService martialClassService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private PaymentService paymentService;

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
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PrivateSessionRepository privateSessionRepository;

    @Autowired
    private BeltPromotionRepository beltPromotionRepository;

    @Autowired
    private UserBeltRepository userBeltRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User staffUser;
    private User instructorUser;
    private User studentUser;
    private InstructorProfile instructorProfile;
    private StudentProfile studentProfile;
    private MartialArt tkd;
    private MartialArt boxing;
    private BeltRank tkdWhite;
    private BeltRank tkdYellow;
    private TrainingRoom privateRoom;
    private TrainingRoom groupRoom;
    private TuitionPackage privatePkg;
    private LocalDate nextMonday;

    @BeforeEach
    void setUp() {
        for (RoleCode code : RoleCode.values()) {
            roleRepository.findByCode(code)
                    .orElseGet(() -> roleRepository.save(new Role(code, code.getDisplayName(), code.getDisplayName())));
        }

        Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
        Role instructorRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
        Role studentRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();

        staffUser = userRepository.save(new User("staff.s3@lacviet.vn", passwordEncoder.encode("Secret@123"), "Lễ Tân S3"));
        userRoleRepository.save(new UserRole(staffUser, staffRole));

        instructorUser = userRepository.save(new User("hlv.s3@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV Kèm Riêng"));
        userRoleRepository.save(new UserRole(instructorUser, instructorRole));
        instructorProfile = new InstructorProfile(instructorUser, "HLV-S3");
        instructorProfile.setAcceptingPrivate(true);
        instructorProfile.setPrivateHourlyRate(new BigDecimal("400000.00"));
        instructorProfile.setYearsOfExperience(8);
        instructorProfile = instructorProfileRepository.save(instructorProfile);

        studentUser = userRepository.save(new User("student.s3@lacviet.vn", passwordEncoder.encode("Secret@123"), "Học Viên S3"));
        userRoleRepository.save(new UserRole(studentUser, studentRole));
        studentProfile = studentProfileRepository.save(new StudentProfile(studentUser, "HV-S3-01", LocalDate.now()));

        tkd = martialArtRepository.save(new MartialArt("TKD-S3", "Taekwondo S3", true));
        boxing = martialArtRepository.save(new MartialArt("BOX-S3", "Boxing S3", false));
        tkdWhite = beltRankRepository.save(new BeltRank(tkd, "Đai Trắng S3", "#F8FAFC", 1));
        tkdYellow = beltRankRepository.save(new BeltRank(tkd, "Đai Vàng S3", "#EAB308", 2));

        InstructorSpecialty tkdSpec = new InstructorSpecialty(instructorProfile, tkd);
        tkdSpec.setCanTeachGroup(true);
        tkdSpec.setCanTeachPrivate(true);
        instructorSpecialtyRepository.save(tkdSpec);

        privateRoom = new TrainingRoom("ZONE-S3", "Phòng Kèm Riêng S3", RoomType.PRIVATE_ZONE, 4);
        privateRoom.setStatus(RoomStatus.ACTIVE);
        privateRoom = trainingRoomRepository.save(privateRoom);

        groupRoom = new TrainingRoom("FLOOR-S3", "Sàn Nhóm S3", RoomType.TATAMI, 20);
        groupRoom.setStatus(RoomStatus.ACTIVE);
        groupRoom = trainingRoomRepository.save(groupRoom);

        privatePkg = new TuitionPackage("PKG-1ON1-S3", "Gói 5 buổi 1-1 TKD", PackageType.PRIVATE_1ON1, new BigDecimal("1800000.00"));
        privatePkg.setMartialArt(tkd);
        privatePkg.setDurationDays(90);
        privatePkg.setTotalSessions(5);
        privatePkg = tuitionPackageRepository.save(privatePkg);

        nextMonday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void singleBookingShouldFlowFromPendingToAwaitingPaymentWithInvoiceThenAutoConfirmOnPaid() {
        // 1. HLV khai báo lịch rảnh Thứ 2 từ 09:00 - 12:00
        InstructorAvailabilityForm availForm = new InstructorAvailabilityForm();
        availForm.setRecurring(true);
        availForm.setDayOfWeek(1);
        availForm.setStartTime(LocalTime.of(9, 0));
        availForm.setEndTime(LocalTime.of(12, 0));
        privateSessionService.createAvailability(instructorUser.getId(), availForm);

        // Chặn BR-003: Đặt môn Boxing mà HLV không có chuyên môn kèm riêng
        PrivateSessionBookingForm wrongArtForm = new PrivateSessionBookingForm();
        wrongArtForm.setInstructorProfileId(instructorProfile.getId());
        wrongArtForm.setMartialArtId(boxing.getId());
        wrongArtForm.setSessionDate(nextMonday);
        wrongArtForm.setStartTime(LocalTime.of(9, 0));
        wrongArtForm.setEndTime(LocalTime.of(10, 0));
        assertThatThrownBy(() -> privateSessionService.bookPrivateSession(studentUser.getId(), wrongArtForm))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("không có chuyên môn");

        // 2. Học viên đặt lẻ 90 phút (09:00 - 10:30) -> PENDING, chưa sinh hóa đơn
        PrivateSessionBookingForm singleForm = new PrivateSessionBookingForm();
        singleForm.setInstructorProfileId(instructorProfile.getId());
        singleForm.setMartialArtId(tkd.getId());
        singleForm.setSessionDate(nextMonday);
        singleForm.setStartTime(LocalTime.of(9, 0));
        singleForm.setEndTime(LocalTime.of(10, 30));
        singleForm.setGoalNote("Chỉnh kỹ thuật đá xoay");
        Long psId = privateSessionService.bookPrivateSession(studentUser.getId(), singleForm);

        assertThat(invoiceRepository.findByPrivateSessionId(psId)).isEmpty();

        // Chặn gắn sàn lớp nhóm cho buổi kèm riêng 1-1
        assertThatThrownBy(() -> privateSessionService.confirmPrivateSession(
                instructorUser.getId(), psId, groupRoom.getId(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Phòng kèm riêng 1-1");

        // 3. HLV xác nhận không cần truyền roomId -> tự động gán Phòng kèm riêng 1-1 + tự sinh hóa đơn 90 phút * 400k/h = 600,000đ (BR-007 & ADR-012)
        String confirmMsg = privateSessionService.confirmPrivateSession(
                instructorUser.getId(), psId, null, false);
        assertThat(confirmMsg).contains("hóa đơn");

        PrivateSession awaiting = privateSessionRepository.findByIdWithDetails(psId).orElseThrow();
        assertThat(awaiting.getStatus()).isEqualTo(PrivateSessionStatus.AWAITING_PAYMENT);
        assertThat(awaiting.getRoom()).isNotNull();
        assertThat(awaiting.getRoom().getId()).isEqualTo(privateRoom.getId());

        Invoice invoice = invoiceRepository.findByPrivateSessionId(psId).orElseThrow();
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);
        assertThat(invoice.getEnrollment()).isNull(); // BR-014 XOR
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo("600000.00");

        // 4. Kiểm tra slot rảnh thực tế của HLV vào Thứ 2 đã trừ 09:00-10:30 -> chỉ còn 10:30-12:00!
        List<AvailableTimeSlotDto> remainingSlots = privateSessionService.getAvailableSlots(instructorProfile.getId(), nextMonday);
        assertThat(remainingSlots).hasSize(1);
        assertThat(remainingSlots.get(0).startTime()).isEqualTo(LocalTime.of(10, 30));
        assertThat(remainingSlots.get(0).endTime()).isEqualTo(LocalTime.of(12, 0));

        // 5. Thanh toán hóa đơn -> tự động chuyển PrivateSession sang CONFIRMED!
        paymentService.confirmOfflinePaymentByStaff(
                invoice.getId(), PaymentMethod.CASH, null, "Thu tiền lẻ 1-1", staffUser.getId());

        PrivateSession confirmed = privateSessionRepository.findByIdWithDetails(psId).orElseThrow();
        assertThat(confirmed.getStatus()).isEqualTo(PrivateSessionStatus.CONFIRMED);

        // 6. Kiểm tra chống trùng lịch chéo 2 bảng (BR-002): Sinh buổi lớp nhóm trùng HLV hoặc Phòng -> chặn!
        MartialClassForm classForm = new MartialClassForm();
        classForm.setClassCode("TKD-CROSS-01");
        classForm.setName("Lớp Chéo Lịch");
        classForm.setMartialArtId(tkd.getId());
        classForm.setInstructorProfileId(instructorProfile.getId());
        classForm.setRoomId(groupRoom.getId());
        classForm.setSkillLevel(SkillLevel.ALL_LEVELS);
        classForm.setMaxStudents(15);
        classForm.setStartDate(nextMonday);
        classForm.setEndDate(nextMonday.plusWeeks(2));
        Long classId = martialClassService.createClass(classForm);

        ClassScheduleForm csForm = new ClassScheduleForm();
        csForm.setDayOfWeek(1);
        csForm.setStartTime(LocalTime.of(10, 0)); // Trùng 10:00-10:30 với buổi 1-1 CONFIRMED!
        csForm.setEndTime(LocalTime.of(11, 30));
        martialClassService.addSchedule(classId, csForm);
        martialClassService.changeStatus(classId, MartialClassStatus.OPEN);

        GenerateSessionsForm genForm = new GenerateSessionsForm();
        genForm.setFromDate(nextMonday);
        genForm.setToDate(nextMonday);
        assertThatThrownBy(() -> martialClassService.generateSessions(classId, genForm))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("kèm riêng 1-1");
    }

    @Test
    void packageBookingShouldEnforce12HourCancellationNoShowInstructorCancelAndExpiredRelease() {
        // 1. Mua & kích hoạt gói 5 buổi 1-1
        PrivatePackageEnrollmentForm pkgForm = new PrivatePackageEnrollmentForm();
        pkgForm.setStudentProfileId(studentProfile.getId());
        pkgForm.setTuitionPackageId(privatePkg.getId());
        pkgForm.setPreferredInstructorId(instructorProfile.getId());
        Long pkgInvoiceId = enrollmentService.enrollPrivatePackage(pkgForm, staffUser.getId(), true);
        paymentService.confirmOfflinePaymentByStaff(
                pkgInvoiceId, PaymentMethod.BANK_TRANSFER, "CK-PKG-1", null, staffUser.getId());

        Enrollment enrollment = enrollmentRepository.findByStudentProfileIdWithDetails(studentProfile.getId()).get(0);
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getRemainingSessions()).isEqualTo(5);

        // Khai báo lịch rảnh Thứ 2: 08:00 - 18:00
        InstructorAvailabilityForm availForm = new InstructorAvailabilityForm();
        availForm.setRecurring(true);
        availForm.setDayOfWeek(1);
        availForm.setStartTime(LocalTime.of(8, 0));
        availForm.setEndTime(LocalTime.of(18, 0));
        privateSessionService.createAvailability(instructorUser.getId(), availForm);

        // Buổi 1 (08:00-09:00): Dùng gói -> Confirm thẳng CONFIRMED
        Long s1 = bookWithPackage(enrollment.getId(), LocalTime.of(8, 0), LocalTime.of(9, 0));
        privateSessionService.confirmPrivateSession(instructorUser.getId(), s1, privateRoom.getId(), false);
        assertThat(privateSessionRepository.findById(s1).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CONFIRMED);

        // Chưa đến giờ bắt đầu buổi 1 -> CẤM bấm Hoàn thành & CẤM bấm HV vắng mặt!
        LocalDateTime beforeS1Start = LocalDateTime.of(nextMonday, LocalTime.of(7, 30));
        assertThatThrownBy(() -> privateSessionService.completePrivateSession(
                instructorUser.getId(), s1, "Tập rất tốt", false, beforeS1Start))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Chưa đến giờ bắt đầu");
        assertThatThrownBy(() -> privateSessionService.markNoShow(
                instructorUser.getId(), s1, "Vắng mặt", false, beforeS1Start))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Chưa đến giờ bắt đầu");
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(5);

        // Đã vào giờ tập -> Học viên KHÔNG được tự hủy; HLV KHÔNG được báo bận sau giờ kết thúc
        LocalDateTime afterS1Start = LocalDateTime.of(nextMonday, LocalTime.of(8, 15));
        LocalDateTime afterS1End = LocalDateTime.of(nextMonday, LocalTime.of(9, 5));
        assertThatThrownBy(() -> privateSessionService.cancelByStudent(
                studentUser.getId(), s1, "Hủy khi đã vào giờ", afterS1Start))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("không thể tự hủy");
        assertThatThrownBy(() -> privateSessionService.cancelByInstructor(
                instructorUser.getId(), s1, "Báo bận sau khi kết thúc", false, afterS1End))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("đã qua giờ kết thúc");

        // Khi đã đến giờ tập -> Complete hợp lệ, trừ 1 buổi (còn 4)
        privateSessionService.completePrivateSession(instructorUser.getId(), s1, "Tập rất tốt", false, afterS1Start);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(4);

        // Buổi 1b (09:00-10:00): NO_SHOW sau giờ bắt đầu -> trừ 1 buổi (còn 3) & hoàn hồ sơ lên đai SCHEDULED về NOMINATED
        Long sNoShow = bookWithPackage(enrollment.getId(), LocalTime.of(9, 0), LocalTime.of(10, 0));
        privateSessionService.confirmPrivateSession(instructorUser.getId(), sNoShow, null, false);
        BeltPromotion promoOnNoShow = new BeltPromotion(studentProfile, tkdWhite, tkdYellow, instructorProfile);
        promoOnNoShow.setPrivateSession(privateSessionRepository.findById(sNoShow).orElseThrow());
        promoOnNoShow.setStatus(BeltPromotionStatus.SCHEDULED);
        promoOnNoShow = beltPromotionRepository.save(promoOnNoShow);

        privateSessionService.markNoShow(
                instructorUser.getId(), sNoShow, "Không đến tập", false, LocalDateTime.of(nextMonday, LocalTime.of(9, 15)));
        assertThat(privateSessionRepository.findById(sNoShow).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.NO_SHOW);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(3);
        BeltPromotion revertedPromo = beltPromotionRepository.findById(promoOnNoShow.getId()).orElseThrow();
        assertThat(revertedPromo.getStatus()).isEqualTo(BeltPromotionStatus.NOMINATED);
        assertThat(revertedPromo.getPrivateSession()).isNull();

        // HLV điều chỉnh điểm danh buổi 1-1 trong hạn 48h (BR-008): hoàn NO_SHOW -> CONFIRMED (+1 buổi) rồi chuyển lại NO_SHOW (-1 buổi)
        privateSessionService.instructorAdjustPrivateSessionStatus(
                instructorUser.getId(), sNoShow, PrivateSessionStatus.CONFIRMED,
                "HLV bấm nhầm trong giờ học", LocalDateTime.of(nextMonday, LocalTime.of(10, 30)));
        assertThat(privateSessionRepository.findById(sNoShow).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CONFIRMED);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(4);

        // Quá 48h sau giờ kết thúc -> HLV bị chặn điều chỉnh & chặn hoàn thành (BR-008), chỉ Admin được sửa!
        LocalDateTime after48hSNoShow = LocalDateTime.of(nextMonday, LocalTime.of(10, 0)).plusHours(49);
        assertThatThrownBy(() -> privateSessionService.instructorAdjustPrivateSessionStatus(
                instructorUser.getId(), sNoShow, PrivateSessionStatus.NO_SHOW, "Quá hạn 48h", after48hSNoShow))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("48 giờ");
        assertThatThrownBy(() -> privateSessionService.completePrivateSession(
                instructorUser.getId(), sNoShow, "Quá hạn 48h", false, after48hSNoShow))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("48 giờ");

        // Trong hạn 48h -> HLV chuyển lại NO_SHOW hợp lệ (4 -> 3)
        privateSessionService.instructorAdjustPrivateSessionStatus(
                instructorUser.getId(), sNoShow, PrivateSessionStatus.NO_SHOW,
                "Xác nhận lại học viên không tới", LocalDateTime.of(nextMonday, LocalTime.of(11, 0)));
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(3);

        // Admin điều chỉnh an toàn trạng thái 1-1 kể cả sau 48h: hoàn NO_SHOW -> CONFIRMED tự động cộng lại +1 buổi (3 -> 4), rồi chuyển lại NO_SHOW (4 -> 3)
        assertThatThrownBy(() -> privateSessionService.adminAdjustPrivateSessionStatus(
                staffUser.getId(), sNoShow, PrivateSessionStatus.CONFIRMED, "   ", after48hSNoShow))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("lý do điều chỉnh");

        privateSessionService.adminAdjustPrivateSessionStatus(
                staffUser.getId(), sNoShow, PrivateSessionStatus.CONFIRMED, "Admin hoàn trạng thái sau 48h", after48hSNoShow);
        assertThat(privateSessionRepository.findById(sNoShow).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CONFIRMED);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(4);

        // Không cho Admin chuyển buổi chưa tới giờ sang COMPLETED
        assertThatThrownBy(() -> privateSessionService.adminAdjustPrivateSessionStatus(
                staffUser.getId(), sNoShow, PrivateSessionStatus.COMPLETED, "Thử trước giờ", LocalDateTime.of(nextMonday, LocalTime.of(8, 30))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Chưa đến giờ bắt đầu");

        privateSessionService.adminAdjustPrivateSessionStatus(
                staffUser.getId(), sNoShow, PrivateSessionStatus.NO_SHOW, "Admin chốt lại vắng mặt sau 48h", after48hSNoShow);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(3);

        // Buổi 2 (10:00-11:00): Hủy trước >= 12h -> miễn phí, vẫn còn 3 buổi (BR-007), tự động gán Phòng kèm riêng 1-1
        Long s2 = bookWithPackage(enrollment.getId(), LocalTime.of(10, 0), LocalTime.of(11, 0));
        privateSessionService.confirmPrivateSession(instructorUser.getId(), s2, null, false);
        assertThat(privateSessionRepository.findByIdWithDetails(s2).orElseThrow().getRoom().getId())
                .isEqualTo(privateRoom.getId());
        LocalDateTime thirteenHoursBefore = LocalDateTime.of(nextMonday, LocalTime.of(10, 0)).minusHours(13);
        privateSessionService.cancelByStudent(studentUser.getId(), s2, "Bận đột xuất sớm", thirteenHoursBefore);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(3);

        // Buổi 3 (12:00-13:00): Hủy sát giờ < 12h -> trừ 1 buổi, còn 2 buổi (BR-007)
        Long s3 = bookWithPackage(enrollment.getId(), LocalTime.of(12, 0), LocalTime.of(13, 0));
        privateSessionService.confirmPrivateSession(instructorUser.getId(), s3, null, false);
        LocalDateTime twoHoursBefore = LocalDateTime.of(nextMonday, LocalTime.of(12, 0)).minusHours(2);
        String lateCancelMsg = privateSessionService.cancelByStudent(studentUser.getId(), s3, "Kẹt xe", twoHoursBefore);
        assertThat(lateCancelMsg).contains("trừ 1 buổi");
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(2);

        // Buổi 4 (14:00-15:00): HLV báo bận trước giờ học -> không trừ buổi, vẫn còn 2 buổi (BR-007)
        Long s4 = bookWithPackage(enrollment.getId(), LocalTime.of(14, 0), LocalTime.of(15, 0));
        privateSessionService.confirmPrivateSession(instructorUser.getId(), s4, null, false);
        privateSessionService.cancelByInstructor(instructorUser.getId(), s4, "HLV đi giải đấu", false);
        assertThat(privateSessionRepository.findById(s4).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR);
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getRemainingSessions()).isEqualTo(2);

        // Edge Case #1: Đặt lẻ quá hạn thanh toán -> tự hủy hóa đơn & nhả slot
        PrivateSessionBookingForm singleForm = new PrivateSessionBookingForm();
        singleForm.setInstructorProfileId(instructorProfile.getId());
        singleForm.setMartialArtId(tkd.getId());
        singleForm.setSessionDate(nextMonday);
        singleForm.setStartTime(LocalTime.of(16, 0));
        singleForm.setEndTime(LocalTime.of(17, 0));
        Long expiredPsId = privateSessionService.bookPrivateSession(studentUser.getId(), singleForm);
        privateSessionService.confirmPrivateSession(instructorUser.getId(), expiredPsId, null, false);

        Invoice unpaidInv = invoiceRepository.findByPrivateSessionId(expiredPsId).orElseThrow();
        int released = privateSessionService.releaseExpiredAwaitingPaymentSessions(unpaidInv.getDueDate().plusMinutes(5));
        assertThat(released).isEqualTo(1);
        assertThat(privateSessionRepository.findById(expiredPsId).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CANCELLED_BY_STUDENT);
        assertThat(invoiceRepository.findById(unpaidInv.getId()).orElseThrow().getStatus())
                .isEqualTo(InvoiceStatus.CANCELLED);

        // Verify mapping của 2 Entity cuối (BeltPromotion + UserBelt.beltPromotion + Review) trên H2
        PrivateSession completedSession = privateSessionRepository.findById(s1).orElseThrow();
        BeltPromotion promotion = new BeltPromotion(studentProfile, tkdWhite, tkdYellow, instructorProfile);
        promotion.setPrivateSession(completedSession);
        promotion.setStatus(BeltPromotionStatus.SCHEDULED);
        promotion = beltPromotionRepository.save(promotion);

        UserBelt userBelt = new UserBelt(studentUser, tkdYellow, LocalDate.now(), true);
        userBelt.setBeltPromotion(promotion);
        userBelt.setCertificateCode("CERT-TKD-S3-999999");
        userBelt = userBeltRepository.save(userBelt);
        assertThat(userBelt.getBeltPromotion().getId()).isEqualTo(promotion.getId());

        Review review = new Review(studentProfile, 5, "HLV hướng dẫn cực kỳ tận tâm");
        review.setPrivateSession(completedSession);
        review = reviewRepository.save(review);
        assertThat(reviewRepository.existsByPrivateSessionId(completedSession.getId())).isTrue();
    }

    @Test
    void mvcViewsAndAvailableSlotsApiShouldRenderCleanlyAndEnforceRbac() throws Exception {
        InstructorAvailabilityForm availForm = new InstructorAvailabilityForm();
        availForm.setRecurring(true);
        availForm.setDayOfWeek(1);
        availForm.setStartTime(LocalTime.of(9, 0));
        availForm.setEndTime(LocalTime.of(11, 0));
        privateSessionService.createAvailability(instructorUser.getId(), availForm);

        entityManager.flush();
        entityManager.clear();

        CustomUserDetails instructorPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("hlv.s3@lacviet.vn").orElseThrow());
        CustomUserDetails studentPrincipal = new CustomUserDetails(
                userRepository.findByEmailIgnoreCaseWithRoles("student.s3@lacviet.vn").orElseThrow());

        mockMvc.perform(get("/instructor/availabilities").with(user(instructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/availabilities"))
                .andExpect(content().string(containsString("09:00 - 11:00")));

        mockMvc.perform(get("/instructor/private-sessions").with(user(instructorPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("instructor/private-sessions"));

        mockMvc.perform(get("/student/private-sessions").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/private-sessions"))
                .andExpect(content().string(containsString("HLV Kèm Riêng")));

        mockMvc.perform(get("/student/schedule").with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/schedule"))
                .andExpect(content().string(containsString("Buổi Kèm riêng 1-1 sắp tới")));

        // REST AJAX endpoint /api/v1/instructors/{id}/available-slots trả JSON chuẩn
        mockMvc.perform(get("/api/v1/instructors/" + instructorProfile.getId() + "/available-slots")
                        .param("date", nextMonday.toString())
                        .with(user(studentPrincipal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].timeRangeLabel").value("09:00 - 11:00"))
                .andExpect(jsonPath("$[0].durationMinutes").value(120));

        // RBAC: Học viên không được vào trang HLV
        mockMvc.perform(get("/instructor/availabilities").with(user(studentPrincipal)))
                .andExpect(status().isForbidden());
    }

    private Long bookWithPackage(Long enrollmentId, LocalTime start, LocalTime end) {
        PrivateSessionBookingForm form = new PrivateSessionBookingForm();
        form.setInstructorProfileId(instructorProfile.getId());
        form.setMartialArtId(tkd.getId());
        form.setEnrollmentId(enrollmentId);
        form.setSessionDate(nextMonday);
        form.setStartTime(start);
        form.setEndTime(end);
        return privateSessionService.bookPrivateSession(studentUser.getId(), form);
    }
}
