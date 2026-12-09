package com.martialartssystem.repository.finance;

import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.model.finance.RefundRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RefundRequestRepository extends JpaRepository<RefundRequest, Long> {

    boolean existsByRequestCode(String requestCode);

    boolean existsByInvoiceIdAndStatusIn(Long invoiceId, Collection<RefundRequestStatus> statuses);

    long countByStatus(RefundRequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT rr FROM RefundRequest rr WHERE rr.id = :id")
    Optional<RefundRequest> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT rr FROM RefundRequest rr
            JOIN FETCH rr.invoice inv
            JOIN FETCH inv.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH inv.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH e.martialClass
            LEFT JOIN FETCH inv.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            JOIN FETCH rr.requestedByUser
            LEFT JOIN FETCH rr.reviewedByUser
            WHERE rr.id = :id
            """)
    Optional<RefundRequest> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT rr FROM RefundRequest rr
            JOIN FETCH rr.invoice inv
            JOIN FETCH inv.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH inv.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH e.martialClass
            LEFT JOIN FETCH inv.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            JOIN FETCH rr.requestedByUser
            LEFT JOIN FETCH rr.reviewedByUser
            WHERE inv.id = :invoiceId
            ORDER BY rr.createdAt DESC, rr.id DESC
            """)
    List<RefundRequest> findByInvoiceIdWithDetails(@Param("invoiceId") Long invoiceId);

    @Query("""
            SELECT rr FROM RefundRequest rr
            JOIN FETCH rr.invoice inv
            JOIN FETCH inv.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH inv.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH e.martialClass
            LEFT JOIN FETCH inv.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            JOIN FETCH rr.requestedByUser
            LEFT JOIN FETCH rr.reviewedByUser
            ORDER BY CASE WHEN rr.status = com.martialartssystem.enums.RefundRequestStatus.PENDING THEN 0 ELSE 1 END,
                     rr.createdAt DESC,
                     rr.id DESC
            """)
    List<RefundRequest> findAllWithDetails();

    List<RefundRequest> findByInvoiceIdAndStatus(Long invoiceId, RefundRequestStatus status);
}
