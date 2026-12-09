package com.martialartssystem.model.training;

import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.model.catalog.TrainingRoom;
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
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Buổi học thực tế được sinh từ class_schedules (hỗ trợ gán Thầy dạy thay & chống trùng lịch BR-002).
 */
@Entity
@Table(
        name = "class_sessions",
        indexes = {
                @Index(name = "idx_class_sessions_instructor_date",
                        columnList = "instructor_profile_id, session_date, start_time, end_time"),
                @Index(name = "idx_class_sessions_room_date",
                        columnList = "room_id, session_date, start_time, end_time")
        }
)
public class ClassSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_class_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_sessions_class")
    )
    private MartialClass martialClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "instructor_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_sessions_instructor")
    )
    private InstructorProfile instructorProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "room_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_sessions_room")
    )
    private TrainingRoom room;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "topic", length = 200)
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClassSessionStatus status = ClassSessionStatus.SCHEDULED;

    @Column(name = "notes", length = 500)
    private String notes;

    public ClassSession() {
    }

    public ClassSession(
            MartialClass martialClass,
            InstructorProfile instructorProfile,
            TrainingRoom room,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime
    ) {
        this.martialClass = martialClass;
        this.instructorProfile = instructorProfile;
        this.room = room;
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

    public MartialClass getMartialClass() {
        return martialClass;
    }

    public void setMartialClass(MartialClass martialClass) {
        this.martialClass = martialClass;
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

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public ClassSessionStatus getStatus() {
        return status;
    }

    public void setStatus(ClassSessionStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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
        ClassSession other = (ClassSession) o;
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
        return "ClassSession{id=" + id + ", sessionDate=" + sessionDate
                + ", startTime=" + startTime + ", endTime=" + endTime
                + ", status=" + status + '}';
    }
}
