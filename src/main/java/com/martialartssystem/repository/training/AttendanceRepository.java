package com.martialartssystem.repository.training;

import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.model.training.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.studentProfile sp
            JOIN FETCH sp.user
            JOIN FETCH a.markedByUser
            WHERE a.classSession.id = :classSessionId
            ORDER BY sp.user.fullName ASC
            """)
    List<Attendance> findByClassSessionIdWithStudent(@Param("classSessionId") Long classSessionId);

    Optional<Attendance> findByClassSessionIdAndStudentProfileId(Long classSessionId, Long studentProfileId);

    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.classSession cs
            JOIN FETCH cs.martialClass mc
            JOIN FETCH mc.martialArt
            JOIN FETCH cs.instructorProfile csIp
            JOIN FETCH csIp.user
            JOIN FETCH mc.instructorProfile mcIp
            JOIN FETCH mcIp.user
            WHERE a.studentProfile.id = :studentProfileId
            ORDER BY cs.sessionDate DESC, cs.startTime DESC
            """)
    List<Attendance> findByStudentProfileIdWithSession(@Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT COUNT(a.id) FROM Attendance a
            JOIN a.classSession cs
            JOIN cs.martialClass mc
            WHERE a.studentProfile.id = :studentProfileId
              AND mc.martialArt.id = :martialArtId
              AND a.status IN :statuses
              AND (:sinceDate IS NULL OR cs.sessionDate >= :sinceDate)
            """)
    long countAttendedSessionsSince(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialArtId") Long martialArtId,
            @Param("statuses") Collection<AttendanceStatus> statuses,
            @Param("sinceDate") LocalDate sinceDate
    );

    @Query("""
            SELECT COUNT(a.id) FROM Attendance a
            JOIN a.classSession cs
            WHERE a.studentProfile.id = :studentProfileId
              AND cs.martialClass.id = :martialClassId
              AND a.status IN :statuses
            """)
    long countAttendedSessionsForClass(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialClassId") Long martialClassId,
            @Param("statuses") Collection<AttendanceStatus> statuses
    );

    @Query("""
            SELECT COUNT(a.id) FROM Attendance a
            JOIN a.classSession cs
            WHERE a.studentProfile.id = :studentProfileId
              AND cs.martialClass.id IN :martialClassIds
              AND (:sinceDate IS NULL OR cs.sessionDate >= :sinceDate)
            """)
    long countAnyAttendanceForClassesSince(
            @Param("studentProfileId") Long studentProfileId,
            @Param("martialClassIds") Collection<Long> martialClassIds,
            @Param("sinceDate") LocalDate sinceDate
    );
}
