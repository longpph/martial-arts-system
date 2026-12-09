package com.martialartssystem.repository;

import com.martialartssystem.config.JpaAuditingConfig;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.InstructorCertification;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.iam.Role;
import com.martialartssystem.model.iam.StaffProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.User;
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
import com.martialartssystem.model.iam.UserRole;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(JpaAuditingConfig.class)
class Sprint1RepositoryMappingTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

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
    private InstructorSpecialtyRepository instructorSpecialtyRepository;

    @Autowired
    private InstructorCertificationRepository instructorCertificationRepository;

    @Autowired
    private UserBeltRepository userBeltRepository;

    @Autowired
    private TrainingRoomRepository trainingRoomRepository;

    @Autowired
    private TuitionPackageRepository tuitionPackageRepository;

    @Test
    void shouldPersistAndFetchAllSprint1EntitiesWith3NfRelations() {
        Role adminRole = roleRepository.save(new Role(RoleCode.ROLE_ADMIN, "Quản trị viên", "Toàn quyền hệ thống"));
        Role instructorRole = roleRepository.save(new Role(RoleCode.ROLE_INSTRUCTOR, "Huấn luyện viên", "Giảng dạy"));

        User user = userRepository.save(new User("master@lacviet.vn", "hashed-secret", "Nguyễn Văn Võ"));
        userRoleRepository.save(new UserRole(user, adminRole));
        userRoleRepository.save(new UserRole(user, instructorRole));

        StudentProfile studentProfile = studentProfileRepository.save(
                new StudentProfile(user, "HV20260001", LocalDate.of(2026, 1, 10)));
        InstructorProfile instructorProfile = instructorProfileRepository.save(
                new InstructorProfile(user, "HLV001"));
        StaffProfile staffProfile = staffProfileRepository.save(
                new StaffProfile(user, "NV001", StaffPosition.OPERATION_STAFF, LocalDate.of(2025, 6, 1)));

        MartialArt tkd = martialArtRepository.save(new MartialArt("TKD", "Taekwondo", true));
        BeltRank blackBelt = beltRankRepository.save(new BeltRank(tkd, "Đai Đen 1 Đẳng", "#111827", 5));

        instructorSpecialtyRepository.save(new InstructorSpecialty(instructorProfile, tkd));
        instructorCertificationRepository.save(
                new InstructorCertification(instructorProfile, "HLV Quốc gia Taekwondo", "Liên đoàn Taekwondo VN"));
        userBeltRepository.save(new UserBelt(user, blackBelt, LocalDate.of(2024, 5, 20), true));

        TrainingRoom room = trainingRoomRepository.save(new TrainingRoom("FLOOR-A", "Sàn Tatami A", RoomType.TATAMI, 30));
        TuitionPackage pkg = new TuitionPackage("PKG-TKD-1M", "Gói Taekwondo 1 tháng",
                PackageType.GROUP_MONTHLY, new BigDecimal("850000.00"));
        pkg.setMartialArt(tkd);
        pkg.setDurationDays(30);
        tuitionPackageRepository.save(pkg);

        entityManager.flush();
        entityManager.clear();

        User fetchedUser = userRepository.findByEmailIgnoreCaseWithRoles("MASTER@lacviet.vn").orElseThrow();
        assertThat(fetchedUser.getCreatedAt()).isNotNull();
        assertThat(fetchedUser.getUpdatedAt()).isNotNull();
        assertThat(fetchedUser.getUserRoles()).hasSize(2);

        assertThat(studentProfileRepository.findByUserIdWithUser(user.getId()))
                .isPresent()
                .get()
                .extracting(StudentProfile::getStudentCode)
                .isEqualTo(studentProfile.getStudentCode());

        assertThat(instructorProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE)).hasSize(1);
        assertThat(staffProfileRepository.findByUserIdWithUser(user.getId()))
                .isPresent()
                .get()
                .extracting(StaffProfile::getStaffCode)
                .isEqualTo(staffProfile.getStaffCode());

        assertThat(beltRankRepository.findByMartialArtIdWithMartialArt(tkd.getId())).hasSize(1);
        assertThat(instructorSpecialtyRepository.findByInstructorProfileIdWithMartialArt(instructorProfile.getId()))
                .hasSize(1);
        assertThat(instructorCertificationRepository.findByInstructorProfileIdWithMartialArt(instructorProfile.getId()))
                .hasSize(1);

        List<UserBelt> currentBelts = userBeltRepository.findCurrentBeltsByUserId(user.getId());
        assertThat(currentBelts).hasSize(1);
        assertThat(currentBelts.get(0).getBeltRank().getMartialArt().getCode()).isEqualTo("TKD");

        assertThat(trainingRoomRepository.findByCodeIgnoreCase("floor-a"))
                .isPresent()
                .get()
                .extracting(TrainingRoom::getName)
                .isEqualTo(room.getName());
        assertThat(tuitionPackageRepository.findActiveWithMartialArt()).hasSize(1);
    }
}
