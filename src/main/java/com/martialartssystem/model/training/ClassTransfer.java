package com.martialartssystem.model.training;

import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Nhật ký chuyển lớp bắt buộc khi đổi lớp cố định của một ghi danh (ADR-013, BR-006).
 */
@Entity
@Table(name = "class_transfers")
public class ClassTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "enrollment_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_transfers_enrollment")
    )
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "from_class_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_transfers_from_class")
    )
    private MartialClass fromClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "to_class_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_transfers_to_class")
    )
    private MartialClass toClass;

    @Column(name = "reason", length = 300)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "transferred_by_user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_transfers_by_user")
    )
    private User transferredByUser;

    @Column(name = "transferred_at", nullable = false, updatable = false)
    private LocalDateTime transferredAt;

    public ClassTransfer() {
    }

    public ClassTransfer(
            Enrollment enrollment,
            MartialClass fromClass,
            MartialClass toClass,
            String reason,
            User transferredByUser
    ) {
        this.enrollment = enrollment;
        this.fromClass = fromClass;
        this.toClass = toClass;
        this.reason = reason;
        this.transferredByUser = transferredByUser;
    }

    @PrePersist
    protected void onCreate() {
        if (this.transferredAt == null) {
            this.transferredAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public MartialClass getFromClass() {
        return fromClass;
    }

    public void setFromClass(MartialClass fromClass) {
        this.fromClass = fromClass;
    }

    public MartialClass getToClass() {
        return toClass;
    }

    public void setToClass(MartialClass toClass) {
        this.toClass = toClass;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public User getTransferredByUser() {
        return transferredByUser;
    }

    public void setTransferredByUser(User transferredByUser) {
        this.transferredByUser = transferredByUser;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }

    public void setTransferredAt(LocalDateTime transferredAt) {
        this.transferredAt = transferredAt;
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
        ClassTransfer other = (ClassTransfer) o;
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
        return "ClassTransfer{id=" + id + ", transferredAt=" + transferredAt + '}';
    }
}
