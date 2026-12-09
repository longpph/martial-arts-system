package com.martialartssystem.repository.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.model.training.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {

    @Query("""
            SELECT cs FROM ClassSchedule cs
            LEFT JOIN FETCH cs.room
            WHERE cs.martialClass.id = :martialClassId
            ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
            """)
    List<ClassSchedule> findByMartialClassIdWithRoom(@Param("martialClassId") Long martialClassId);

    @Query("""
            SELECT cs FROM ClassSchedule cs
            LEFT JOIN FETCH cs.room
            WHERE cs.martialClass.id IN :martialClassIds
            ORDER BY cs.martialClass.id ASC, cs.dayOfWeek ASC, cs.startTime ASC
            """)
    List<ClassSchedule> findByMartialClassIdInWithRoom(@Param("martialClassIds") Collection<Long> martialClassIds);

    @Query("""
            SELECT cs FROM ClassSchedule cs
            JOIN FETCH cs.martialClass mc
            JOIN FETCH mc.room
            JOIN FETCH mc.instructorProfile ip
            JOIN FETCH ip.user
            LEFT JOIN FETCH cs.room
            WHERE mc.status IN :statuses
            """)
    List<ClassSchedule> findByMartialClassStatusInWithDetails(@Param("statuses") Collection<MartialClassStatus> statuses);

    Optional<ClassSchedule> findByIdAndMartialClassId(Long id, Long martialClassId);
}
