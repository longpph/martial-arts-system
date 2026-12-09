package com.martialartssystem.repository.iam;

import com.martialartssystem.model.iam.StaffProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long> {

    Optional<StaffProfile> findByUserId(Long userId);

    Optional<StaffProfile> findByStaffCode(String staffCode);

    boolean existsByUserId(Long userId);

    boolean existsByStaffCode(String staffCode);

    @Query("SELECT sp FROM StaffProfile sp JOIN FETCH sp.user WHERE sp.id = :id")
    Optional<StaffProfile> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT sp FROM StaffProfile sp JOIN FETCH sp.user WHERE sp.user.id = :userId")
    Optional<StaffProfile> findByUserIdWithUser(@Param("userId") Long userId);
}
