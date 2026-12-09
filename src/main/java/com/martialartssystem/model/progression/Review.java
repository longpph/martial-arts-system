package com.martialartssystem.model.progression;

import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.training.MartialClass;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Đánh giá trung thực của Học viên cho Lớp nhóm hoặc Buổi kèm 1-1 (ADR-008, BR-011, BR-014).
 * Chuẩn 3NF: không lưu instructor_profile_id (suy ra qua martial_class hoặc private_session).
 */
@Entity
@Table(
        name = "reviews",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_reviews_private_session", columnNames = "private_session_id")
        }
)
@EntityListeners(AuditingEntityListener.class)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "student_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_reviews_student")
    )
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "martial_class_id",
            foreignKey = @ForeignKey(name = "fk_reviews_class")
    )
    private MartialClass martialClass;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "private_session_id",
            foreignKey = @ForeignKey(name = "fk_reviews_private_session")
    )
    private PrivateSession privateSession;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "is_visible", nullable = false)
    private boolean visible = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Review() {
    }

    public Review(StudentProfile studentProfile, Integer rating, String comment) {
        this.studentProfile = studentProfile;
        this.rating = rating;
        this.comment = comment;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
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

    public MartialClass getMartialClass() {
        return martialClass;
    }

    public void setMartialClass(MartialClass martialClass) {
        this.martialClass = martialClass;
    }

    public PrivateSession getPrivateSession() {
        return privateSession;
    }

    public void setPrivateSession(PrivateSession privateSession) {
        this.privateSession = privateSession;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
        Review other = (Review) o;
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
        return "Review{id=" + id + ", rating=" + rating + ", visible=" + visible + '}';
    }
}
