package com.martialartssystem.repository.catalog;

import com.martialartssystem.model.catalog.InstructorCertification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InstructorCertificationRepository extends JpaRepository<InstructorCertification, Long> {

    @Query("""
            SELECT c FROM InstructorCertification c
            LEFT JOIN FETCH c.martialArt
            WHERE c.instructorProfile.id = :instructorProfileId
            ORDER BY c.issuedDate DESC, c.id DESC
            """)
    List<InstructorCertification> findByInstructorProfileIdWithMartialArt(
            @Param("instructorProfileId") Long instructorProfileId);
}
