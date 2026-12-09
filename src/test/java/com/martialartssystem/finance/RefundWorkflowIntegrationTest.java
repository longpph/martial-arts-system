package com.martialartssystem.finance;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.booking.InstructorAvailabilityForm;
import com.martialartssystem.dto.booking.PrivateSessionBookingForm;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
import com.martialartssystem.dto.finance.RefundRequestForm;
import com.martialartssystem.dto.training.AttendanceEntryForm;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.Payment;
import com.martialartssystem.model.finance.RefundRequest;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.PaymentRepository;
import com.martialartssystem.repository.finance.RefundRequestRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.booking.PrivateSessionService;
import com.martialartssystem.service.finance.EnrollmentService;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.finance.PaymentService;
import com.martialartssystem.service.finance.RefundService;
import com.martialartssystem.service.training.AttendanceService;
import com.martialartssystem.service.training.MartialClassService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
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
class RefundWorkflowIntegrationTest {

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
        private InstructorSpecialtyRepository specialtyRepository;
        @Autowired
        private TrainingRoomRepository roomRepository;
        @Autowired
        private TuitionPackageRepository packageRepository;
        @Autowired
        private EnrollmentRepository enrollmentRepository;
        @Autowired
        private InvoiceRepository invoiceRepository;
        @Autowired
        private PaymentRepository paymentRepository;
        @Autowired
        private RefundRequestRepository refundRequestRepository;
        @Autowired
        private ClassSessionRepository classSessionRepository;
        @Autowired
        private PrivateSessionRepository privateSessionRepository;
        @Autowired
        private BeltPromotionRepository beltPromotionRepository;
        @Autowired
        private UserBeltRepository userBeltRepository;
        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private MartialClassService martialClassService;
        @Autowired
        private EnrollmentService enrollmentService;
        @Autowired
        private PaymentService paymentService;
        @Autowired
        private RefundService refundService;
        @Autowired
        private InvoiceService invoiceService;
        @Autowired
        private AttendanceService attendanceService;
        @Autowired
        private PrivateSessionService privateSessionService;

        private User adminUser;
        private User staffUser;
        private User hlvUser;
        private User student1User;
        private User student2User;
        private StudentProfile student1;
        private StudentProfile student2;
        private InstructorProfile hlvProfile;
        private MartialArt tkd;
        private BeltRank whiteBelt;
        private BeltRank yellowBelt;
        private TrainingRoom groupRoom;
        private TrainingRoom privateRoom;
        private TuitionPackage groupPkg;
        private TuitionPackage privatePkg;
        private Long tkdClassId;
        private LocalDate nextMonday;

        @BeforeEach
        void setUp() {
                Role adminRole = ensureRole(RoleCode.ROLE_ADMIN, "Quản trị viên");
                Role staffRole = ensureRole(RoleCode.ROLE_STAFF, "Lễ tân");
                Role hlvRole = ensureRole(RoleCode.ROLE_INSTRUCTOR, "Huấn luyện viên");
                Role stuRole = ensureRole(RoleCode.ROLE_STUDENT, "Học viên");

                adminUser = createUser("admin.ref@lacviet.vn", "Admin Hoàn Tiền", adminRole);
                staffUser = createUser("staff.ref@lacviet.vn", "Staff Hoàn Tiền", staffRole);
                StaffProfile staffProfile = new StaffProfile(staffUser, "NV-REF-01", StaffPosition.RECEPTIONIST,
                                LocalDate.now());
                staffProfileRepository.save(staffProfile);

                hlvUser = createUser("hlv.ref@lacviet.vn", "HLV Hoàn Tiền", hlvRole);
                hlvProfile = new InstructorProfile(hlvUser, "HLV-REF-01");
                hlvProfile.setYearsOfExperience(6);
                hlvProfile.setPrivateHourlyRate(new BigDecimal("400000.00"));
                hlvProfile.setAcceptingPrivate(true);
                hlvProfile = instructorProfileRepository.save(hlvProfile);

                student1User = createUser("stu1.ref@lacviet.vn", "Nguyễn Văn An", stuRole);
                student1 = studentProfileRepository
                                .save(new StudentProfile(student1User, "HV-REF-01", LocalDate.now()));

                student2User = createUser("stu2.ref@lacviet.vn", "Trần Thị Bình", stuRole);
                student2 = studentProfileRepository
                                .save(new StudentProfile(student2User, "HV-REF-02", LocalDate.now()));

                tkd = martialArtRepository.save(new MartialArt("TKD-REF", "Taekwondo Refund", true));
                whiteBelt = new BeltRank(tkd, "Đai Trắng", "#F8FAFC", 1);
                whiteBelt.setMinSessionsRequired(0);
                whiteBelt.setMinMonthsRequired(0);
                whiteBelt = beltRankRepository.save(whiteBelt);

                yellowBelt = new BeltRank(tkd, "Đai Vàng", "#FACC15", 2);
                yellowBelt.setMinSessionsRequired(12);
                yellowBelt.setMinMonthsRequired(1);
                yellowBelt = beltRankRepository.save(yellowBelt);

                InstructorSpecialty spec = new InstructorSpecialty(hlvProfile, tkd);
                spec.setCanTeachGroup(true);
                spec.setCanTeachPrivate(true);
                specialtyRepository.save(spec);

                groupRoom = roomRepository.save(new TrainingRoom("ROOM-GRP-REF", "Sàn Tập Nhóm", RoomType.TATAMI, 20));
                privateRoom = roomRepository
                                .save(new TrainingRoom("ROOM-PRV-REF", "Phòng Kèm 1-1", RoomType.PRIVATE_ZONE, 2));

                groupPkg = new TuitionPackage("PKG-GRP-REF", "Gói Nhóm TKD 1 Tháng", PackageType.GROUP_MONTHLY,
                                new BigDecimal("1000000.00"));
                groupPkg.setMartialArt(tkd);
                groupPkg.setDurationDays(30);
                groupPkg = packageRepository.save(groupPkg);

                privatePkg = new TuitionPackage("PKG-PRV-REF", "Gói Kèm 1-1 10 Buổi", PackageType.PRIVATE_1ON1,
                                new BigDecimal("2000000.00"));
                privatePkg.setMartialArt(tkd);
                privatePkg.setDurationDays(90);
                privatePkg.setTotalSessions(10);
                privatePkg = packageRepository.save(privatePkg);

                nextMonday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

                MartialClassForm classForm = new MartialClassForm();
                classForm.setClassCode("TKD-REF-01");
                classForm.setName("Taekwondo Cơ Bản");
                classForm.setMartialArtId(tkd.getId());
                classForm.setInstructorProfileId(hlvProfile.getId());
                classForm.setRoomId(groupRoom.getId());
                classForm.setSkillLevel(SkillLevel.BEGINNER);
                classForm.setMaxStudents(15);
                classForm.setStartDate(nextMonday);
                tkdClassId = martialClassService.createClass(classForm);

                ClassScheduleForm sched = new ClassScheduleForm();
                sched.setDayOfWeek(1);
                sched.setStartTime(LocalTime.of(18, 0));
                sched.setEndTime(LocalTime.of(19, 30));
                martialClassService.addSchedule(tkdClassId, sched);
                martialClassService.changeStatus(tkdClassId, MartialClassStatus.OPEN);

                GenerateSessionsForm gen = new GenerateSessionsForm();
                gen.setFromDate(nextMonday);
                gen.setToDate(nextMonday.plusWeeks(2));
                martialClassService.generateSessions(tkdClassId, gen);

                InstructorAvailabilityForm avail = new InstructorAvailabilityForm();
                avail.setRecurring(false);
                avail.setSpecificDate(nextMonday);
                avail.setStartTime(LocalTime.of(9, 0));
                avail.setEndTime(LocalTime.of(12, 0));
                privateSessionService.createAvailability(hlvUser.getId(), avail);

                InstructorAvailabilityForm avail2 = new InstructorAvailabilityForm();
                avail2.setRecurring(false);
                avail2.setSpecificDate(nextMonday.plusDays(1));
                avail2.setStartTime(LocalTime.of(9, 0));
                avail2.setEndTime(LocalTime.of(12, 0));
                privateSessionService.createAvailability(hlvUser.getId(), avail2);

                entityManager.flush();
                entityManager.clear();
        }

        @Test
        void groupRefundShouldEnforce7DaysZeroAttendanceAnd30PercentFeeAnd2LevelApproval() throws Exception {
                GroupEnrollmentForm form = new GroupEnrollmentForm();
                form.setStudentProfileId(student1.getId());
                form.setMartialClassId(tkdClassId);
                form.setTuitionPackageId(groupPkg.getId());
                form.setStartDate(nextMonday);
                Long invoiceId = enrollmentService.enrollGroupClass(form, student1User.getId(), false);
                paymentService.confirmOfflinePaymentByStaff(invoiceId, PaymentMethod.BANK_TRANSFER, "REF-BANK-01",
                                "Đã nhận", staffUser.getId());

                Enrollment enrollment = invoiceRepository.findByIdWithDetails(invoiceId).orElseThrow().getEnrollment();
                ClassSession firstSession = classSessionRepository.findByMartialClassIdWithDetails(tkdClassId).get(0);
                BeltPromotion scheduledPromo = new BeltPromotion(student1, whiteBelt, yellowBelt, hlvProfile);
                scheduledPromo.setClassSession(firstSession);
                scheduledPromo.setStatus(BeltPromotionStatus.SCHEDULED);
                scheduledPromo = beltPromotionRepository.save(scheduledPromo);

                entityManager.flush();
                entityManager.clear();

                CustomUserDetails stu1Principal = loadPrincipal("stu1.ref@lacviet.vn");
                CustomUserDetails stu2Principal = loadPrincipal("stu2.ref@lacviet.vn");
                CustomUserDetails staffPrincipal = loadPrincipal("staff.ref@lacviet.vn");
                CustomUserDetails adminPrincipal = loadPrincipal("admin.ref@lacviet.vn");

                // Chặn học viên khác xem/gửi yêu cầu hoàn tiền (IDOR -> 403)
                mockMvc.perform(post("/student/invoices/" + invoiceId + "/refund-request")
                                .with(user(stu2Principal))
                                .with(csrf())
                                .param("refundMethod", "CASH")
                                .param("reason", "Gửi trái phép"))
                                .andExpect(status().isForbidden());

                // Kiểm tra giao diện hóa đơn học viên bằng tiếng Việt và tiếng Anh
                mockMvc.perform(get("/student/invoices/" + invoiceId).with(user(stu1Principal)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("700,000")));
                mockMvc.perform(get("/student/invoices/" + invoiceId)
                                .with(user(stu1Principal))
                                .cookie(new Cookie(AppConstants.LANGUAGE_COOKIE_NAME, "en")))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Tuition Refund Request")));

                // Học viên gửi yêu cầu hoàn tiền hợp lệ -> PENDING với mức hoàn 700,000.00 (trừ
                // 30% phí)
                mockMvc.perform(post("/student/invoices/" + invoiceId + "/refund-request")
                                .with(user(stu1Principal))
                                .with(csrf())
                                .param("refundMethod", "BANK_TRANSFER")
                                .param("bankAccountInfo", "Vietcombank - 0123456789 - NGUYEN VAN AN")
                                .param("reason", "Chuyển công tác đột xuất"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/student/invoices/" + invoiceId));

                RefundRequest firstReq = refundRequestRepository.findByInvoiceIdWithDetails(invoiceId).get(0);
                assertThat(firstReq.getStatus()).isEqualTo(RefundRequestStatus.PENDING);
                assertThat(firstReq.getRefundAmount()).isEqualByComparingTo("700000.00");

                // Staff bị chặn truy cập /admin/refunds (403)
                mockMvc.perform(get("/admin/refunds").with(user(staffPrincipal)))
                                .andExpect(status().isForbidden());

                // Admin từ chối yêu cầu đầu tiên -> REJECTED, hóa đơn vẫn PAID, ghi danh vẫn
                // ACTIVE
                mockMvc.perform(post("/admin/refunds/" + firstReq.getId() + "/reject")
                                .with(user(adminPrincipal))
                                .with(csrf())
                                .param("reviewNote", "Cần bổ sung số tài khoản chính chủ"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/admin/refunds"));

                assertThat(refundRequestRepository.findById(firstReq.getId()).orElseThrow().getStatus())
                                .isEqualTo(RefundRequestStatus.REJECTED);
                assertThat(invoiceRepository.findById(invoiceId).orElseThrow().getStatus())
                                .isEqualTo(InvoiceStatus.PAID);
                assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getStatus())
                                .isEqualTo(EnrollmentStatus.ACTIVE);

                // Học viên gửi lại yêu cầu mới -> PENDING, sau đó tự hủy -> CANCELLED
                RefundRequestForm retryForm = new RefundRequestForm();
                retryForm.setRefundMethod(PaymentMethod.CASH);
                retryForm.setReason("Nhận hoàn tiền mặt tại quầy");
                Long cancelledReqId = refundService.createRefundRequest(invoiceId, retryForm, student1User.getId(),
                                false);
                mockMvc.perform(post(
                                "/student/invoices/" + invoiceId + "/refund-requests/" + cancelledReqId + "/cancel")
                                .with(user(stu1Principal))
                                .with(csrf()))
                                .andExpect(status().is3xxRedirection());
                assertThat(refundRequestRepository.findById(cancelledReqId).orElseThrow().getStatus())
                                .isEqualTo(RefundRequestStatus.CANCELLED);

                // Staff lập yêu cầu hoàn tiền lần 3 và Admin phê duyệt -> REFUNDED + hủy
                // Enrollment + hoàn BeltPromotion SCHEDULED
                Long approvedReqId = refundService.createRefundRequest(invoiceId, retryForm, staffUser.getId(), true);
                mockMvc.perform(get("/admin/refunds").with(user(adminPrincipal)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("admin/refunds"))
                                .andExpect(content().string(containsString("700,000")));

                mockMvc.perform(post("/admin/refunds/" + approvedReqId + "/approve")
                                .with(user(adminPrincipal))
                                .with(csrf())
                                .param("reviewNote", "Đã chi tiền mặt tại quầy"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/admin/refunds"));

                assertThat(refundRequestRepository.findById(approvedReqId).orElseThrow().getStatus())
                                .isEqualTo(RefundRequestStatus.APPROVED);
                assertThat(invoiceRepository.findById(invoiceId).orElseThrow().getStatus())
                                .isEqualTo(InvoiceStatus.REFUNDED);
                List<Payment> payments = paymentRepository.findByInvoiceIdWithReceiver(invoiceId);
                assertThat(payments).allMatch(p -> p.getStatus() == PaymentStatus.REFUNDED);
                assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getStatus())
                                .isEqualTo(EnrollmentStatus.CANCELLED);

                BeltPromotion revertedPromo = beltPromotionRepository.findById(scheduledPromo.getId()).orElseThrow();
                assertThat(revertedPromo.getStatus()).isEqualTo(BeltPromotionStatus.NOMINATED);
                assertThat(revertedPromo.getClassSession()).isNull();
        }

        @Test
        void groupRefundRequestShouldBlockWhenInvoiceOver7DaysOrHasAttendance() {
                // Trường hợp 1: Hóa đơn quá 7 ngày
                GroupEnrollmentForm form1 = new GroupEnrollmentForm();
                form1.setStudentProfileId(student1.getId());
                form1.setMartialClassId(tkdClassId);
                form1.setTuitionPackageId(groupPkg.getId());
                form1.setStartDate(nextMonday);
                Long oldInvoiceId = enrollmentService.enrollGroupClass(form1, student1User.getId(), false);
                paymentService.confirmOfflinePaymentByStaff(oldInvoiceId, PaymentMethod.CASH, null, "Thu đủ",
                                staffUser.getId());

                entityManager.flush();
                entityManager.createNativeQuery("UPDATE invoices SET created_at = :oldDate WHERE id = :id")
                                .setParameter("oldDate", LocalDateTime.now().minusDays(8))
                                .setParameter("id", oldInvoiceId)
                                .executeUpdate();
                entityManager.clear();

                RefundRequestForm reqForm = new RefundRequestForm();
                reqForm.setRefundMethod(PaymentMethod.CASH);
                reqForm.setReason("Xin hoàn tiền sau 8 ngày");

                assertThatThrownBy(() -> refundService.createRefundRequest(oldInvoiceId, reqForm, student1User.getId(),
                                false))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("7 ngày");

                // Trường hợp 2: Hóa đơn dưới 7 ngày nhưng lớp nhóm đã phát sinh điểm danh của
                // học viên
                GroupEnrollmentForm form2 = new GroupEnrollmentForm();
                form2.setStudentProfileId(student2.getId());
                form2.setMartialClassId(tkdClassId);
                form2.setTuitionPackageId(groupPkg.getId());
                form2.setStartDate(nextMonday);
                Long attendedInvoiceId = enrollmentService.enrollGroupClass(form2, student2User.getId(), false);
                paymentService.confirmOfflinePaymentByStaff(attendedInvoiceId, PaymentMethod.CASH, null, "Thu đủ",
                                staffUser.getId());

                ClassSession session = classSessionRepository.findByMartialClassIdWithDetails(tkdClassId).get(0);
                SessionAttendanceForm attForm = new SessionAttendanceForm();
                AttendanceEntryForm entry = new AttendanceEntryForm();
                entry.setStudentProfileId(student2.getId());
                entry.setStatus(AttendanceStatus.PRESENT);
                attForm.setEntries(List.of(entry));
                LocalDateTime within48h = LocalDateTime.of(session.getSessionDate(), session.getEndTime()).plusHours(1);
                attendanceService.saveSessionAttendance(session.getId(), attForm, hlvUser.getId(), false, within48h);

                assertThatThrownBy(() -> refundService.createRefundRequest(attendedInvoiceId, reqForm,
                                student2User.getId(), false))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("điểm danh");
        }

        @Test
        void privatePackageRefundShouldCalculateRemainingSessionsMinus30PercentAndCancelConfirmedSessions() {
                PrivatePackageEnrollmentForm pkgForm = new PrivatePackageEnrollmentForm();
                pkgForm.setStudentProfileId(student1.getId());
                pkgForm.setTuitionPackageId(privatePkg.getId());
                pkgForm.setPreferredInstructorId(hlvProfile.getId());
                Long invoiceId = enrollmentService.enrollPrivatePackage(pkgForm, student1User.getId(), false);
                paymentService.confirmOfflinePaymentByStaff(invoiceId, PaymentMethod.CASH, null, "Thu đủ",
                                staffUser.getId());

                Enrollment enrollment = invoiceRepository.findByIdWithDetails(invoiceId).orElseThrow().getEnrollment();

                // Đặt 3 buổi: 2 buổi hoàn thành (còn 8/10), 1 buổi CONFIRMED chờ học
                PrivateSessionBookingForm b1 = buildPrivateBooking(enrollment.getId(), nextMonday, 9, 10);
                PrivateSessionBookingForm b2 = buildPrivateBooking(enrollment.getId(), nextMonday, 10, 11);
                PrivateSessionBookingForm b3 = buildPrivateBooking(enrollment.getId(), nextMonday.plusDays(1), 9, 10);
                Long ps1Id = privateSessionService.bookPrivateSession(student1User.getId(), b1);
                Long ps2Id = privateSessionService.bookPrivateSession(student1User.getId(), b2);
                Long ps3Id = privateSessionService.bookPrivateSession(student1User.getId(), b3);

                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps1Id, privateRoom.getId(), false);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps2Id, privateRoom.getId(), false);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps3Id, privateRoom.getId(), false);

                LocalDateTime afterStart1 = LocalDateTime.of(nextMonday, LocalTime.of(10, 15));
                LocalDateTime afterStart2 = LocalDateTime.of(nextMonday, LocalTime.of(11, 15));
                privateSessionService.completePrivateSession(hlvUser.getId(), ps1Id, "Buổi 1 tốt", false, afterStart1);
                privateSessionService.completePrivateSession(hlvUser.getId(), ps2Id, "Buổi 2 tốt", false, afterStart2);

                RefundRequestForm reqForm = new RefundRequestForm();
                reqForm.setRefundMethod(PaymentMethod.BANK_TRANSFER);
                reqForm.setBankAccountInfo("ACB - 987654 - NGUYEN VAN AN");
                reqForm.setReason("Tạm dừng học kèm 1-1");
                Long reqId = refundService.createRefundRequest(invoiceId, reqForm, student1User.getId(), false);

                // Công thức: (2,000,000 / 10) * 8 * 0.7 = 1,120,000.00
                RefundRequest rr = refundRequestRepository.findById(reqId).orElseThrow();
                assertThat(rr.getRefundAmount()).isEqualByComparingTo("1120000.00");

                refundService.approveRefundRequest(reqId, adminUser.getId(), "Duyệt hoàn phần buổi còn lại");
                assertThat(invoiceRepository.findById(invoiceId).orElseThrow().getStatus())
                                .isEqualTo(InvoiceStatus.REFUNDED);
                assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getStatus())
                                .isEqualTo(EnrollmentStatus.CANCELLED);
                assertThat(privateSessionRepository.findById(ps3Id).orElseThrow().getStatus())
                                .isEqualTo(PrivateSessionStatus.CANCELLED_BY_STUDENT);
        }

        @Test
        void standalonePrivateRefundShouldFollowCancellationRulesAndBlockCompletedOrLateCancel() throws Exception {
                // 1. Đặt lẻ 1-1 -> HLV confirm -> HV thanh toán -> HLV báo bận đột xuất -> Hoàn
                // 100%
                PrivateSessionBookingForm b1 = buildPrivateBooking(null, nextMonday, 9, 10);
                Long ps1Id = privateSessionService.bookPrivateSession(student1User.getId(), b1);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps1Id, privateRoom.getId(), false);
                Invoice inv1 = invoiceRepository.findByPrivateSessionId(ps1Id).orElseThrow();
                paymentService.confirmOfflinePaymentByStaff(inv1.getId(), PaymentMethod.CASH, null, "Thu lẻ",
                                staffUser.getId());

                privateSessionService.cancelByInstructor(hlvUser.getId(), ps1Id, "HLV đi công tác đột xuất", false,
                                LocalDateTime.now());
                RefundRequestForm reqForm = new RefundRequestForm();
                reqForm.setRefundMethod(PaymentMethod.CASH);
                reqForm.setReason("HLV báo bận đột xuất");
                Long req1Id = refundService.createRefundRequest(inv1.getId(), reqForm, student1User.getId(), false);
                assertThat(refundRequestRepository.findById(req1Id).orElseThrow().getRefundAmount())
                                .isEqualByComparingTo(inv1.getTotalAmount());
                refundService.approveRefundRequest(req1Id, adminUser.getId(), "Hoàn 100% do HLV bận");
                assertThat(invoiceRepository.findById(inv1.getId()).orElseThrow().getStatus())
                                .isEqualTo(InvoiceStatus.REFUNDED);

                // 2. Đặt lẻ 1-1 đã COMPLETED -> Chặn hoàn tiền
                PrivateSessionBookingForm b2 = buildPrivateBooking(null, nextMonday, 10, 11);
                Long ps2Id = privateSessionService.bookPrivateSession(student1User.getId(), b2);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps2Id, privateRoom.getId(), false);
                Invoice inv2 = invoiceRepository.findByPrivateSessionId(ps2Id).orElseThrow();
                paymentService.confirmOfflinePaymentByStaff(inv2.getId(), PaymentMethod.CASH, null, "Thu lẻ 2",
                                staffUser.getId());
                privateSessionService.completePrivateSession(
                                hlvUser.getId(), ps2Id, "Đã tập xong", false,
                                LocalDateTime.of(nextMonday, LocalTime.of(11, 5)));

                assertThatThrownBy(() -> refundService.createRefundRequest(inv2.getId(), reqForm, student1User.getId(),
                                false))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("đã hoàn thành");
                assertThatThrownBy(() -> invoiceService.refundPaidInvoice(inv2.getId(), adminUser.getId(),
                                "Thử hoàn buổi đã học"))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("đã hoàn thành");

                // 3. Đặt lẻ 1-1 học viên hủy sát giờ < 12h -> Chặn hoàn tiền
                PrivateSessionBookingForm b3 = buildPrivateBooking(null, nextMonday.plusDays(1), 9, 10);
                Long ps3Id = privateSessionService.bookPrivateSession(student1User.getId(), b3);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps3Id, privateRoom.getId(), false);
                Invoice inv3 = invoiceRepository.findByPrivateSessionId(ps3Id).orElseThrow();
                paymentService.confirmOfflinePaymentByStaff(inv3.getId(), PaymentMethod.CASH, null, "Thu lẻ 3",
                                staffUser.getId());

                LocalDateTime lessThan12h = LocalDateTime.of(nextMonday.plusDays(1), LocalTime.of(2, 0));
                privateSessionService.cancelByStudent(student1User.getId(), ps3Id, "Bận đột xuất", lessThan12h);

                assertThatThrownBy(() -> refundService.createRefundRequest(inv3.getId(), reqForm, student1User.getId(),
                                false))
                                .isInstanceOf(BusinessRuleException.class)
                                .hasMessageContaining("12 giờ");

                // Kiểm tra trang /admin/refunds render đầy đủ 5 biến thể (1-1 lẻ PENDING, gói
                // 1-1 REJECTED/CANCELLED, lớp nhóm APPROVED/PENDING)
                PrivatePackageEnrollmentForm pkgForm = new PrivatePackageEnrollmentForm();
                pkgForm.setStudentProfileId(student1.getId());
                pkgForm.setTuitionPackageId(privatePkg.getId());
                pkgForm.setPreferredInstructorId(hlvProfile.getId());
                Long pkgInvId = enrollmentService.enrollPrivatePackage(pkgForm, student1User.getId(), false);
                paymentService.confirmOfflinePaymentByStaff(pkgInvId, PaymentMethod.CASH, null, "Thu gói 1-1",
                                staffUser.getId());
                Long rejReqId = refundService.createRefundRequest(pkgInvId, reqForm, student1User.getId(), false);
                refundService.rejectRefundRequest(rejReqId, adminUser.getId(), "Thiếu thông tin");
                Long canReqId = refundService.createRefundRequest(pkgInvId, reqForm, student1User.getId(), false);
                refundService.cancelRefundRequest(canReqId, student1User.getId());

                PrivateSessionBookingForm b4 = buildPrivateBooking(null, nextMonday.plusDays(1), 10, 11);
                Long ps4Id = privateSessionService.bookPrivateSession(student1User.getId(), b4);
                privateSessionService.confirmPrivateSession(hlvUser.getId(), ps4Id, privateRoom.getId(), false);
                Invoice inv4 = invoiceRepository.findByPrivateSessionId(ps4Id).orElseThrow();
                paymentService.confirmOfflinePaymentByStaff(inv4.getId(), PaymentMethod.CASH, null, "Thu lẻ 4",
                                staffUser.getId());
                privateSessionService.cancelByInstructor(hlvUser.getId(), ps4Id, "HLV bận", false, LocalDateTime.now());
                refundService.createRefundRequest(inv4.getId(), reqForm, staffUser.getId(), true);

                entityManager.flush();
                entityManager.clear();
                CustomUserDetails adm = loadPrincipal("admin.ref@lacviet.vn");
                mockMvc.perform(get("/admin/refunds").with(user(adm)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("admin/refunds"));
                mockMvc.perform(get("/admin/refunds").param("status", "PENDING").with(user(adm)))
                                .andExpect(status().isOk())
                                .andExpect(view().name("admin/refunds"));
        }

        private PrivateSessionBookingForm buildPrivateBooking(Long enrollmentId, LocalDate date, int startHour,
                        int endHour) {
                PrivateSessionBookingForm form = new PrivateSessionBookingForm();
                form.setEnrollmentId(enrollmentId);
                form.setInstructorProfileId(hlvProfile.getId());
                form.setMartialArtId(tkd.getId());
                form.setSessionDate(date);
                form.setStartTime(LocalTime.of(startHour, 0));
                form.setEndTime(LocalTime.of(endHour, 0));
                form.setGoalNote("Ôn kỹ thuật 1-1");
                return form;
        }

        private Role ensureRole(RoleCode code, String name) {
                return roleRepository.findByCode(code)
                                .orElseGet(() -> roleRepository.save(new Role(code, name, null)));
        }

        private User createUser(String email, String fullName, Role role) {
                User u = new User();
                u.setEmail(email);
                u.setFullName(fullName);
                u.setPasswordHash(passwordEncoder.encode("Password@123"));
                u.setStatus(UserStatus.ACTIVE);
                u = userRepository.save(u);
                userRoleRepository.save(new UserRole(u, role));
                return u;
        }

        private CustomUserDetails loadPrincipal(String email) {
                return new CustomUserDetails(userRepository.findByEmailIgnoreCaseWithRoles(email).orElseThrow());
        }
}
