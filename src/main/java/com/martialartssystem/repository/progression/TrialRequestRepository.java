package com.martialartssystem.repository.progression;

import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.model.progression.TrialRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrialRequestRepository extends JpaRepository<TrialRequest, Long> {

    @Query("""
            SELECT tr FROM TrialRequest tr
            JOIN FETCH tr.martialArt
            LEFT JOIN FETCH tr.scheduledSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH tr.assignedStaff sp
            LEFT JOIN FETCH sp.user
            ORDER BY tr.createdAt DESC, tr.id DESC
            """)
    List<TrialRequest> findAllWithDetails();

    @Query("""
            SELECT tr FROM TrialRequest tr
            JOIN FETCH tr.martialArt
            LEFT JOIN FETCH tr.scheduledSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH tr.assignedStaff sp
            LEFT JOIN FETCH sp.user
            WHERE tr.status = :status
            ORDER BY tr.createdAt DESC, tr.id DESC
            """)
    List<TrialRequest> findByStatusWithDetails(@Param("status") TrialRequestStatus status);

    @Query("""
            SELECT tr FROM TrialRequest tr
            JOIN FETCH tr.martialArt
            LEFT JOIN FETCH tr.scheduledSession cs
            LEFT JOIN FETCH cs.martialClass
            LEFT JOIN FETCH tr.assignedStaff sp
            LEFT JOIN FETCH sp.user
            WHERE tr.id = :id
            """)
    Optional<TrialRequest> findByIdWithDetails(@Param("id") Long id);

    List<TrialRequest> findByScheduledSessionIdAndStatus(Long scheduledSessionId, TrialRequestStatus status);
}
