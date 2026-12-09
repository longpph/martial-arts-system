package com.martialartssystem.model.booking;

import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.catalog.TrainingRoom;
import com.martialartssystem.model.common.BaseAuditableEntity;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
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
import jakarta.persistence.Version;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Buổi tập kèm riêng 1-1 giữa Học viên và Huấn luyện viên (BR-007 & BR-013).
 * Có @Version để kiểm soát đồng thời (Optimistic Locking) chống đặt/duyệt trùng slot.
 */
@Entity
@Table(
        name = "private_sessions",
        indexes = {
                @Index(name = "idx_private_sessions_instructor_date",
                        columnList = "instructor_profile_id, session_date, start_time, end_time"),
                @Index(name = "idx_private_sessions_room_date",
                        columnList = "room_id, session_date, start_time, end_time")
        }
)
public class PrivateSession extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "student_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_private_sessions_student")
    )
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "instructor_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_private_sessions_instructor")
    )
    private InstructorProfile instructorProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_art_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_private_sessions_martial_art")
    )
    private MartialArt martialArt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "enrollment_id",
            foreignKey = @ForeignKey(name = "fk_private_sessions_enrollment")
    )
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "room_id",
            foreignKey = @ForeignKey(name = "fk_private_sessions_room")
    )
    private TrainingRoom room;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "goal_note", length = 500)
    private String goalNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PrivateSessionStatus status = PrivateSessionStatus.PENDING;

    @Column(name = "cancel_reason", length = 300)
    private String cancelReason;

    @Column(name = "instructor_feedback", columnDefinition = "TEXT")
    private String instructorFeedback;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    public PrivateSession() {
    }

    public PrivateSession(
            StudentProfile studentProfile,
            InstructorProfile instructorProfile,
            MartialArt martialArt,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime
    ) {
        this.studentProfile = studentProfile;
        this.instructorProfile = instructorProfile;
        this.martialArt = martialArt;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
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

    public InstructorProfile getInstructorProfile() {
        return instructorProfile;
    }

    public void setInstructorProfile(InstructorProfile instructorProfile) {
        this.instructorProfile = instructorProfile;
    }

    public MartialArt getMartialArt() {
        return martialArt;
    }

    public void setMartialArt(MartialArt martialArt) {
        this.martialArt = martialArt;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public TrainingRoom getRoom() {
        return room;
    }

    public void setRoom(TrainingRoom room) {
        this.room = room;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getGoalNote() {
        return goalNote;
    }

    public void setGoalNote(String goalNote) {
        this.goalNote = goalNote;
    }

    public PrivateSessionStatus getStatus() {
        return status;
    }

    public void setStatus(PrivateSessionStatus status) {
        this.status = status;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getInstructorFeedback() {
        return instructorFeedback;
    }

    public void setInstructorFeedback(String instructorFeedback) {
        this.instructorFeedback = instructorFeedback;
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
        PrivateSession other = (PrivateSession) o;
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
        return "PrivateSession{id=" + id + ", sessionDate=" + sessionDate
                + ", startTime=" + startTime + ", endTime=" + endTime + ", status=" + status + '}';
    }
}
