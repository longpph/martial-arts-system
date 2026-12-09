package com.martialartssystem.config;

import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorCertification;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorCertificationRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.catalog.TrainingRoomRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.RoleRepository;
import com.martialartssystem.repository.iam.StaffProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.iam.UserRoleRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Khởi tạo dữ liệu mẫu idempotent cho profile dev (chỉ chèn khi chưa tồn tại).
 * Nếu người dùng đã chạy file database/martial_arts_system_dev.sql trước đó,
 * initializer tự động bỏ qua bản ghi đã có mà không gây trùng lặp.
 */
@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String DEFAULT_DEV_PASSWORD = "Password@123";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final MartialArtRepository martialArtRepository;
    private final BeltRankRepository beltRankRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final InstructorCertificationRepository instructorCertificationRepository;
    private final UserBeltRepository userBeltRepository;
    private final TrainingRoomRepository trainingRoomRepository;
    private final TuitionPackageRepository tuitionPackageRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            StudentProfileRepository studentProfileRepository,
            InstructorProfileRepository instructorProfileRepository,
            StaffProfileRepository staffProfileRepository,
            MartialArtRepository martialArtRepository,
            BeltRankRepository beltRankRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            InstructorCertificationRepository instructorCertificationRepository,
            UserBeltRepository userBeltRepository,
            TrainingRoomRepository trainingRoomRepository,
            TuitionPackageRepository tuitionPackageRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.martialArtRepository = martialArtRepository;
        this.beltRankRepository = beltRankRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.instructorCertificationRepository = instructorCertificationRepository;
        this.userBeltRepository = userBeltRepository;
        this.trainingRoomRepository = trainingRoomRepository;
        this.tuitionPackageRepository = tuitionPackageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<RoleCode, Role> roles = seedRoles();

        // Nếu DB dev đã có người dùng (từ script SQL hoặc lần khởi chạy trước), giữ nguyên dữ liệu hiện tại
        // để tránh ghi đè/tạo trùng bản ghi mẫu khi lập trình viên sửa email hoặc thông tin tài khoản trong DB.
        if (userRepository.count() > 0) {
            log.info("DataInitializer (dev): DB đã có dữ liệu sẵn ({} tài khoản), bỏ qua bước nạp dữ liệu mẫu.",
                    userRepository.count());
            return;
        }

        MartialArt tkd = ensureMartialArt("TKD", "Taekwondo", true,
                "Võ thuật truyền thống Hàn Quốc nổi bật với kỹ thuật đá linh hoạt và hệ thống thang đai chuẩn quốc tế.",
                "/images/martial-arts/tkd.png");
        MartialArt vvn = ensureMartialArt("VVN", "Vovinam", true,
                "Việt Võ Đạo — tinh hoa võ thuật Việt Nam kết hợp cương nhu phối triển và tự vệ thực tế.",
                "/images/martial-arts/vvn.png");
        MartialArt boxing = ensureMartialArt("BOXING", "Boxing", false,
                "Quyền Anh hiện đại rèn phản xạ, footwork và kỹ thuật đấm chuẩn xác (không dùng thang đai).",
                "/images/martial-arts/boxing.png");
        MartialArt mma = ensureMartialArt("MMA", "MMA", false,
                "Võ thuật tổng hợp kết hợp striking và grappling, phân lớp theo trình độ kỹ năng.",
                "/images/martial-arts/mma.png");
        ensureMartialArt("SANDA", "Sanda", false,
                "Tán thủ đối kháng kết hợp đấm, đá và quật ngã (không dùng thang đai).",
                "/images/martial-arts/sanda.png");

        BeltRank tkdWhite = ensureBeltRank(tkd, "Đai Trắng", "#F8FAFC", 1, 0, 0);
        BeltRank tkdYellow = ensureBeltRank(tkd, "Đai Vàng", "#EAB308", 2, 24, 3);
        ensureBeltRank(tkd, "Đai Xanh", "#16A34A", 3, 36, 4);
        ensureBeltRank(tkd, "Đai Đỏ", "#DC2626", 4, 48, 6);
        BeltRank tkdBlack = ensureBeltRank(tkd, "Đai Đen 1 Đẳng", "#111827", 5, 60, 12);

        BeltRank vvnSelfDef = ensureBeltRank(vvn, "Lam đai tự vệ", "#38BDF8", 1, 0, 0);
        ensureBeltRank(vvn, "Lam đai", "#2563EB", 2, 30, 4);
        BeltRank vvnYellow = ensureBeltRank(vvn, "Hoàng đai", "#FACC15", 3, 48, 6);
        ensureBeltRank(vvn, "Hồng đai", "#DC2626", 4, 72, 12);

        User adminUser = ensureUser("admin@lacviet.vn", "Trần Minh Quân", "0901000001", Gender.MALE,
                List.of(roles.get(RoleCode.ROLE_ADMIN), roles.get(RoleCode.ROLE_INSTRUCTOR)));
        User staffUser = ensureUser("staff@lacviet.vn", "Lê Thị Lan Anh", "0901000002", Gender.FEMALE,
                List.of(roles.get(RoleCode.ROLE_STAFF)));
        User hlvTkdUser = ensureUser("hlv.tkd@lacviet.vn", "Nguyễn Hoàng Nam", "0901000003", Gender.MALE,
                List.of(roles.get(RoleCode.ROLE_INSTRUCTOR)));
        User hlvBoxingUser = ensureUser("hlv.boxing@lacviet.vn", "Phạm Quốc Bảo", "0901000004", Gender.MALE,
                List.of(roles.get(RoleCode.ROLE_INSTRUCTOR)));
        User student1User = ensureUser("student1@lacviet.vn", "Đặng Minh Khôi", "0902000001", Gender.MALE,
                List.of(roles.get(RoleCode.ROLE_STUDENT)));
        User student2User = ensureUser("student2@lacviet.vn", "Vũ Ngọc Hân", "0902000002", Gender.FEMALE,
                List.of(roles.get(RoleCode.ROLE_STUDENT)));

        ensureStaffProfile(staffUser, "NV001", StaffPosition.RECEPTIONIST, LocalDate.of(2025, 3, 1));
        InstructorProfile hlv1 = ensureInstructorProfile(adminUser, "HLV001", 15, new BigDecimal("600000.00"),
                "Võ sư sáng lập trung tâm, hơn 15 năm huấn luyện Taekwondo và điều hành võ đường.");
        InstructorProfile hlv2 = ensureInstructorProfile(hlvTkdUser, "HLV002", 9, new BigDecimal("450000.00"),
                "HLV chuyên sâu quyền pháp & đối kháng Taekwondo, Vovinam.");
        InstructorProfile hlv3 = ensureInstructorProfile(hlvBoxingUser, "HLV003", 7, new BigDecimal("500000.00"),
                "HLV Boxing & MMA thực chiến, chuyên cải thiện kỹ thuật đấm và thể lực đối kháng.");

        ensureStudentProfile(student1User, "HV20260001", LocalDate.of(2026, 1, 15));
        ensureStudentProfile(student2User, "HV20260002", LocalDate.of(2026, 2, 10));

        ensureSpecialty(hlv1, tkd, "Võ sư phụ trách chuyên môn Taekwondo");
        ensureSpecialty(hlv2, tkd, "HLV chính lớp nhóm & kèm 1-1");
        ensureSpecialty(hlv2, vvn, "HLV Vovinam lớp nhóm & kèm 1-1");
        ensureSpecialty(hlv3, boxing, "HLV Boxing đối kháng");
        ensureSpecialty(hlv3, mma, "HLV MMA nền tảng & nâng cao");

        ensureCertificationIfEmpty(hlv1, tkd, "Chứng chỉ Huấn luyện viên Quốc gia Taekwondo",
                "Liên đoàn Taekwondo Việt Nam", "VTF-HLV-2018-042", LocalDate.of(2018, 6, 15));
        ensureCertificationIfEmpty(hlv2, vvn, "Chứng chỉ Trọng tài & HLV Vovinam Cấp II",
                "Liên đoàn Vovinam Việt Nam", "VVF-2021-118", LocalDate.of(2021, 9, 20));
        ensureCertificationIfEmpty(hlv3, boxing, "Chứng chỉ Huấn luyện viên Boxing Cấp I",
                "Liên đoàn Quyền Anh Việt Nam", "VBF-2022-075", LocalDate.of(2022, 4, 10));

        ensureUserBelt(adminUser, tkdBlack, LocalDate.of(2016, 5, 10), "CERT-TKD-HLV001-01", true);
        ensureUserBelt(hlvTkdUser, tkdBlack, LocalDate.of(2019, 10, 12), "CERT-TKD-HLV002-01", true);
        ensureUserBelt(hlvTkdUser, vvnYellow, LocalDate.of(2021, 8, 18), "CERT-VVN-HLV002-01", true);
        ensureUserBelt(student1User, tkdWhite, LocalDate.of(2026, 1, 15), "CERT-TKD-HV01-01", false);
        ensureUserBelt(student1User, tkdYellow, LocalDate.of(2026, 5, 15), "CERT-TKD-HV01-02", true);
        ensureUserBelt(student2User, vvnSelfDef, LocalDate.of(2026, 2, 10), "CERT-VVN-HV02-01", true);

        ensureTrainingRoom("FLOOR-A", "Sàn Tatami A", RoomType.TATAMI, 30,
                "Thảm EVA 4cm chuẩn thi đấu, gương toàn tường, đích đá cầm tay");
        ensureTrainingRoom("RING-01", "Đài Boxing / MMA 1", RoomType.BOXING_RING, 20,
                "Đài 6x6m, 10 bao cát hạng nặng, găng sparring & giáp bảo hộ");
        ensureTrainingRoom("ZONE-1ON1", "Khu Kèm Riêng 1-1", RoomType.PRIVATE_ZONE, 4,
                "Không gian riêng tư kèm đồng hồ bấm giờ hiệp đấu");

        ensurePackage("PKG-GRP-1M", "Gói Lớp Nhóm 1 Tháng (Mọi môn)", null,
                PackageType.GROUP_MONTHLY, 30, null, new BigDecimal("850000.00"));
        ensurePackage("PKG-GRP-3M", "Gói Lớp Nhóm 3 Tháng (Tiết kiệm)", null,
                PackageType.GROUP_MONTHLY, 90, null, new BigDecimal("2250000.00"));
        ensurePackage("PKG-TKD-BASIC", "Khóa Taekwondo Nhập Môn (2 Tháng)", tkd,
                PackageType.GROUP_COURSE, 60, null, new BigDecimal("1600000.00"));
        ensurePackage("PKG-PT-10", "Gói Kèm Riêng 1-1 (10 Buổi)", null,
                PackageType.PRIVATE_1ON1, 90, 10, new BigDecimal("4500000.00"));

        log.info("DataInitializer (dev) hoàn tất kiểm tra & nạp dữ liệu mẫu.");
    }

    private Map<RoleCode, Role> seedRoles() {
        Map<RoleCode, Role> result = new EnumMap<>(RoleCode.class);
        result.put(RoleCode.ROLE_ADMIN, ensureRole(RoleCode.ROLE_ADMIN, "Quản trị viên",
                "Toàn quyền quản trị danh mục, nhân sự, phê duyệt lên đai và báo cáo"));
        result.put(RoleCode.ROLE_STAFF, ensureRole(RoleCode.ROLE_STAFF, "Nhân viên / Lễ tân",
                "Tiếp nhận học thử, ghi danh tại quầy, thu học phí, bảo lưu và chuyển lớp"));
        result.put(RoleCode.ROLE_INSTRUCTOR, ensureRole(RoleCode.ROLE_INSTRUCTOR, "Huấn luyện viên",
                "Quản lý lịch rảnh 1-1, điểm danh, đề xuất và chấm kiểm tra lên đai"));
        result.put(RoleCode.ROLE_STUDENT, ensureRole(RoleCode.ROLE_STUDENT, "Học viên",
                "Ghi danh lớp học, đặt lịch 1-1, thanh toán, theo dõi tiến độ đai và đánh giá"));
        return result;
    }

    private Role ensureRole(RoleCode code, String name, String description) {
        return roleRepository.findByCode(code)
                .orElseGet(() -> roleRepository.save(new Role(code, name, description)));
    }

    private User ensureUser(String email, String fullName, String phone, Gender gender, List<Role> assignedRoles) {
        User user = userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User created = new User(email, passwordEncoder.encode(DEFAULT_DEV_PASSWORD), fullName);
            created.setPhone(phone);
            created.setGender(gender);
            created.setAuthProvider(AuthProvider.LOCAL);
            created.setStatus(UserStatus.ACTIVE);
            return userRepository.save(created);
        });
        for (Role role : assignedRoles) {
            if (!userRoleRepository.existsByIdUserIdAndRoleCode(user.getId(), role.getCode())) {
                UserRole savedUserRole = userRoleRepository.save(new UserRole(user, role));
                user.getUserRoles().add(savedUserRole);
            }
        }
        return user;
    }

    private void ensureStaffProfile(User user, String code, StaffPosition position, LocalDate hireDate) {
        if (!staffProfileRepository.existsByUserId(user.getId())
                && !staffProfileRepository.existsByStaffCode(code)) {
            StaffProfile profile = new StaffProfile(user, code, position, hireDate);
            profile.setWorkShift("Ca chiều - tối (13:30 - 21:00)");
            staffProfileRepository.save(profile);
        }
    }

    private InstructorProfile ensureInstructorProfile(
            User user, String code, int years, BigDecimal hourlyRate, String bio) {
        return instructorProfileRepository.findByUserId(user.getId())
                .or(() -> instructorProfileRepository.findByInstructorCode(code))
                .orElseGet(() -> {
                    InstructorProfile profile = new InstructorProfile(user, code);
                    profile.setYearsOfExperience(years);
                    profile.setPrivateHourlyRate(hourlyRate);
                    profile.setBio(bio);
                    profile.setAcceptingPrivate(true);
                    return instructorProfileRepository.save(profile);
                });
    }

    private void ensureStudentProfile(User user, String code, LocalDate joinedDate) {
        if (!studentProfileRepository.existsByUserId(user.getId())
                && !studentProfileRepository.existsByStudentCode(code)) {
            studentProfileRepository.save(new StudentProfile(user, code, joinedDate));
        }
    }

    private MartialArt ensureMartialArt(String code, String name, boolean hasBeltSystem, String description, String imageUrl) {
        return martialArtRepository.findByCodeIgnoreCase(code).orElseGet(() -> {
            MartialArt art = new MartialArt(code, name, hasBeltSystem);
            art.setDescription(description);
            art.setImageUrl(imageUrl);
            art.setActive(true);
            return martialArtRepository.save(art);
        });
    }

    private BeltRank ensureBeltRank(
            MartialArt art, String name, String colorHex, int levelOrder, int minSessions, int minMonths) {
        return beltRankRepository.findByMartialArtIdAndLevelOrder(art.getId(), levelOrder).orElseGet(() -> {
            BeltRank rank = new BeltRank(art, name, colorHex, levelOrder);
            rank.setMinSessionsRequired(minSessions);
            rank.setMinMonthsRequired(minMonths);
            return beltRankRepository.save(rank);
        });
    }

    private void ensureSpecialty(InstructorProfile instructor, MartialArt art, String note) {
        if (!instructorSpecialtyRepository.existsByInstructorProfileIdAndMartialArtId(instructor.getId(), art.getId())) {
            InstructorSpecialty specialty = new InstructorSpecialty(instructor, art);
            specialty.setQualificationNote(note);
            instructorSpecialtyRepository.save(specialty);
        }
    }

    private void ensureCertificationIfEmpty(
            InstructorProfile instructor, MartialArt art, String title, String org, String code, LocalDate issuedDate) {
        if (instructorCertificationRepository.findByInstructorProfileIdWithMartialArt(instructor.getId()).isEmpty()) {
            InstructorCertification cert = new InstructorCertification(instructor, title, org);
            cert.setMartialArt(art);
            cert.setCertificateCode(code);
            cert.setIssuedDate(issuedDate);
            instructorCertificationRepository.save(cert);
        }
    }

    private void ensureUserBelt(User user, BeltRank rank, LocalDate achievedDate, String certCode, boolean current) {
        if (!userBeltRepository.existsByCertificateCode(certCode)) {
            UserBelt userBelt = new UserBelt(user, rank, achievedDate, current);
            userBelt.setCertificateCode(certCode);
            userBeltRepository.save(userBelt);
        }
    }

    private void ensureTrainingRoom(String code, String name, RoomType type, int maxCapacity, String notes) {
        if (!trainingRoomRepository.existsByCodeIgnoreCase(code)) {
            TrainingRoom room = new TrainingRoom(code, name, type, maxCapacity);
            room.setEquipmentNotes(notes);
            room.setStatus(RoomStatus.ACTIVE);
            trainingRoomRepository.save(room);
        }
    }

    private void ensurePackage(
            String code, String name, MartialArt art, PackageType type,
            Integer durationDays, Integer totalSessions, BigDecimal price) {
        if (!tuitionPackageRepository.existsByCodeIgnoreCase(code)) {
            TuitionPackage pkg = new TuitionPackage(code, name, type, price);
            pkg.setMartialArt(art);
            pkg.setDurationDays(durationDays);
            pkg.setTotalSessions(totalSessions);
            pkg.setActive(true);
            tuitionPackageRepository.save(pkg);
        }
    }
}
