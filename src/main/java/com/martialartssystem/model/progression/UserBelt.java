package com.martialartssystem.model.progression;

import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.iam.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Bảng đai hợp nhất cho cả Học viên và Thầy/HLV (chuẩn 3NF - ADR-008 & ADR-009).
 * Không lưu cột martial_art_id (suy ra từ belt_rank.martial_art).
 */
@Entity
@Table(
        name = "user_belts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_belts_cert_code", columnNames = "certificate_code"),
                @UniqueConstraint(name = "uk_user_belts_promotion", columnNames = "belt_promotion_id")
        },
        indexes = {
                @Index(name = "idx_user_belts_current", columnList = "user_id, is_current")
        }
)
@EntityListeners(AuditingEntityListener.class)
public class UserBelt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_belts_user")
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "belt_rank_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_belts_belt_rank")
    )
    private BeltRank beltRank;

    @Column(name = "achieved_date", nullable = false)
    private LocalDate achievedDate;

    @Column(name = "certificate_code", length = 50)
    private String certificateCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "belt_promotion_id",
            foreignKey = @ForeignKey(name = "fk_user_belts_promotion")
    )
    private BeltPromotion beltPromotion;

    @Column(name = "is_current", nullable = false)
    private boolean current = true;

    @Column(name = "notes", length = 300)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public UserBelt() {
    }

    public UserBelt(User user, BeltRank beltRank, LocalDate achievedDate, boolean current) {
        this.user = user;
        this.beltRank = beltRank;
        this.achievedDate = achievedDate;
        this.current = current;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BeltRank getBeltRank() {
        return beltRank;
    }

    public void setBeltRank(BeltRank beltRank) {
        this.beltRank = beltRank;
    }

    public LocalDate getAchievedDate() {
        return achievedDate;
    }

    public void setAchievedDate(LocalDate achievedDate) {
        this.achievedDate = achievedDate;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }

    public BeltPromotion getBeltPromotion() {
        return beltPromotion;
    }

    public void setBeltPromotion(BeltPromotion beltPromotion) {
        this.beltPromotion = beltPromotion;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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
        UserBelt other = (UserBelt) o;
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
        return "UserBelt{id=" + id + ", achievedDate=" + achievedDate + ", current=" + current + '}';
    }
}
