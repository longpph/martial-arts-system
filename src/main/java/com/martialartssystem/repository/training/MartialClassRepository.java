package com.martialartssystem.repository.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.model.training.MartialClass;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MartialClassRepository extends JpaRepository<MartialClass, Long> {

    boolean existsByClassCodeIgnoreCase(String classCode);

    boolean existsByClassCodeIgnoreCaseAndIdNot(String classCode, Long id);

    Optional<MartialClass> findByClassCodeIgnoreCase(String classCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT mc FROM MartialClass mc WHERE mc.id = :id")
    Optional<MartialClass> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT mc FROM MartialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH mc.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH mc.room
            LEFT JOIN FETCH mc.minBeltRank
            LEFT JOIN FETCH mc.maxBeltRank
            WHERE mc.id = :id
            """)
    Optional<MartialClass> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT mc FROM MartialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH mc.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH mc.room
            LEFT JOIN FETCH mc.minBeltRank
            LEFT JOIN FETCH mc.maxBeltRank
            ORDER BY mc.createdAt DESC, mc.id DESC
            """)
    List<MartialClass> findAllWithDetails();

    @Query("""
            SELECT mc FROM MartialClass mc
            JOIN FETCH mc.martialArt ma
            JOIN FETCH mc.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH mc.room
            LEFT JOIN FETCH mc.minBeltRank
            LEFT JOIN FETCH mc.maxBeltRank
            WHERE mc.status IN :statuses
              AND ma.active = true
            ORDER BY ma.name ASC, mc.startDate ASC, mc.name ASC
            """)
    List<MartialClass> findByStatusesWithDetails(@Param("statuses") Collection<MartialClassStatus> statuses);

    @Query("""
            SELECT mc FROM MartialClass mc
            JOIN FETCH mc.martialArt ma
            JOIN FETCH mc.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH mc.room
            LEFT JOIN FETCH mc.minBeltRank
            LEFT JOIN FETCH mc.maxBeltRank
            WHERE ma.id = :martialArtId
              AND mc.status IN :statuses
              AND ma.active = true
            ORDER BY mc.startDate ASC, mc.name ASC
            """)
    List<MartialClass> findByMartialArtIdAndStatusesWithDetails(
            @Param("martialArtId") Long martialArtId,
            @Param("statuses") Collection<MartialClassStatus> statuses
    );
    @Query("""
            SELECT mc FROM MartialClass mc
            JOIN FETCH mc.martialArt ma
            WHERE mc.instructorProfile.id = :instructorProfileId
            ORDER BY mc.name ASC
            """)
    List<MartialClass> findByInstructorProfileIdWithMartialArt(@Param("instructorProfileId") Long instructorProfileId);

    boolean existsByRoomIdAndStatusIn(Long roomId, Collection<MartialClassStatus> statuses);

    boolean existsByRoomIdAndStatusInAndMaxStudentsGreaterThan(
            Long roomId,
            Collection<MartialClassStatus> statuses,
            int maxCapacity
    );

    boolean existsByMinBeltRankIdOrMaxBeltRankId(Long minBeltRankId, Long maxBeltRankId);

    boolean existsByInstructorProfileIdAndMartialArtIdAndStatusIn(
            Long instructorProfileId,
            Long martialArtId,
            Collection<MartialClassStatus> statuses
    );
}
