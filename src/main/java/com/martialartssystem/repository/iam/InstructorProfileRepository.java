package com.martialartssystem.repository.iam;

import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.enums.UserStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InstructorProfileRepository extends JpaRepository<InstructorProfile, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ip FROM InstructorProfile ip WHERE ip.id = :id")
    Optional<InstructorProfile> findByIdForUpdate(@Param("id") Long id);

    Optional<InstructorProfile> findByUserId(Long userId);

    Optional<InstructorProfile> findByInstructorCode(String instructorCode);

    boolean existsByUserId(Long userId);

    boolean existsByInstructorCode(String instructorCode);

    @Query("SELECT ip FROM InstructorProfile ip JOIN FETCH ip.user WHERE ip.id = :id")
    Optional<InstructorProfile> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT ip FROM InstructorProfile ip JOIN FETCH ip.user WHERE ip.user.id = :userId")
    Optional<InstructorProfile> findByUserIdWithUser(@Param("userId") Long userId);

    @Query("SELECT ip FROM InstructorProfile ip JOIN FETCH ip.user u WHERE u.status = :status ORDER BY u.fullName ASC")
    List<InstructorProfile> findAllByUserStatusWithUser(@Param("status") UserStatus status);

    @Query("SELECT ip FROM InstructorProfile ip JOIN FETCH ip.user")
    List<InstructorProfile> findAllWithUser();
}
