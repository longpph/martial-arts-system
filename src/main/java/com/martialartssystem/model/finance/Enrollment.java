package com.martialartssystem.model.finance;

import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.model.common.BaseAuditableEntity;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.training.MartialClass;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Ghi danh học viên theo gói học (ADR-013: 1 gói lớp nhóm gắn cố định 1 lớp học).
 */
@Entity
@Table(
        name = "enrollments",
        indexes = {
                @Index(name = "idx_enrollments_class_status", columnList = "martial_class_id, status")
        }
)
public class Enrollment extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "student_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_student")
    )
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "tuition_package_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_package")
    )
    private TuitionPackage tuitionPackage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "martial_class_id",
            foreignKey = @ForeignKey(name = "fk_enrollments_class")
    )
    private MartialClass martialClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "preferred_instructor_id",
            foreignKey = @ForeignKey(name = "fk_enrollments_instructor")
    )
    private InstructorProfile preferredInstructor;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // Historical Snapshot (ADR-008): lưu lại số buổi tại thời điểm mua gói
    @Column(name = "total_sessions")
    private Integer totalSessions;

    @Column(name = "remaining_sessions")
    private Integer remainingSessions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private EnrollmentStatus status = EnrollmentStatus.PENDING_PAYMENT;

    @Column(name = "pause_start_date")
    private LocalDate pauseStartDate;

    @Column(name = "pause_end_date")
    private LocalDate pauseEndDate;

    @Column(name = "pause_count", nullable = false)
    private int pauseCount = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_created_by")
    )
    private User createdByUser;

    public Enrollment() {
    }

    public Enrollment(
            StudentProfile studentProfile,
            TuitionPackage tuitionPackage,
            LocalDate startDate,
            LocalDate endDate,
            User createdByUser
    ) {
        this.studentProfile = studentProfile;
        this.tuitionPackage = tuitionPackage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdByUser = createdByUser;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StudentProfile getStudentProfile() {
        return studentProfile;
    }

    public void setStudentProfile(StudentProfile studentProfile) {
        this.studentProfile = studentProfile;
    }

    public TuitionPackage getTuitionPackage() {
        return tuitionPackage;
    }

    public void setTuitionPackage(TuitionPackage tuitionPackage) {
        this.tuitionPackage = tuitionPackage;
    }

    public MartialClass getMartialClass() {
        return martialClass;
    }

    public void setMartialClass(MartialClass martialClass) {
        this.martialClass = martialClass;
    }

    public InstructorProfile getPreferredInstructor() {
        return preferredInstructor;
    }

    public void setPreferredInstructor(InstructorProfile preferredInstructor) {
        this.preferredInstructor = preferredInstructor;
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

    public Integer getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(Integer totalSessions) {
        this.totalSessions = totalSessions;
    }

    public Integer getRemainingSessions() {
        return remainingSessions;
    }

    public void setRemainingSessions(Integer remainingSessions) {
        this.remainingSessions = remainingSessions;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public LocalDate getPauseStartDate() {
        return pauseStartDate;
    }

    public void setPauseStartDate(LocalDate pauseStartDate) {
        this.pauseStartDate = pauseStartDate;
    }

    public LocalDate getPauseEndDate() {
        return pauseEndDate;
    }

    public void setPauseEndDate(LocalDate pauseEndDate) {
        this.pauseEndDate = pauseEndDate;
    }

    public int getPauseCount() {
        return pauseCount;
    }

    public void setPauseCount(int pauseCount) {
        this.pauseCount = pauseCount;
    }

    public User getCreatedByUser() {
        return createdByUser;
    }

    public void setCreatedByUser(User createdByUser) {
        this.createdByUser = createdByUser;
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
        Enrollment other = (Enrollment) o;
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
        return "Enrollment{id=" + id + ", startDate=" + startDate
                + ", endDate=" + endDate + ", status=" + status + '}';
    }
}
