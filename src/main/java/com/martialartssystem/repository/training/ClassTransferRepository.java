package com.martialartssystem.repository.training;

import com.martialartssystem.model.training.ClassTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClassTransferRepository extends JpaRepository<ClassTransfer, Long> {

    @Query("""
            SELECT ct FROM ClassTransfer ct
            JOIN FETCH ct.fromClass
            JOIN FETCH ct.toClass
            JOIN FETCH ct.transferredByUser
            WHERE ct.enrollment.id = :enrollmentId
            ORDER BY ct.transferredAt DESC
            """)
    List<ClassTransfer> findByEnrollmentIdWithDetails(@Param("enrollmentId") Long enrollmentId);

    @Query("""
            SELECT ct FROM ClassTransfer ct
            JOIN FETCH ct.enrollment e
            JOIN FETCH ct.fromClass
            JOIN FETCH ct.toClass
            JOIN FETCH ct.transferredByUser
            WHERE e.studentProfile.id = :studentProfileId
            ORDER BY ct.transferredAt DESC
            """)
    List<ClassTransfer> findByStudentProfileIdWithDetails(@Param("studentProfileId") Long studentProfileId);
}
