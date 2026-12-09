package com.martialartssystem.model.catalog;

import com.martialartssystem.model.iam.InstructorProfile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Entity
@Table(
        name = "instructor_specialties",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_instructor_specialty",
                        columnNames = {"instructor_profile_id", "martial_art_id"}
                )
        }
)
public class InstructorSpecialty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "instructor_profile_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_instructor_specialties_instructor")
    )
    private InstructorProfile instructorProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "martial_art_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_instructor_specialties_martial_art")
    )
    private MartialArt martialArt;

    @Column(name = "can_teach_group", nullable = false)
    private boolean canTeachGroup = true;

    @Column(name = "can_teach_private", nullable = false)
    private boolean canTeachPrivate = true;

    @Column(name = "qualification_note", length = 255)
    private String qualificationNote;

    public InstructorSpecialty() {
    }

    public InstructorSpecialty(InstructorProfile instructorProfile, MartialArt martialArt) {
        this.instructorProfile = instructorProfile;
        this.martialArt = martialArt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isCanTeachGroup() {
        return canTeachGroup;
    }

    public void setCanTeachGroup(boolean canTeachGroup) {
        this.canTeachGroup = canTeachGroup;
    }

    public boolean isCanTeachPrivate() {
        return canTeachPrivate;
    }

    public void setCanTeachPrivate(boolean canTeachPrivate) {
        this.canTeachPrivate = canTeachPrivate;
    }

    public String getQualificationNote() {
        return qualificationNote;
    }

    public void setQualificationNote(String qualificationNote) {
        this.qualificationNote = qualificationNote;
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
        InstructorSpecialty other = (InstructorSpecialty) o;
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
        return "InstructorSpecialty{id=" + id + ", canTeachGroup=" + canTeachGroup
                + ", canTeachPrivate=" + canTeachPrivate + '}';
    }
}
