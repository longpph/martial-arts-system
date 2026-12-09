package com.martialartssystem.repository.catalog;

import com.martialartssystem.model.catalog.InstructorSpecialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InstructorSpecialtyRepository extends JpaRepository<InstructorSpecialty, Long> {

    @Query("""
            SELECT s FROM InstructorSpecialty s
            JOIN FETCH s.martialArt
            WHERE s.instructorProfile.id = :instructorProfileId
            ORDER BY s.martialArt.name ASC
            """)
    List<InstructorSpecialty> findByInstructorProfileIdWithMartialArt(
            @Param("instructorProfileId") Long instructorProfileId);

    @Query("""
            SELECT s FROM InstructorSpecialty s
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            WHERE s.martialArt.id = :martialArtId
            ORDER BY ip.user.fullName ASC
            """)
    List<InstructorSpecialty> findByMartialArtIdWithInstructor(@Param("martialArtId") Long martialArtId);

    Optional<InstructorSpecialty> findByInstructorProfileIdAndMartialArtId(
            Long instructorProfileId, Long martialArtId);

    boolean existsByInstructorProfileIdAndMartialArtId(Long instructorProfileId, Long martialArtId);
}
