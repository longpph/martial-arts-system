package com.martialartssystem.model.progression;

import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.common.BaseAuditableEntity;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.training.ClassSession;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Hồ sơ đề xuất, kiểm tra cuối buổi tập và phê duyệt lên đai 2 cấp (ADR-008, ADR-011, BR-009, BR-010).
 * Chuẩn 3NF: không lưu martial_art_id hay total_score (tính động từ 3 điểm thành phần).
 */
@Entity
@Table(
        name = "belt_promotions",
        indexes = {
                @Index(name = "idx_belt_promotions_status", columnList = "status, student_profile_id")
        }
)
public class BeltPromotion extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "student_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_belt_promotions_student")
    )
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "current_belt_rank_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_belt_promotions_current_belt")
    )
    private BeltRank currentBeltRank;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "target_belt_rank_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_belt_promotions_target_belt")
    )
    private BeltRank targetBeltRank;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "class_session_id",
            foreignKey = @ForeignKey(name = "fk_belt_promotions_class_session")
    )
    private ClassSession classSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "private_session_id",
            foreignKey = @ForeignKey(name = "fk_belt_promotions_private_session")
    )
    private PrivateSession privateSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "nominated_by_instructor_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_belt_promotions_instructor")
    )
    private InstructorProfile nominatedByInstructor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private BeltPromotionStatus status = BeltPromotionStatus.NOMINATED;

    @Column(name = "technique_score", precision = 4, scale = 2)
    private BigDecimal techniqueScore;

    @Column(name = "sparring_score", precision = 4, scale = 2)
    private BigDecimal sparringScore;

    @Column(name = "theory_score", precision = 4, scale = 2)
    private BigDecimal theoryScore;

    @Column(name = "examiner_comment", columnDefinition = "TEXT")
    private String examinerComment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "approved_by_admin_id",
            foreignKey = @ForeignKey(name = "fk_belt_promotions_admin")
    )
    private User approvedByAdmin;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "admin_note", length = 300)
    private String adminNote;

    public BeltPromotion() {
    }

    public BeltPromotion(
            StudentProfile studentProfile,
            BeltRank currentBeltRank,
            BeltRank targetBeltRank,
            InstructorProfile nominatedByInstructor
    ) {
        this.studentProfile = studentProfile;
        this.currentBeltRank = currentBeltRank;
        this.targetBeltRank = targetBeltRank;
        this.nominatedByInstructor = nominatedByInstructor;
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

    public BeltRank getCurrentBeltRank() {
        return currentBeltRank;
    }

    public void setCurrentBeltRank(BeltRank currentBeltRank) {
        this.currentBeltRank = currentBeltRank;
    }

    public BeltRank getTargetBeltRank() {
        return targetBeltRank;
    }

    public void setTargetBeltRank(BeltRank targetBeltRank) {
        this.targetBeltRank = targetBeltRank;
    }

    public ClassSession getClassSession() {
        return classSession;
    }

    public void setClassSession(ClassSession classSession) {
        this.classSession = classSession;
    }

    public PrivateSession getPrivateSession() {
        return privateSession;
    }

    public void setPrivateSession(PrivateSession privateSession) {
        this.privateSession = privateSession;
    }

    public InstructorProfile getNominatedByInstructor() {
        return nominatedByInstructor;
    }

    public void setNominatedByInstructor(InstructorProfile nominatedByInstructor) {
        this.nominatedByInstructor = nominatedByInstructor;
    }

    public BeltPromotionStatus getStatus() {
        return status;
    }

    public void setStatus(BeltPromotionStatus status) {
        this.status = status;
    }

    public BigDecimal getTechniqueScore() {
        return techniqueScore;
    }

    public void setTechniqueScore(BigDecimal techniqueScore) {
        this.techniqueScore = techniqueScore;
    }

    public BigDecimal getSparringScore() {
        return sparringScore;
    }

    public void setSparringScore(BigDecimal sparringScore) {
        this.sparringScore = sparringScore;
    }

    public BigDecimal getTheoryScore() {
        return theoryScore;
    }

    public void setTheoryScore(BigDecimal theoryScore) {
        this.theoryScore = theoryScore;
    }

    public String getExaminerComment() {
        return examinerComment;
    }

    public void setExaminerComment(String examinerComment) {
        this.examinerComment = examinerComment;
    }

    public User getApprovedByAdmin() {
        return approvedByAdmin;
    }

    public void setApprovedByAdmin(User approvedByAdmin) {
        this.approvedByAdmin = approvedByAdmin;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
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
        BeltPromotion other = (BeltPromotion) o;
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
        return "BeltPromotion{id=" + id + ", status=" + status + '}';
    }
}
