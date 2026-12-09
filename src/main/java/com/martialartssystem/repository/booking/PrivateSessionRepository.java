package com.martialartssystem.repository.booking;

import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.model.booking.PrivateSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PrivateSessionRepository extends JpaRepository<PrivateSession, Long> {

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            LEFT JOIN FETCH ps.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH ps.room
            ORDER BY ps.sessionDate DESC, ps.startTime DESC, ps.id DESC
            """)
    List<PrivateSession> findAllWithDetails();

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            LEFT JOIN FETCH ps.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH ps.room
            WHERE ps.id = :id
            """)
    Optional<PrivateSession> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            LEFT JOIN FETCH ps.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH ps.room
            WHERE ip.id = :instructorProfileId
            ORDER BY ps.sessionDate DESC, ps.startTime DESC, ps.id DESC
            """)
    List<PrivateSession> findByInstructorProfileIdWithDetails(
            @Param("instructorProfileId") Long instructorProfileId);

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            LEFT JOIN FETCH ps.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH ps.room
            WHERE sp.id = :studentProfileId
            ORDER BY ps.sessionDate DESC, ps.startTime DESC, ps.id DESC
            """)
    List<PrivateSession> findByStudentProfileIdWithDetails(
            @Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            LEFT JOIN FETCH ps.room
            WHERE ps.studentProfile.id = :studentProfileId
              AND ps.sessionDate >= :fromDate
              AND ps.status IN :statuses
            ORDER BY ps.sessionDate ASC, ps.startTime ASC
            """)
    List<PrivateSession> findUpcomingByStudentProfileIdWithDetails(
            @Param("studentProfileId") Long studentProfileId,
            @Param("fromDate") LocalDate fromDate,
            @Param("statuses") Collection<PrivateSessionStatus> statuses
    );

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH ps.martialArt
            WHERE ip.id = :instructorProfileId
              AND ps.sessionDate = :sessionDate
              AND ps.status IN :blockingStatuses
              AND ps.startTime < :endTime
              AND :startTime < ps.endTime
              AND (:excludeId IS NULL OR ps.id <> :excludeId)
            """)
    List<PrivateSession> findConflictingInstructorSessions(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("blockingStatuses") Collection<PrivateSessionStatus> blockingStatuses,
            @Param("excludeId") Long excludeId
    );

    @Query("""
            SELECT ps FROM PrivateSession ps
            JOIN FETCH ps.room r
            JOIN FETCH ps.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH ps.martialArt
            WHERE r.id = :roomId
              AND ps.sessionDate = :sessionDate
              AND ps.status IN :blockingStatuses
              AND ps.startTime < :endTime
              AND :startTime < ps.endTime
              AND (:excludeId IS NULL OR ps.id <> :excludeId)
            """)
    List<PrivateSession> findConflictingRoomSessions(
            @Param("roomId") Long roomId,
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("blockingStatuses") Collection<PrivateSessionStatus> blockingStatuses,
            @Param("excludeId") Long excludeId
    );

    @Query("""
            SELECT ps FROM PrivateSession ps
            WHERE ps.studentProfile.id = :studentProfileId
              AND ps.sessionDate = :sessionDate
              AND ps.status IN :blockingStatuses
              AND ps.startTime < :endTime
              AND :startTime < ps.endTime
              AND (:excludeId IS NULL OR ps.id <> :excludeId)
            """)
    List<PrivateSession> findConflictingStudentSessions(
            @Param("studentProfileId") Long studentProfileId,
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("blockingStatuses") Collection<PrivateSessionStatus> blockingStatuses,
            @Param("excludeId") Long excludeId
    );

    List<PrivateSession> findByInstructorProfileIdAndSessionDateAndStatusInOrderByStartTimeAsc(
            Long instructorProfileId,
            LocalDate sessionDate,
            Collection<PrivateSessionStatus> statuses
    );

    long countByEnrollmentIdAndStatusIn(Long enrollmentId, Collection<PrivateSessionStatus> statuses);

    List<PrivateSession> findByEnrollmentIdAndStatusIn(Long enrollmentId, Collection<PrivateSessionStatus> statuses);

    boolean existsByRoomIdAndStatusIn(Long roomId, Collection<PrivateSessionStatus> statuses);

    boolean existsByInstructorProfileIdAndMartialArtIdAndStatusIn(
            Long instructorProfileId,
            Long martialArtId,
            Collection<PrivateSessionStatus> statuses
    );

    @Query("""
            SELECT COUNT(ps.id) FROM PrivateSession ps
            WHERE ps.studentProfile.id = :studentProfileId
              AND ps.martialArt.id = :martialArtId
              AND ps.status = :status
              AND (:sinceDate IS NULL OR ps.sessionDate >= :sinceDate)
            """)
    long countCompletedPrivateSessionsSince(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialArtId") Long martialArtId,
            @Param("status") PrivateSessionStatus status,
            @Param("sinceDate") LocalDate sinceDate
    );

    boolean existsByInstructorProfileIdAndStudentProfileIdAndStatusIn(
            Long instructorProfileId,
            Long studentProfileId,
            Collection<PrivateSessionStatus> statuses
    );

    boolean existsByInstructorProfileIdAndStudentProfileIdAndMartialArtIdAndStatusIn(
            Long instructorProfileId,
            Long studentProfileId,
            Long martialArtId,
            Collection<PrivateSessionStatus> statuses
    );

    @Query("""
            SELECT ps FROM PrivateSession ps
            WHERE ps.status = :awaitingStatus
              AND EXISTS (
                  SELECT 1 FROM Invoice i
                  WHERE i.privateSession = ps
                    AND i.status = :unpaidStatus
                    AND i.dueDate < :now
              )
            """)
    List<PrivateSession> findExpiredAwaitingPaymentSessions(
            @Param("awaitingStatus") PrivateSessionStatus awaitingStatus,
            @Param("unpaidStatus") InvoiceStatus unpaidStatus,
            @Param("now") LocalDateTime now
    );
}
