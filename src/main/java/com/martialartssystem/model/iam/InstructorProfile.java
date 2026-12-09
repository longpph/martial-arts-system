package com.martialartssystem.model.iam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.proxy.HibernateProxy;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(
        name = "instructor_profiles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_instructor_profiles_user", columnNames = "user_id"),
                @UniqueConstraint(name = "uk_instructor_profiles_code", columnNames = "instructor_code")
        }
)
public class InstructorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_instructor_profiles_user")
    )
    private User user;

    @Column(name = "instructor_code", nullable = false, length = 30)
    private String instructorCode;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "portrait_url", length = 500)
    private String portraitUrl;

    @Column(name = "years_of_experience", nullable = false)
    private int yearsOfExperience = 0;

    @Column(name = "private_hourly_rate", precision = 12, scale = 2)
    private BigDecimal privateHourlyRate;

    @Column(name = "is_accepting_private", nullable = false)
    private boolean acceptingPrivate = true;

    public InstructorProfile() {
    }

    public InstructorProfile(User user, String instructorCode) {
        this.user = user;
        this.instructorCode = instructorCode;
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

    public String getInstructorCode() {
        return instructorCode;
    }

    public void setInstructorCode(String instructorCode) {
        this.instructorCode = instructorCode;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPortraitUrl() {
        return portraitUrl;
    }

    public void setPortraitUrl(String portraitUrl) {
        this.portraitUrl = portraitUrl;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public BigDecimal getPrivateHourlyRate() {
        return privateHourlyRate;
    }

    public void setPrivateHourlyRate(BigDecimal privateHourlyRate) {
        this.privateHourlyRate = privateHourlyRate;
    }

    public boolean isAcceptingPrivate() {
        return acceptingPrivate;
    }

    public void setAcceptingPrivate(boolean acceptingPrivate) {
        this.acceptingPrivate = acceptingPrivate;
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
        InstructorProfile other = (InstructorProfile) o;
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
        return "InstructorProfile{id=" + id + ", instructorCode='" + instructorCode
                + "', yearsOfExperience=" + yearsOfExperience + ", acceptingPrivate=" + acceptingPrivate + '}';
    }
}
