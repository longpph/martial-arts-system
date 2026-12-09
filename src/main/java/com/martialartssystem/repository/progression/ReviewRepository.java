package com.martialartssystem.repository.progression;

import com.martialartssystem.model.progression.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByPrivateSessionId(Long privateSessionId);

    boolean existsByStudentProfileIdAndMartialClassId(Long studentProfileId, Long martialClassId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.studentProfile sp
            JOIN FETCH sp.user
            WHERE r.martialClass.id = :martialClassId
              AND r.visible = true
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<Review> findVisibleByMartialClassIdWithStudent(@Param("martialClassId") Long martialClassId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH r.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH r.privateSession ps
            LEFT JOIN FETCH ps.martialArt
            WHERE r.visible = true
              AND (
                  (mc IS NOT NULL AND mc.instructorProfile.id = :instructorProfileId)
                  OR (ps IS NOT NULL AND ps.instructorProfile.id = :instructorProfileId)
              )
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<Review> findVisibleByInstructorProfileIdWithDetails(
            @Param("instructorProfileId") Long instructorProfileId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH r.martialClass mc
            LEFT JOIN FETCH mc.instructorProfile mcIp
            LEFT JOIN FETCH mcIp.user
            LEFT JOIN FETCH r.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            WHERE sp.id = :studentProfileId
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<Review> findByStudentProfileIdWithDetails(@Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH r.martialClass mc
            LEFT JOIN FETCH mc.instructorProfile mcIp
            LEFT JOIN FETCH mcIp.user
            LEFT JOIN FETCH r.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<Review> findAllWithDetails();
}
