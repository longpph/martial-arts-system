package com.martialartssystem.repository.iam;

import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.iam.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUserId(Long userId);

    Optional<StudentProfile> findByStudentCode(String studentCode);

    boolean existsByUserId(Long userId);

    boolean existsByStudentCode(String studentCode);

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user WHERE sp.id = :id")
    Optional<StudentProfile> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user WHERE sp.user.id = :userId")
    Optional<StudentProfile> findByUserIdWithUser(@Param("userId") Long userId);

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user u WHERE u.status = :status ORDER BY u.fullName ASC")
    List<StudentProfile> findAllByUserStatusWithUser(@Param("status") UserStatus status);

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user u ORDER BY u.fullName ASC")
    List<StudentProfile> findAllWithUser();
}
