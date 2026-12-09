package com.martialartssystem.model.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.common.BaseAuditableEntity;
import com.martialartssystem.model.iam.InstructorProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Lớp học cố định (chuẩn 3NF - ADR-008 & ADR-010).
 * Không lưu cột current_students; sĩ số hiện tại tính động qua EnrollmentRepository.
 */
@Entity
@Table(
        name = "martial_classes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_martial_classes_code", columnNames = "class_code")
        }
)
public class MartialClass extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_code", nullable = false, length = 30)
    private String classCode;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_art_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_martial_classes_martial_art")
    )
    private MartialArt martialArt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "instructor_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_martial_classes_instructor")
    )
    private InstructorProfile instructorProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "room_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_martial_classes_room")
    )
    private TrainingRoom room;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_level", nullable = false, length = 20)
    private SkillLevel skillLevel = SkillLevel.ALL_LEVELS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "min_belt_rank_id",
            foreignKey = @ForeignKey(name = "fk_martial_classes_min_belt")
    )
    private BeltRank minBeltRank;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "max_belt_rank_id",
            foreignKey = @ForeignKey(name = "fk_martial_classes_max_belt")
    )
    private BeltRank maxBeltRank;

    @Column(name = "max_students", nullable = false)
    private Integer maxStudents;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MartialClassStatus status = MartialClassStatus.DRAFT;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public MartialClass() {
    }

    public MartialClass(
            String classCode,
            String name,
            MartialArt martialArt,
            InstructorProfile instructorProfile,
            TrainingRoom room,
            Integer maxStudents,
            LocalDate startDate
    ) {
        this.classCode = classCode;
        this.name = name;
        this.martialArt = martialArt;
        this.instructorProfile = instructorProfile;
        this.room = room;
        this.maxStudents = maxStudents;
        this.startDate = startDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MartialArt getMartialArt() {
        return martialArt;
    }

    public void setMartialArt(MartialArt martialArt) {
        this.martialArt = martialArt;
    }

    public InstructorProfile getInstructorProfile() {
        return instructorProfile;
    }

    public void setInstructorProfile(InstructorProfile instructorProfile) {
        this.instructorProfile = instructorProfile;
    }

    public TrainingRoom getRoom() {
        return room;
    }

    public void setRoom(TrainingRoom room) {
        this.room = room;
    }

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) {
        this.skillLevel = skillLevel;
    }

    public BeltRank getMinBeltRank() {
        return minBeltRank;
    }

    public void setMinBeltRank(BeltRank minBeltRank) {
        this.minBeltRank = minBeltRank;
    }

    public BeltRank getMaxBeltRank() {
        return maxBeltRank;
    }

    public void setMaxBeltRank(BeltRank maxBeltRank) {
        this.maxBeltRank = maxBeltRank;
    }

    public Integer getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(Integer maxStudents) {
        this.maxStudents = maxStudents;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public MartialClassStatus getStatus() {
        return status;
    }

    public void setStatus(MartialClassStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        MartialClass other = (MartialClass) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return this instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "MartialClass{id=" + id + ", classCode='" + classCode + "', name='" + name
                + "', status=" + status + '}';
    }
}
