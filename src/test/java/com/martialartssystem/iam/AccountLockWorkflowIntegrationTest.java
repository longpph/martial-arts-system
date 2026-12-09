package com.martialartssystem.iam;

import com.martialartssystem.dto.training.SessionAttendanceViewDto;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.model.booking.PrivateSession;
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
import com.martialartssystem.model.training.ClassSession;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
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
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.iam.AdminUserService;
import com.martialartssystem.service.iam.InstructorStudentService;
import com.martialartssystem.service.training.AttendanceService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AccountLockWorkflowIntegrationTest {

    @Autowired private AdminUserService adminUserService;
    @Autowired private AttendanceService attendanceService;
    @Autowired private InstructorStudentService instructorStudentService;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private InstructorProfileRepository instructorProfileRepository;
    @Autowired private MartialArtRepository martialArtRepository;
    @Autowired private TrainingRoomRepository trainingRoomRepository;
    @Autowired private TuitionPackageRepository tuitionPackageRepository;
    @Autowired private MartialClassRepository martialClassRepository;
    @Autowired private ClassSessionRepository classSessionRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;
    @Autowired private PrivateSessionRepository privateSessionRepository;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EntityManager entityManager;

    private User admin;
    private User instructorUser;
    private InstructorProfile instructorProfile;
    private User studentUser;
    private StudentProfile studentProfile;
    private MartialArt martialArt;
    private TrainingRoom groupRoom;
    private TuitionPackage groupPackage;

    @BeforeEach
    void setUp() {
        Role adminRole = ensureRole(RoleCode.ROLE_ADMIN, "Quản trị viên");
        Role instructorRole = ensureRole(RoleCode.ROLE_INSTRUCTOR, "Huấn luyện viên");
        Role studentRole = ensureRole(RoleCode.ROLE_STUDENT, "Học viên");

        admin = saveUser("admin.lock@lacviet.vn", "Admin Lock", adminRole);
        instructorUser = saveUser("hlv.lock@lacviet.vn", "HLV Lock", instructorRole);
        instructorProfile = instructorProfileRepository.save(new InstructorProfile(instructorUser, "HLV-LCK-01"));

        studentUser = saveUser("hv.lock@lacviet.vn", "HV Lock", studentRole);
        studentProfile = studentProfileRepository.save(new StudentProfile(studentUser, "HV-LCK-01", LocalDate.now()));

        martialArt = martialArtRepository.save(new MartialArt("TKD-LCK", "Taekwondo Lock", true));
        groupRoom = trainingRoomRepository.save(new TrainingRoom("R-LCK-01", "Phòng Lock", RoomType.TATAMI, 20));
        groupPackage = new TuitionPackage("PKG-LCK-01", "Gói Lock", PackageType.GROUP_MONTHLY, BigDecimal.valueOf(800_000));
        groupPackage.setMartialArt(martialArt);
        groupPackage.setDurationDays(30);
        groupPackage = tuitionPackageRepository.save(groupPackage);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void lockedStudentIsExcludedFromClassAttendanceAndInstructorRosterAndRestoredOnUnlock() {
        MartialClass martialClass = new MartialClass(
                "CLS-LCK-01", "Lớp TKD Lock", martialArt, instructorProfile, groupRoom, 20, LocalDate.now());
        martialClass.setStatus(MartialClassStatus.IN_PROGRESS);
        martialClass = martialClassRepository.save(martialClass);

        ClassSession session = classSessionRepository.save(new ClassSession(
                martialClass, instructorProfile, groupRoom, LocalDate.now(), LocalTime.of(18, 0), LocalTime.of(19, 30)));

        Enrollment enrollment = new Enrollment(
                studentProfile, groupPackage, LocalDate.now(), LocalDate.now().plusDays(30), admin);
        enrollment.setMartialClass(martialClass);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment = enrollmentRepository.save(enrollment);

        entityManager.flush();
        entityManager.clear();

        // Trước khi khoá: học viên có trong danh sách điểm danh & danh sách học viên của HLV
        SessionAttendanceViewDto beforeLock = attendanceService.getSessionAttendanceView(
                session.getId(), instructorUser.getId(), false, LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 15)));
        assertThat(beforeLock.rows()).extracting(r -> r.studentProfileId()).containsExactly(studentProfile.getId());
        assertThat(instructorStudentService.findManagedStudents(instructorUser.getId(), martialClass.getId(), null))
                .extracting(s -> s.studentProfileId()).containsExactly(studentProfile.getId());

        // Khoá tài khoản học viên
        String lockMessage = adminUserService.updateUserStatus(studentUser.getId(), admin.getId(), UserStatus.LOCKED);
        entityManager.flush();
        entityManager.clear();

        assertThat(lockMessage).contains("đã được loại khỏi danh sách");
        assertThat(userRepository.findById(studentUser.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.LOCKED);
        // Ghi danh vẫn giữ nguyên ACTIVE để bảo toàn học phí & chỗ ngồi
        assertThat(enrollmentRepository.findById(enrollment.getId()).orElseThrow().getStatus())
                .isEqualTo(EnrollmentStatus.ACTIVE);

        // Sau khi khoá: học viên bị loại khỏi danh sách điểm danh & danh sách học viên của HLV
        SessionAttendanceViewDto afterLock = attendanceService.getSessionAttendanceView(
                session.getId(), instructorUser.getId(), false, LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 15)));
        assertThat(afterLock.rows()).isEmpty();
        assertThat(instructorStudentService.findManagedStudents(instructorUser.getId(), martialClass.getId(), null))
                .isEmpty();
        assertThatThrownBy(() -> instructorStudentService.getStudentDetailForInstructor(
                instructorUser.getId(), studentProfile.getId()))
                .isInstanceOf(AccessDeniedException.class);

        // Mở khoá tài khoản: học viên hiển thị lại trong danh sách lớp
        adminUserService.updateUserStatus(studentUser.getId(), admin.getId(), UserStatus.ACTIVE);
        entityManager.flush();
        entityManager.clear();

        SessionAttendanceViewDto afterUnlock = attendanceService.getSessionAttendanceView(
                session.getId(), instructorUser.getId(), false, LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 15)));
        assertThat(afterUnlock.rows()).extracting(r -> r.studentProfileId()).containsExactly(studentProfile.getId());
        assertThat(instructorStudentService.findManagedStudents(instructorUser.getId(), martialClass.getId(), null))
                .extracting(s -> s.studentProfileId()).containsExactly(studentProfile.getId());
    }

    @Test
    void lockingStudentBlocksConfirmedPrivateAndAutoCancelsPendingAndUnpaidInvoices() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        PrivateSession confirmedSession = new PrivateSession(
                studentProfile, instructorProfile, martialArt, tomorrow, LocalTime.of(9, 0), LocalTime.of(10, 0));
        confirmedSession.setStatus(PrivateSessionStatus.CONFIRMED);
        confirmedSession = privateSessionRepository.save(confirmedSession);

        PrivateSession pendingSession = new PrivateSession(
                studentProfile, instructorProfile, martialArt, tomorrow.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        pendingSession.setStatus(PrivateSessionStatus.PENDING);
        pendingSession = privateSessionRepository.save(pendingSession);

        Enrollment pendingEnrollment = new Enrollment(
                studentProfile, groupPackage, LocalDate.now(), LocalDate.now().plusDays(30), admin);
        pendingEnrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
        pendingEnrollment = enrollmentRepository.save(pendingEnrollment);

        Invoice unpaidInvoice = new Invoice(
                "INV-LCK-001", studentProfile, BigDecimal.valueOf(800_000), BigDecimal.ZERO,
                BigDecimal.valueOf(800_000), LocalDateTime.now().plusDays(2));
        unpaidInvoice.setEnrollment(pendingEnrollment);
        unpaidInvoice.setStatus(InvoiceStatus.UNPAID);
        unpaidInvoice = invoiceRepository.save(unpaidInvoice);

        entityManager.flush();
        entityManager.clear();

        // 1. Còn buổi 1-1 đã xác nhận sắp tới → chặn khoá
        assertThatThrownBy(() -> adminUserService.updateUserStatus(studentUser.getId(), admin.getId(), UserStatus.LOCKED))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("buổi kèm 1-1 đã xác nhận");

        // 2. Sau khi buổi CONFIRMED đã hủy → khoá thành công và tự hủy PENDING + hóa đơn UNPAID
        PrivateSession managedConfirmed = privateSessionRepository.findById(confirmedSession.getId()).orElseThrow();
        managedConfirmed.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
        privateSessionRepository.save(managedConfirmed);
        entityManager.flush();
        entityManager.clear();

        adminUserService.updateUserStatus(studentUser.getId(), admin.getId(), UserStatus.LOCKED);
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findById(studentUser.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.LOCKED);
        assertThat(privateSessionRepository.findById(pendingSession.getId()).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CANCELLED_BY_STUDENT);
        assertThat(invoiceRepository.findById(unpaidInvoice.getId()).orElseThrow().getStatus())
                .isEqualTo(InvoiceStatus.CANCELLED);
        assertThat(enrollmentRepository.findById(pendingEnrollment.getId()).orElseThrow().getStatus())
                .isEqualTo(EnrollmentStatus.CANCELLED);
    }

    @Test
    void lockingInstructorBlocksActiveClassesAndConfirmedPrivateAndAutoHandlesPendingOrAwaiting() {
        MartialClass openClass = new MartialClass(
                "CLS-HLV-01", "Lớp HLV Lock", martialArt, instructorProfile, groupRoom, 20, LocalDate.now());
        openClass.setStatus(MartialClassStatus.OPEN);
        openClass = martialClassRepository.save(openClass);

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        PrivateSession confirmedPrivate = new PrivateSession(
                studentProfile, instructorProfile, martialArt, tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0));
        confirmedPrivate.setStatus(PrivateSessionStatus.CONFIRMED);
        confirmedPrivate = privateSessionRepository.save(confirmedPrivate);

        PrivateSession pendingPrivate = new PrivateSession(
                studentProfile, instructorProfile, martialArt, tomorrow.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0));
        pendingPrivate.setStatus(PrivateSessionStatus.PENDING);
        pendingPrivate = privateSessionRepository.save(pendingPrivate);

        PrivateSession awaitingPayment = new PrivateSession(
                studentProfile, instructorProfile, martialArt, tomorrow.plusDays(2), LocalTime.of(10, 0), LocalTime.of(11, 0));
        awaitingPayment.setStatus(PrivateSessionStatus.AWAITING_PAYMENT);
        awaitingPayment = privateSessionRepository.save(awaitingPayment);

        Invoice awaitingInvoice = new Invoice(
                "INV-HLV-001", studentProfile, BigDecimal.valueOf(500_000), BigDecimal.ZERO,
                BigDecimal.valueOf(500_000), LocalDateTime.now().plusDays(1));
        awaitingInvoice.setPrivateSession(awaitingPayment);
        awaitingInvoice.setStatus(InvoiceStatus.UNPAID);
        awaitingInvoice = invoiceRepository.save(awaitingInvoice);

        entityManager.flush();
        entityManager.clear();

        // 1. Bị chặn khi HLV đang phụ trách lớp OPEN và còn buổi 1-1 CONFIRMED
        assertThatThrownBy(() -> adminUserService.updateUserStatus(instructorUser.getId(), admin.getId(), UserStatus.LOCKED))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("CLS-HLV-01")
                .hasMessageContaining("buổi kèm 1-1 đã xác nhận");

        // 2. Sau khi kết thúc lớp & hủy buổi CONFIRMED → khoá thành công, tự từ chối PENDING & hủy AWAITING_PAYMENT + hóa đơn
        MartialClass managedClass = martialClassRepository.findById(openClass.getId()).orElseThrow();
        managedClass.setStatus(MartialClassStatus.COMPLETED);
        martialClassRepository.save(managedClass);
        PrivateSession managedConfirmed = privateSessionRepository.findById(confirmedPrivate.getId()).orElseThrow();
        managedConfirmed.setStatus(PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR);
        privateSessionRepository.save(managedConfirmed);
        entityManager.flush();
        entityManager.clear();

        adminUserService.updateUserStatus(instructorUser.getId(), admin.getId(), UserStatus.LOCKED);
        entityManager.flush();
        entityManager.clear();

        assertThat(userRepository.findById(instructorUser.getId()).orElseThrow().getStatus()).isEqualTo(UserStatus.LOCKED);
        assertThat(privateSessionRepository.findById(pendingPrivate.getId()).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.REJECTED);
        assertThat(privateSessionRepository.findById(awaitingPayment.getId()).orElseThrow().getStatus())
                .isEqualTo(PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR);
        assertThat(invoiceRepository.findById(awaitingInvoice.getId()).orElseThrow().getStatus())
                .isEqualTo(InvoiceStatus.CANCELLED);
    }

    private Role ensureRole(RoleCode code, String name) {
        return roleRepository.findByCode(code).orElseGet(() -> roleRepository.save(new Role(code, name, name)));
    }

    private User saveUser(String email, String fullName, Role role) {
        User user = userRepository.save(new User(email, passwordEncoder.encode("Secret@123"), fullName));
        userRoleRepository.save(new UserRole(user, role));
        return user;
    }
}
