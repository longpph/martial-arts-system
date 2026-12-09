package com.martialartssystem.repository.progression;

import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.model.progression.BeltPromotion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BeltPromotionRepository extends JpaRepository<BeltPromotion, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bp FROM BeltPromotion bp WHERE bp.id = :id")
    Optional<BeltPromotion> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT bp FROM BeltPromotion bp
            JOIN FETCH bp.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH bp.currentBeltRank cb
            JOIN FETCH cb.martialArt
            JOIN FETCH bp.targetBeltRank tb
            JOIN FETCH tb.martialArt
            JOIN FETCH bp.nominatedByInstructor ni
            JOIN FETCH ni.user
            LEFT JOIN FETCH bp.classSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH bp.privateSession ps
            LEFT JOIN FETCH bp.approvedByAdmin
            WHERE bp.id = :id
            """)
    Optional<BeltPromotion> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT bp FROM BeltPromotion bp
            JOIN FETCH bp.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH bp.currentBeltRank cb
            JOIN FETCH cb.martialArt
            JOIN FETCH bp.targetBeltRank tb
            JOIN FETCH bp.nominatedByInstructor ni
            JOIN FETCH ni.user
            LEFT JOIN FETCH bp.classSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH bp.privateSession ps
            LEFT JOIN FETCH bp.approvedByAdmin
            WHERE sp.id = :studentProfileId
            ORDER BY bp.createdAt DESC, bp.id DESC
            """)
    List<BeltPromotion> findByStudentProfileIdWithDetails(@Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT bp FROM BeltPromotion bp
            JOIN FETCH bp.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH bp.currentBeltRank cb
            JOIN FETCH cb.martialArt
            JOIN FETCH bp.targetBeltRank tb
            JOIN FETCH bp.nominatedByInstructor ni
            JOIN FETCH ni.user
            LEFT JOIN FETCH bp.classSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH bp.privateSession ps
            LEFT JOIN FETCH bp.approvedByAdmin
            WHERE ni.id = :instructorProfileId
            ORDER BY bp.createdAt DESC, bp.id DESC
            """)
    List<BeltPromotion> findByNominatedByInstructorIdWithDetails(
            @Param("instructorProfileId") Long instructorProfileId);

    @Query("""
            SELECT bp FROM BeltPromotion bp
            JOIN FETCH bp.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH bp.currentBeltRank cb
            JOIN FETCH cb.martialArt
            JOIN FETCH bp.targetBeltRank tb
            JOIN FETCH bp.nominatedByInstructor ni
            JOIN FETCH ni.user
            LEFT JOIN FETCH bp.classSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH bp.privateSession ps
            LEFT JOIN FETCH bp.approvedByAdmin
            ORDER BY bp.createdAt DESC, bp.id DESC
            """)
    List<BeltPromotion> findAllWithDetails();

    List<BeltPromotion> findByClassSessionIdAndStatus(Long classSessionId, BeltPromotionStatus status);

    List<BeltPromotion> findByPrivateSessionIdAndStatus(Long privateSessionId, BeltPromotionStatus status);

    @Query("""
            SELECT bp FROM BeltPromotion bp
            JOIN bp.classSession cs
            WHERE bp.studentProfile.id = :studentProfileId
              AND cs.martialClass.id = :martialClassId
              AND bp.status = :status
              AND cs.sessionDate >= :fromDate
            """)
    List<BeltPromotion> findScheduledOnClassFromDate(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialClassId") Long martialClassId,
            @Param("status") BeltPromotionStatus status,
            @Param("fromDate") LocalDate fromDate
    );

    boolean existsByCurrentBeltRankIdOrTargetBeltRankId(Long currentBeltRankId, Long targetBeltRankId);

    long countByStatus(BeltPromotionStatus status);

    @Query("""
            SELECT CASE WHEN COUNT(bp.id) > 0 THEN true ELSE false END
            FROM BeltPromotion bp
            WHERE bp.studentProfile.id = :studentProfileId
              AND bp.targetBeltRank.martialArt.id = :martialArtId
              AND bp.status IN :openStatuses
            """)
    boolean existsOpenPromotionForStudentAndMartialArt(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialArtId") Long martialArtId,
            @Param("openStatuses") Collection<BeltPromotionStatus> openStatuses
    );
}
