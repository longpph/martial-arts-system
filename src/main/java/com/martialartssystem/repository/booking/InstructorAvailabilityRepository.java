package com.martialartssystem.repository.booking;

import com.martialartssystem.model.booking.InstructorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InstructorAvailabilityRepository extends JpaRepository<InstructorAvailability, Long> {

    @Query("""
            SELECT a FROM InstructorAvailability a
            JOIN FETCH a.instructorProfile ip
            JOIN FETCH ip.user
            WHERE a.id = :id
            """)
    Optional<InstructorAvailability> findByIdWithInstructor(@Param("id") Long id);

    @Query("""
            SELECT a FROM InstructorAvailability a
            WHERE a.instructorProfile.id = :instructorProfileId
            ORDER BY a.recurring DESC, a.dayOfWeek ASC, a.specificDate ASC, a.startTime ASC
            """)
    List<InstructorAvailability> findByInstructorProfileIdOrdered(
            @Param("instructorProfileId") Long instructorProfileId);

    @Query("""
            SELECT a FROM InstructorAvailability a
            WHERE a.instructorProfile.id = :instructorProfileId
              AND a.active = true
              AND (
                  (a.recurring = true AND a.dayOfWeek = :dayOfWeek)
                  OR (a.recurring = false AND a.specificDate = :targetDate)
              )
            ORDER BY a.startTime ASC
            """)
    List<InstructorAvailability> findActiveApplicableForDate(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("dayOfWeek") Integer dayOfWeek,
            @Param("targetDate") LocalDate targetDate
    );
}
