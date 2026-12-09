package com.martialartssystem.repository.finance;

import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.model.finance.Enrollment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Enrollment e WHERE e.id = :id")
    Optional<Enrollment> findByIdForUpdate(@Param("id") Long id);

    long countByMartialClassIdAndStatus(Long martialClassId, EnrollmentStatus status);

    long countByMartialClassIdAndStatusIn(Long martialClassId, Collection<EnrollmentStatus> statuses);

    @Query("""
            SELECT e.martialClass.id, COUNT(e.id)
            FROM Enrollment e
            WHERE e.martialClass.id IN :classIds
              AND e.status = :status
            GROUP BY e.martialClass.id
            """)
    List<Object[]> countByMartialClassIdsAndStatus(
            @Param("classIds") Collection<Long> classIds,
            @Param("status") EnrollmentStatus status
    );

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH e.tuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            LEFT JOIN FETCH e.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH mc.instructorProfile
            LEFT JOIN FETCH e.preferredInstructor pi
            LEFT JOIN FETCH pi.user
            WHERE e.id = :id
            """)
    Optional<Enrollment> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.tuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            LEFT JOIN FETCH e.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH mc.instructorProfile
            LEFT JOIN FETCH e.preferredInstructor pi
            LEFT JOIN FETCH pi.user
            WHERE e.studentProfile.id = :studentProfileId
            ORDER BY e.createdAt DESC, e.id DESC
            """)
    List<Enrollment> findByStudentProfileIdWithDetails(@Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.studentProfile sp
            JOIN FETCH sp.user
            WHERE e.martialClass.id = :martialClassId
              AND e.status = :status
            ORDER BY sp.user.fullName ASC
            """)
    List<Enrollment> findByMartialClassIdAndStatusWithStudent(
            @Param("martialClassId") Long martialClassId,
            @Param("status") EnrollmentStatus status
    );

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH e.tuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            LEFT JOIN FETCH e.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH e.preferredInstructor pi
            LEFT JOIN FETCH pi.user
            ORDER BY e.createdAt DESC, e.id DESC
            """)
    List<Enrollment> findAllWithDetails();

    boolean existsByStudentProfileIdAndMartialClassIdAndStatusIn(
            Long studentProfileId,
            Long martialClassId,
            Collection<EnrollmentStatus> statuses
    );

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH e.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH mc.instructorProfile
            LEFT JOIN FETCH e.preferredInstructor pi
            WHERE e.status IN :statuses
              AND (mc.instructorProfile.id = :instructorProfileId
                   OR pi.id = :instructorProfileId)
            ORDER BY sp.user.fullName ASC, e.id DESC
            """)
    List<Enrollment> findManagedByInstructorWithStudent(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("statuses") Collection<EnrollmentStatus> statuses
    );

    @Query("""
            SELECT COUNT(e.id) > 0 FROM Enrollment e
            LEFT JOIN e.martialClass mc
            LEFT JOIN e.preferredInstructor pi
            WHERE e.studentProfile.id = :studentProfileId
              AND e.status IN :statuses
              AND (mc.instructorProfile.id = :instructorProfileId
                   OR pi.id = :instructorProfileId)
            """)
    boolean existsManagedByInstructor(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("studentProfileId") Long studentProfileId,
            @Param("statuses") Collection<EnrollmentStatus> statuses
    );

    @Query("""
            SELECT COUNT(e.id) > 0 FROM Enrollment e
            JOIN e.martialClass mc
            WHERE mc.instructorProfile.id = :instructorProfileId
              AND e.studentProfile.id = :studentProfileId
              AND mc.martialArt.id = :martialArtId
              AND e.status IN :statuses
            """)
    boolean existsDirectGroupTeachingForMartialArt(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialArtId") Long martialArtId,
            @Param("statuses") Collection<EnrollmentStatus> statuses
    );
}
