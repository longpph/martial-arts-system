package com.martialartssystem.finance;

import com.martialartssystem.dto.finance.ClassTransferForm;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PauseEnrollmentForm;
import com.martialartssystem.dto.training.AttendanceEntryForm;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.Payment;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.TrialRequest;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.PaymentRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.TrialRequestRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.ClassTransferRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.finance.EnrollmentService;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.finance.PaymentService;
import com.martialartssystem.service.progression.TrialRequestService;
import com.martialartssystem.service.training.AttendanceService;
import com.martialartssystem.service.training.MartialClassService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Sprint2OperationsAndFinanceIntegrationTest {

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
        private StaffProfileRepository staffProfileRepository;
        @Autowired
        private MartialArtRepository martialArtRepository;
        @Autowired
        private BeltRankRepository beltRankRepository;
        @Autowired
        private TrainingRoomRepository trainingRoomRepository;
        @Autowired
        private InstructorSpecialtyRepository instructorSpecialtyRepository;
        @Autowired
        private TuitionPackageRepository tuitionPackageRepository;
        @Autowired
        private ClassSessionRepository classSessionRepository;
        @Autowired
        private EnrollmentRepository enrollmentRepository;
        @Autowired
        private ClassTransferRepository classTransferRepository;
        @Autowired
        private InvoiceRepository invoiceRepository;
        @Autowired
        private PaymentRepository paymentRepository;
        @Autowired
        private UserBeltRepository userBeltRepository;
        @Autowired
        private TrialRequestRepository trialRequestRepository;
        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private MartialClassService martialClassService;
        @Autowired
        private TrialRequestService trialRequestService;
        @Autowired
        private EnrollmentService enrollmentService;
        @Autowired
        private InvoiceService invoiceService;
        @Autowired
        private PaymentService paymentService;
        @Autowired
        private AttendanceService attendanceService;
        @Autowired
        private ImageStorageService imageStorageService;

        private User adminUser;
        private User staffUser;
        private User hlvUser;
        private User student1User;
        private User student2User;
        private StudentProfile student1;
        private StudentProfile student2;
        private InstructorProfile hlvProfile;
        private MartialArt tkd;
        private MartialArt boxing;
        private TrainingRoom roomA;
        private TuitionPackage groupPkg;
        private Long tkdClass1Id;
        private Long tkdClass2Id;
        private Long boxingClassId;

        @BeforeEach
        void setUp() {
                for (RoleCode code : RoleCode.values()) {
                        roleRepository.findByCode(code)
                                        .orElseGet(() -> roleRepository.save(
                                                        new Role(code, code.getDisplayName(), code.getDisplayName())));
                }
                Role adminRole = roleRepository.findByCode(RoleCode.ROLE_ADMIN).orElseThrow();
                Role staffRole = roleRepository.findByCode(RoleCode.ROLE_STAFF).orElseThrow();
                Role hlvRole = roleRepository.findByCode(RoleCode.ROLE_INSTRUCTOR).orElseThrow();
                Role stuRole = roleRepository.findByCode(RoleCode.ROLE_STUDENT).orElseThrow();

                adminUser = userRepository.save(
                                new User("admin.s2@lacviet.vn", passwordEncoder.encode("Secret@123"), "Admin S2"));
                userRoleRepository.save(new UserRole(adminUser, adminRole));

                staffUser = userRepository.save(
                                new User("staff.s2@lacviet.vn", passwordEncoder.encode("Secret@123"), "Staff S2"));
                userRoleRepository.save(new UserRole(staffUser, staffRole));
                staffProfileRepository.save(
                                new StaffProfile(staffUser, "NV-S2", StaffPosition.RECEPTIONIST, LocalDate.now()));

                hlvUser = userRepository
                                .save(new User("hlv.s2@lacviet.vn", passwordEncoder.encode("Secret@123"), "HLV S2"));
                userRoleRepository.save(new UserRole(hlvUser, hlvRole));
                hlvProfile = instructorProfileRepository.save(new InstructorProfile(hlvUser, "HLV-S2"));

                student1User = userRepository.save(
                                new User("stu1.s2@lacviet.vn", passwordEncoder.encode("Secret@123"), "Học Viên Một"));
                userRoleRepository.save(new UserRole(student1User, stuRole));
                student1 = studentProfileRepository.save(new StudentProfile(student1User, "HV-S2-01", LocalDate.now()));

                student2User = userRepository.save(
                                new User("stu2.s2@lacviet.vn", passwordEncoder.encode("Secret@123"), "Học Viên Hai"));
                userRoleRepository.save(new UserRole(student2User, stuRole));
                student2 = studentProfileRepository.save(new StudentProfile(student2User, "HV-S2-02", LocalDate.now()));

                tkd = martialArtRepository.save(new MartialArt("TKD-S2", "Taekwondo S2", true));
                boxing = martialArtRepository.save(new MartialArt("BOX-S2", "Boxing S2", false));
                beltRankRepository.save(new BeltRank(tkd, "Đai Trắng", "#F8FAFC", 1));
                beltRankRepository.save(new BeltRank(tkd, "Đai Vàng", "#EAB308", 2));

                instructorSpecialtyRepository.save(new InstructorSpecialty(hlvProfile, tkd));
                instructorSpecialtyRepository.save(new InstructorSpecialty(hlvProfile, boxing));

                roomA = new TrainingRoom("RM-S2", "Sàn S2", RoomType.TATAMI, 20);
                roomA.setStatus(RoomStatus.ACTIVE);
                roomA = trainingRoomRepository.save(roomA);

                groupPkg = new TuitionPackage("PKG-S2-1M", "Gói Nhóm 1 Tháng", PackageType.GROUP_MONTHLY,
                                new BigDecimal("850000.00"));
                groupPkg.setDurationDays(30);
                groupPkg = tuitionPackageRepository.save(groupPkg);

                tkdClass1Id = createOpenClass("TKD-S2-C1", tkd.getId(), 1, null, null, 1, LocalTime.of(18, 0),
                                LocalTime.of(19, 30));
                tkdClass2Id = createOpenClass("TKD-S2-C2", tkd.getId(), 10, null, null, 3, LocalTime.of(18, 0),
                                LocalTime.of(19, 30));
                boxingClassId = createOpenClass("BOX-S2-C1", boxing.getId(), 10, null, null, 5, LocalTime.of(18, 0),
                                LocalTime.of(19, 30));

                entityManager.flush();
                entityManager.clear();
        }

        @Test
        void trialRequestShouldFlowFromGuestSubmissionToStudentConversion() throws Exception {
                mockMvc.perform(get("/trial-requests/new"))
                                .andExpect(status().isOk())
                                .andExpect(view().name("public/trial-request-form"));

                mockMvc.perform(post("/trial-requests")
                                .with(csrf())
                                .param("fullName", "Trần Quốc Khánh")
                                .param("phone", "0912345678")
                                .param("email", "khanh.trial@lacviet.vn")
                                .param("martialArtId", tkd.getId().toString())
                                .param("preferredScheduleNote", "Tối thứ 2"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/trial-requests/new"));

                List<TrialRequest> allTrials = trialRequestRepository.findAllWithDetails();
                assertThat(allTrials).hasSize(1);
                TrialRequest trial = allTrials.get(0);
                assertThat(trial.getStatus()).isEqualTo(TrialRequestStatus.NEW);

                List<ClassSession> tkdSessions = classSessionRepository.findByMartialClassIdWithDetails(tkdClass1Id);
                ClassSession pastSession = tkdSessions.stream()
                                .filter(s -> !LocalDateTime.of(s.getSessionDate(), s.getStartTime())
                                                .isAfter(LocalDateTime.now()))
                                .findFirst()
                                .orElse(null);
                Long upcomingSessionId = tkdSessions.stream()
                                .filter(s -> LocalDateTime.of(s.getSessionDate(), s.getStartTime())
                                                .isAfter(LocalDateTime.now()))
                                .findFirst()
                                .orElseThrow()
                                .getId();

                // Siết luồng NEW -> CONTACTED -> SCHEDULED -> CONVERTED: chặn nhảy bước
                assertThatThrownBy(() -> trialRequestService.scheduleSession(
                                trial.getId(), upcomingSessionId, staffUser.getId(), "Nhảy bước từ NEW"))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("Đã liên hệ");
                assertThatThrownBy(() -> trialRequestService.convertToStudent(trial.getId(), staffUser.getId()))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("xếp buổi học thử");

                trialRequestService.markContacted(trial.getId(), staffUser.getId(), "Đã gọi xác nhận");

                // Không được xếp buổi học thử vào buổi đã bắt đầu/diễn ra trong quá khứ
                if (pastSession != null) {
                        Long pastSessionId = pastSession.getId();
                        assertThatThrownBy(() -> trialRequestService.scheduleSession(
                                        trial.getId(), pastSessionId, staffUser.getId(), "Xếp buổi quá khứ"))
                                        .isInstanceOf(BusinessRuleException.class)
                                        .hasMessageContaining("đã bắt đầu");
                }

                // Đang CONTACTED nhưng chưa xếp buổi -> vẫn chặn chuyển thành Học viên
                assertThatThrownBy(() -> trialRequestService.convertToStudent(trial.getId(), staffUser.getId()))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("xếp buổi học thử");

                trialRequestService.scheduleSession(trial.getId(), upcomingSessionId, staffUser.getId(),
                                "Xếp buổi sắp tới");

                // Nếu hủy buổi học đã xếp cho yêu cầu học thử -> tự động trả về CONTACTED
                martialClassService.cancelSession(tkdClass1Id, upcomingSessionId, "Bảo trì sàn");
                TrialRequest revertedTrial = trialRequestRepository.findById(trial.getId()).orElseThrow();
                assertThat(revertedTrial.getStatus()).isEqualTo(TrialRequestStatus.CONTACTED);
                assertThat(revertedTrial.getScheduledSession()).isNull();

                // Xếp lại buổi sắp tới khác và chuyển đổi thành Học viên chính thức
                Long nextUpcomingSessionId = classSessionRepository.findByMartialClassIdWithDetails(tkdClass2Id)
                                .stream()
                                .filter(s -> LocalDateTime.of(s.getSessionDate(), s.getStartTime())
                                                .isAfter(LocalDateTime.now()))
                                .findFirst()
                                .orElseThrow()
                                .getId();
                trialRequestService.scheduleSession(trial.getId(), nextUpcomingSessionId, staffUser.getId(),
                                "Xếp lại buổi thứ 4");

                String studentInfo = trialRequestService.convertToStudent(trial.getId(), staffUser.getId());
                assertThat(studentInfo).contains("khanh.trial@lacviet.vn");

                TrialRequest converted = trialRequestRepository.findById(trial.getId()).orElseThrow();
                assertThat(converted.getStatus()).isEqualTo(TrialRequestStatus.CONVERTED);
                User newStudentUser = userRepository.findByEmailIgnoreCaseWithRoles("khanh.trial@lacviet.vn")
                                .orElseThrow();
                assertThat(studentProfileRepository.findByUserId(newStudentUser.getId())).isPresent();
        }

        @Test
        void bankTransferAndCashPaymentShouldPreventDuplicateConfirmationActivateEnrollmentAndInitWhiteBeltOnlyForBeltArts() {
                // 1. Student 1 tự ghi danh lớp Taekwondo (maxStudents = 1)
                GroupEnrollmentForm tkdForm = new GroupEnrollmentForm();
                tkdForm.setMartialClassId(tkdClass1Id);
                tkdForm.setTuitionPackageId(groupPkg.getId());
                Long invoiceId = enrollmentService.enrollGroupClass(tkdForm, student1User.getId(), false);

                // 2. Staff xác nhận thanh toán chuyển khoản -> PAID + Enrollment ACTIVE + Tự động khởi tạo Đai Trắng Taekwondo!
                paymentService.confirmOfflinePaymentByStaff(
                                invoiceId, PaymentMethod.BANK_TRANSFER, "CK-TKD-01", "Đã nhận chuyển khoản",
                                staffUser.getId());

                Invoice paidInvoice = invoiceRepository.findByIdWithDetails(invoiceId).orElseThrow();
                assertThat(paidInvoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
                assertThat(paidInvoice.getEnrollment().getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);

                UserBelt whiteBelt = userBeltRepository
                                .findCurrentByUserIdAndMartialArtId(student1User.getId(), tkd.getId())
                                .orElseThrow();
                assertThat(whiteBelt.getBeltRank().getLevelOrder()).isEqualTo(1);

                // Xác nhận thu trùng lần 2 -> bị chặn BR-005, không nhân đôi đai
                assertThatThrownBy(() -> paymentService.confirmOfflinePaymentByStaff(
                                invoiceId, PaymentMethod.BANK_TRANSFER, "CK-TKD-02", "Thu trùng",
                                staffUser.getId()))
                                .isInstanceOf(BusinessRuleException.class);
                assertThat(userBeltRepository.findCurrentBeltsByUserId(student1User.getId())).hasSize(1);

                // 3. Student 2 ghi danh vào lớp tkdClass1 (đã đủ 1/1 chỗ) -> phải bị chặn BR-004!
                GroupEnrollmentForm fullForm = new GroupEnrollmentForm();
                fullForm.setMartialClassId(tkdClass1Id);
                fullForm.setTuitionPackageId(groupPkg.getId());
                assertThatThrownBy(() -> enrollmentService.enrollGroupClass(fullForm, student2User.getId(), false))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("đủ sĩ số");

                // 4. Student 2 ghi danh lớp Boxing (has_belt_system = false) + Staff thu tiền mặt CASH -> KHÔNG tạo UserBelt!
                GroupEnrollmentForm boxForm = new GroupEnrollmentForm();
                boxForm.setStudentProfileId(student2.getId());
                boxForm.setMartialClassId(boxingClassId);
                boxForm.setTuitionPackageId(groupPkg.getId());
                Long boxInvoiceId = enrollmentService.enrollGroupClass(boxForm, staffUser.getId(), true);

                paymentService.confirmOfflinePaymentByStaff(boxInvoiceId, PaymentMethod.CASH, null, "Thu đủ tiền mặt",
                                staffUser.getId());
                assertThat(userBeltRepository.findCurrentBeltsByUserId(student2User.getId())).isEmpty();
        }

        @Test
        void pauseTransferAttendance48hAndAdminOnlyRefundShouldFollowBusinessRules() throws Exception {
                // Ghi danh & kích hoạt Student 1 vào lớp TKD 1
                GroupEnrollmentForm form = new GroupEnrollmentForm();
                form.setStudentProfileId(student1.getId());
                form.setMartialClassId(tkdClass1Id);
                form.setTuitionPackageId(groupPkg.getId());
                form.setStartDate(LocalDate.of(2026, 12, 1));
                Long invoiceId = enrollmentService.enrollGroupClass(form, staffUser.getId(), true);
                paymentService.confirmOfflinePaymentByStaff(invoiceId, PaymentMethod.CASH, null, "Đã thu",
                                staffUser.getId());

                Enrollment enrollment = invoiceRepository.findByIdWithDetails(invoiceId).orElseThrow().getEnrollment();
                LocalDate originalEndDate = enrollment.getEndDate();

                // BR-006: Chặn bảo lưu lùi ngày về quá khứ
                LocalDate today = LocalDate.now();
                PauseEnrollmentForm backdatedPause = new PauseEnrollmentForm();
                backdatedPause.setPauseStartDate(today.minusDays(2));
                backdatedPause.setPauseDays(14);
                assertThatThrownBy(() -> enrollmentService.pauseEnrollment(enrollment.getId(), backdatedPause))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("lùi về quá khứ");

                // BR-006: Bảo lưu 14 ngày -> Mở lại sau đúng 10 ngày -> endDate tự cộng đúng 10 ngày
                PauseEnrollmentForm pauseForm = new PauseEnrollmentForm();
                pauseForm.setPauseStartDate(today);
                pauseForm.setPauseDays(14);
                enrollmentService.pauseEnrollment(enrollment.getId(), pauseForm);
                enrollmentService.resumeEnrollment(enrollment.getId(), today.plusDays(10));

                Enrollment resumed = enrollmentRepository.findById(enrollment.getId()).orElseThrow();
                assertThat(resumed.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
                assertThat(resumed.getEndDate()).isEqualTo(originalEndDate.plusDays(10));
                assertThat(resumed.getPauseCount()).isEqualTo(1);

                // Bảo lưu lần 2 phải bị chặn (tối đa 1 lần / kỳ hạn)
                assertThatThrownBy(() -> enrollmentService.pauseEnrollment(enrollment.getId(), pauseForm))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("tối đa 1 lần");

                // BR-006 & ADR-013: Chuyển lớp từ tkdClass1 sang tkdClass2 -> cập nhật
                // enrollment + ghi log class_transfers
                ClassTransferForm transferForm = new ClassTransferForm();
                transferForm.setTargetClassId(tkdClass2Id);
                transferForm.setReason("Chuyển sang lịch thứ 4");
                enrollmentService.transferClass(enrollment.getId(), transferForm, staffUser.getId());

                assertThat(classTransferRepository.findByEnrollmentIdWithDetails(enrollment.getId())).hasSize(1);
                assertThat(enrollmentRepository.findByIdWithDetails(enrollment.getId()).orElseThrow().getMartialClass()
                                .getId())
                                .isEqualTo(tkdClass2Id);

                // BR-008: Điểm danh buổi học của tkdClass2
                ClassSession session = classSessionRepository.findByMartialClassIdWithDetails(tkdClass2Id).get(0);
                SessionAttendanceForm attForm = new SessionAttendanceForm();
                attForm.setTopic("Bài quyền căn bản");
                AttendanceEntryForm entry = new AttendanceEntryForm();
                entry.setStudentProfileId(student1.getId());
                entry.setStatus(AttendanceStatus.PRESENT);
                entry.setInstructorNote("Tập trung tốt");
                attForm.setEntries(List.of(entry));

                LocalDateTime beforeStart = LocalDateTime.of(session.getSessionDate(), session.getStartTime())
                                .minusHours(1);
                LocalDateTime within48h = LocalDateTime.of(session.getSessionDate(), session.getEndTime()).plusHours(2);
                LocalDateTime after48h = LocalDateTime.of(session.getSessionDate(), session.getEndTime()).plusHours(49);

                // HLV và cả Admin điểm danh trước giờ bắt đầu -> đều bị chặn BR-008
                assertThatThrownBy(() -> attendanceService.saveSessionAttendance(
                                session.getId(), attForm, hlvUser.getId(), false, beforeStart))
                                .isInstanceOf(BusinessRuleException.class);
                assertThatThrownBy(() -> attendanceService.saveSessionAttendance(
                                session.getId(), attForm, adminUser.getId(), true, beforeStart))
                                .isInstanceOf(BusinessRuleException.class);

                // Chặn gian lận điểm danh học viên KHÔNG thuộc lớp (student2 không nằm trong tkdClass2)
                SessionAttendanceForm outsiderForm = new SessionAttendanceForm();
                AttendanceEntryForm outsiderEntry = new AttendanceEntryForm();
                outsiderEntry.setStudentProfileId(student2.getId());
                outsiderEntry.setStatus(AttendanceStatus.PRESENT);
                outsiderForm.setEntries(List.of(outsiderEntry));
                assertThatThrownBy(() -> attendanceService.saveSessionAttendance(
                                session.getId(), outsiderForm, hlvUser.getId(), false, within48h))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("không thuộc danh sách lớp");

                // HLV điểm danh trong vòng 48h -> thành công & buổi chuyển COMPLETED
                attendanceService.saveSessionAttendance(session.getId(), attForm, hlvUser.getId(), false, within48h);
                assertThat(classSessionRepository.findById(session.getId()).orElseThrow().getStatus())
                                .isEqualTo(ClassSessionStatus.COMPLETED);

                // HLV sửa sau 48h -> bị chặn; Admin sửa sau 48h -> được phép
                assertThatThrownBy(() -> attendanceService.saveSessionAttendance(
                                session.getId(), attForm, hlvUser.getId(), false, after48h))
                                .isInstanceOf(BusinessRuleException.class);
                attendanceService.saveSessionAttendance(session.getId(), attForm, adminUser.getId(), true, after48h);

                // Học viên xem /student/schedule, /student/enrollments, /student/invoices thành
                // công với open-in-view=false
                entityManager.flush();
                entityManager.clear();
                CustomUserDetails stuPrincipal = new CustomUserDetails(
                                userRepository.findByEmailIgnoreCaseWithRoles("stu1.s2@lacviet.vn").orElseThrow());
                mockMvc.perform(get("/student/schedule").with(user(stuPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("student/schedule"));
                mockMvc.perform(get("/student/enrollments").with(user(stuPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("student/enrollments"));
                mockMvc.perform(get("/student/invoices").with(user(stuPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("student/invoices"));
                mockMvc.perform(get("/student/invoices/" + invoiceId).with(user(stuPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("student/invoice-detail"));

                // HLV xem /instructor/sessions và /instructor/sessions/{id}/attendance thành
                // công
                CustomUserDetails hlvPrincipal = new CustomUserDetails(
                                userRepository.findByEmailIgnoreCaseWithRoles("hlv.s2@lacviet.vn").orElseThrow());
                mockMvc.perform(get("/instructor/sessions").with(user(hlvPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("instructor/sessions"));
                mockMvc.perform(get("/instructor/sessions/" + session.getId() + "/attendance").with(user(hlvPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("instructor/attendance"));

                // Staff xem /staff/trial-requests, /staff/enrollments, /staff/enrollments/new,
                // /staff/invoices, /staff/invoices/{id}
                CustomUserDetails staffPrincipal = new CustomUserDetails(
                                userRepository.findByEmailIgnoreCaseWithRoles("staff.s2@lacviet.vn").orElseThrow());
                mockMvc.perform(get("/staff/trial-requests").with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/trial-requests"));
                mockMvc.perform(get("/staff/enrollments").with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/enrollments"));
                mockMvc.perform(get("/staff/enrollments/new").with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/enrollment-form"));
                mockMvc.perform(get("/staff/enrollments/" + enrollment.getId() + "/transfer")
                                .with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/transfer-form"));
                mockMvc.perform(get("/staff/invoices").with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/invoices"));
                mockMvc.perform(get("/staff/invoices/" + invoiceId).with(user(staffPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("staff/invoice-detail"));

                // Staff gọi POST /admin/invoices/{id}/refund bị chặn 403; Admin duyệt hoàn tiền
                // -> REFUNDED
                mockMvc.perform(post("/admin/invoices/" + invoiceId + "/refund")
                                .with(user(staffPrincipal))
                                .with(csrf())
                                .param("reason", "Staff không có quyền"))
                                .andExpect(status().isForbidden());

                invoiceService.refundPaidInvoice(invoiceId, adminUser.getId(), "Duyệt hoàn tiền chính đáng");
                assertThat(invoiceRepository.findById(invoiceId).orElseThrow().getStatus())
                                .isEqualTo(InvoiceStatus.REFUNDED);
                List<Payment> payments = paymentRepository.findByInvoiceIdWithReceiver(invoiceId);
                assertThat(payments).allMatch(p -> p.getStatus() == PaymentStatus.REFUNDED);
                assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getStatus())
                                .isEqualTo(EnrollmentStatus.CANCELLED);
        }

        @Test
        void bankTransferProofShouldLockAwaitingStaffConfirmationAndShowOnStaffCheck() throws Exception {
                GroupEnrollmentForm tkdForm = new GroupEnrollmentForm();
                tkdForm.setMartialClassId(tkdClass2Id);
                tkdForm.setTuitionPackageId(groupPkg.getId());
                Long invoiceId = enrollmentService.enrollGroupClass(tkdForm, student1User.getId(), false);

                CustomUserDetails stuPrincipal = new CustomUserDetails(
                                userRepository.findByEmailIgnoreCaseWithRoles("stu1.s2@lacviet.vn").orElseThrow());
                CustomUserDetails staffPrincipal = new CustomUserDetails(
                                userRepository.findByEmailIgnoreCaseWithRoles("staff.s2@lacviet.vn").orElseThrow());

                String uploadedUrl = null;
                try {
                        MockMultipartFile receipt1 = new MockMultipartFile(
                                        "proofImage", "bill-1.png", "image/png", new byte[] { 1, 2, 3, 4 });
                        mockMvc.perform(multipart("/student/invoices/" + invoiceId + "/bank-transfer-proof")
                                        .file(receipt1)
                                        .with(user(stuPrincipal))
                                        .with(csrf()))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/student/invoices/" + invoiceId));

                        List<Payment> afterFirst = paymentRepository.findByInvoiceIdWithReceiver(invoiceId);
                        assertThat(afterFirst).hasSize(1);
                        Payment firstPending = afterFirst.get(0);
                        uploadedUrl = firstPending.getProofImageUrl();
                        assertThat(firstPending.getStatus()).isEqualTo(PaymentStatus.PENDING);
                        assertThat(firstPending.getPaymentMethod()).isEqualTo(PaymentMethod.BANK_TRANSFER);
                        assertThat(uploadedUrl).startsWith("/uploads/payment-proofs/");

                        // Trang Học viên chuyển sang trạng thái chờ Staff xác nhận, ẩn nút gửi ảnh
                        mockMvc.perform(get("/student/invoices/" + invoiceId).with(user(stuPrincipal)))
                                        .andExpect(status().isOk())
                                        .andExpect(content().string(org.hamcrest.Matchers.containsString(
                                                        "Đang chờ Lễ tân / Quản trị viên xác nhận")))
                                        .andExpect(content().string(org.hamcrest.Matchers.not(
                                                        org.hamcrest.Matchers.containsString("Gửi ảnh minh chứng chuyển khoản"))));

                        // Cố gửi lặp lần 2 bị chặn ở tầng Service (chống spam PENDING)
                        MockMultipartFile receipt2 = new MockMultipartFile(
                                        "proofImage", "bill-2.jpg", "image/jpeg", new byte[] { 5, 6, 7, 8 });
                        assertThatThrownBy(() -> paymentService.submitStudentBankTransferProof(
                                        invoiceId, student1User.getId(), receipt2))
                                        .isInstanceOf(BusinessRuleException.class)
                                        .hasMessageContaining("đang chờ Lễ tân xác nhận");
                        assertThat(paymentRepository.findByInvoiceIdWithReceiver(invoiceId)).hasSize(1);

                        // Trang Staff hiển thị hình ảnh minh chứng và nút xác nhận trực tiếp
                        mockMvc.perform(get("/staff/invoices/" + invoiceId).with(user(staffPrincipal)))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("staff/invoice-detail"))
                                        .andExpect(content().string(org.hamcrest.Matchers.containsString(uploadedUrl)))
                                        .andExpect(content().string(org.hamcrest.Matchers.containsString(
                                                        "Xác nhận Đã thanh toán &amp; Kích hoạt khóa học")));

                        // Staff xác nhận thu chuyển khoản -> nâng cấp thẳng dòng PENDING lên SUCCESS, giữ ảnh minh chứng
                        paymentService.confirmOfflinePaymentByStaff(
                                        invoiceId, PaymentMethod.BANK_TRANSFER, null, "Đã nhận sao kê VCB",
                                        staffUser.getId());

                        List<Payment> afterConfirm = paymentRepository.findByInvoiceIdWithReceiver(invoiceId);
                        assertThat(afterConfirm).hasSize(1);
                        Payment confirmed = afterConfirm.get(0);
                        assertThat(confirmed.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
                        assertThat(confirmed.getProofImageUrl()).isEqualTo(uploadedUrl);
                        assertThat(confirmed.getNote()).isEqualTo("Đã nhận sao kê VCB");
                        assertThat(invoiceRepository.findById(invoiceId).orElseThrow().getStatus())
                                        .isEqualTo(InvoiceStatus.PAID);
                } finally {
                        if (uploadedUrl != null) {
                                imageStorageService.deleteManagedImage(uploadedUrl);
                        }
                }
        }

        private Long createOpenClass(
                        String code, Long martialArtId, int maxStudents, Long minBeltId, Long maxBeltId,
                        int dayOfWeek, LocalTime start, LocalTime end) {
                MartialClassForm cf = new MartialClassForm();
                cf.setClassCode(code);
                cf.setName("Lớp " + code);
                cf.setMartialArtId(martialArtId);
                cf.setInstructorProfileId(hlvProfile.getId());
                cf.setRoomId(roomA.getId());
                cf.setSkillLevel(SkillLevel.ALL_LEVELS);
                cf.setMinBeltRankId(minBeltId);
                cf.setMaxBeltRankId(maxBeltId);
                cf.setMaxStudents(maxStudents);
                cf.setStartDate(LocalDate.of(2026, 12, 1));
                cf.setEndDate(LocalDate.of(2027, 3, 1));
                Long classId = martialClassService.createClass(cf);

                ClassScheduleForm sf = new ClassScheduleForm();
                sf.setDayOfWeek(dayOfWeek);
                sf.setStartTime(start);
                sf.setEndTime(end);
                martialClassService.addSchedule(classId, sf);
                martialClassService.changeStatus(classId, MartialClassStatus.OPEN);

                GenerateSessionsForm gf = new GenerateSessionsForm();
                gf.setFromDate(LocalDate.of(2026, 12, 1));
                gf.setToDate(LocalDate.of(2026, 12, 20));
                martialClassService.generateSessions(classId, gf);
                return classId;
        }
}
