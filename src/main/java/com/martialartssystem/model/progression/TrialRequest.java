package com.martialartssystem.model.progression;

import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.common.BaseAuditableEntity;
import com.martialartssystem.model.iam.StaffProfile;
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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 * Yêu cầu đăng ký học thử miễn phí từ khách vãng lai (Guest -> Trial -> Student).
 */
@Entity
@Table(name = "trial_requests")
public class TrialRequest extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_art_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_trial_requests_martial_art")
    )
    private MartialArt martialArt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "scheduled_session_id",
            foreignKey = @ForeignKey(name = "fk_trial_requests_session")
    )
    private ClassSession scheduledSession;

    @Column(name = "preferred_schedule_note", length = 300)
    private String preferredScheduleNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TrialRequestStatus status = TrialRequestStatus.NEW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "assigned_staff_id",
            foreignKey = @ForeignKey(name = "fk_trial_requests_staff")
    )
    private StaffProfile assignedStaff;

    @Column(name = "note", length = 500)
    private String note;

    public TrialRequest() {
    }

    public TrialRequest(String fullName, String phone, MartialArt martialArt) {
        this.fullName = fullName;
        this.phone = phone;
        this.martialArt = martialArt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MartialArt getMartialArt() {
        return martialArt;
    }

    public void setMartialArt(MartialArt martialArt) {
        this.martialArt = martialArt;
    }

    public ClassSession getScheduledSession() {
        return scheduledSession;
    }

    public void setScheduledSession(ClassSession scheduledSession) {
        this.scheduledSession = scheduledSession;
    }

    public String getPreferredScheduleNote() {
        return preferredScheduleNote;
    }

    public void setPreferredScheduleNote(String preferredScheduleNote) {
        this.preferredScheduleNote = preferredScheduleNote;
    }

    public TrialRequestStatus getStatus() {
        return status;
    }

    public void setStatus(TrialRequestStatus status) {
        this.status = status;
    }

    public StaffProfile getAssignedStaff() {
        return assignedStaff;
    }

    public void setAssignedStaff(StaffProfile assignedStaff) {
        this.assignedStaff = assignedStaff;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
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
        TrialRequest other = (TrialRequest) o;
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
        return "TrialRequest{id=" + id + ", fullName='" + fullName
                + "', phone='" + phone + "', status=" + status + '}';
    }
}
