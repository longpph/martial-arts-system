package com.martialartssystem.repository.training;

import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.model.training.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.martialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.id = :id
            """)
    Optional<ClassSession> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.martialClass.id = :martialClassId
            ORDER BY s.sessionDate ASC, s.startTime ASC
            """)
    List<ClassSession> findByMartialClassIdWithDetails(@Param("martialClassId") Long martialClassId);

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.martialClass.id = :martialClassId
              AND s.sessionDate >= :fromDate
              AND s.status = :status
            ORDER BY s.sessionDate ASC, s.startTime ASC
            """)
    List<ClassSession> findUpcomingByMartialClassId(
            @Param("martialClassId") Long martialClassId,
            @Param("fromDate") LocalDate fromDate,
            @Param("status") ClassSessionStatus status
    );

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.martialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.sessionDate >= :fromDate
            ORDER BY s.sessionDate ASC, s.startTime ASC
            """)
    List<ClassSession> findAllFromDateWithDetails(@Param("fromDate") LocalDate fromDate);

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.martialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE ip.id = :instructorProfileId
              AND s.sessionDate >= :fromDate
            ORDER BY s.sessionDate ASC, s.startTime ASC
            """)
    List<ClassSession> findByInstructorProfileIdFromDateWithDetails(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("fromDate") LocalDate fromDate
    );

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.martialClass mc
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.instructorProfile.id = :instructorProfileId
              AND s.sessionDate = :sessionDate
              AND s.status = :status
              AND s.startTime < :endTime
              AND s.endTime > :startTime
              AND (:excludeSessionId IS NULL OR s.id <> :excludeSessionId)
            ORDER BY s.startTime ASC
            """)
    List<ClassSession> findConflictingInstructorSessions(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("status") ClassSessionStatus status,
            @Param("excludeSessionId") Long excludeSessionId
    );

    @Query("""
            SELECT s FROM ClassSession s
            JOIN FETCH s.martialClass mc
            JOIN FETCH s.instructorProfile ip
            JOIN FETCH ip.user
            JOIN FETCH s.room
            WHERE s.room.id = :roomId
              AND s.sessionDate = :sessionDate
              AND s.status = :status
              AND s.startTime < :endTime
              AND s.endTime > :startTime
              AND (:excludeSessionId IS NULL OR s.id <> :excludeSessionId)
            ORDER BY s.startTime ASC
            """)
    List<ClassSession> findConflictingRoomSessions(
            @Param("roomId") Long roomId,
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("status") ClassSessionStatus status,
            @Param("excludeSessionId") Long excludeSessionId
    );

    List<ClassSession> findByInstructorProfileIdAndSessionDateAndStatusOrderByStartTimeAsc(
            Long instructorProfileId,
            LocalDate sessionDate,
            ClassSessionStatus status
    );

    boolean existsByMartialClassIdAndSessionDateAndStartTimeAndEndTimeAndStatusNot(
            Long martialClassId,
            LocalDate sessionDate,
            LocalTime startTime,
            LocalTime endTime,
            ClassSessionStatus excludedStatus
    );

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
            FROM ClassSession s
            JOIN Enrollment e ON e.martialClass.id = s.martialClass.id
            WHERE s.instructorProfile.id = :instructorProfileId
              AND e.studentProfile.id = :studentProfileId
              AND e.status IN :enrollmentStatuses
              AND s.status <> :excludedSessionStatus
            """)
    boolean existsManagedStudentViaSession(
            @Param("instructorProfileId") Long instructorProfileId,
            @Param("studentProfileId") Long studentProfileId,
            @Param("enrollmentStatuses") Collection<EnrollmentStatus> enrollmentStatuses,
            @Param("excludedSessionStatus") ClassSessionStatus excludedSessionStatus
    );

    boolean existsByRoomIdAndStatus(Long roomId, ClassSessionStatus status);
}
