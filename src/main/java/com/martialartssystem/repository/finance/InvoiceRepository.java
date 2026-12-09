package com.martialartssystem.repository.finance;

import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.model.finance.Invoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsByInvoiceCode(String invoiceCode);

    Optional<Invoice> findByInvoiceCode(String invoiceCode);

    Optional<Invoice> findByEnrollmentId(Long enrollmentId);

    List<Invoice> findByEnrollmentIdIn(Collection<Long> enrollmentIds);

    Optional<Invoice> findByPrivateSessionId(Long privateSessionId);

    List<Invoice> findByPrivateSessionIdIn(Collection<Long> privateSessionIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Invoice i WHERE i.id = :id")
    Optional<Invoice> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT i FROM Invoice i
            JOIN FETCH i.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH i.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH e.martialClass
            LEFT JOIN FETCH i.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            LEFT JOIN FETCH i.issuedByUser
            WHERE i.id = :id
            """)
    Optional<Invoice> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT i FROM Invoice i
            JOIN FETCH i.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH i.enrollment e
            LEFT JOIN FETCH e.tuitionPackage
            LEFT JOIN FETCH e.martialClass
            LEFT JOIN FETCH i.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            WHERE sp.id = :studentProfileId
            ORDER BY i.createdAt DESC, i.id DESC
            """)
    List<Invoice> findByStudentProfileIdWithDetails(@Param("studentProfileId") Long studentProfileId);

    @Query("""
            SELECT i FROM Invoice i
            JOIN FETCH i.studentProfile sp
            JOIN FETCH sp.user
            LEFT JOIN FETCH i.enrollment e
            LEFT JOIN FETCH e.tuitionPackage tp
            LEFT JOIN FETCH tp.martialArt
            LEFT JOIN FETCH e.martialClass mc
            LEFT JOIN FETCH mc.martialArt
            LEFT JOIN FETCH i.privateSession ps
            LEFT JOIN FETCH ps.instructorProfile psIp
            LEFT JOIN FETCH psIp.user
            LEFT JOIN FETCH ps.martialArt
            ORDER BY i.createdAt DESC, i.id DESC
            """)
    List<Invoice> findAllWithDetails();

    boolean existsByStudentProfileIdAndStatusAndDueDateBefore(
            Long studentProfileId,
            InvoiceStatus status,
            LocalDateTime now
    );
}
