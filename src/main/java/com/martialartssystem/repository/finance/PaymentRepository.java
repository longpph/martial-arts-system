package com.martialartssystem.repository.finance;

import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.model.finance.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            SELECT p FROM Payment p
            LEFT JOIN FETCH p.receivedByUser
            WHERE p.invoice.id = :invoiceId
            ORDER BY p.createdAt DESC, p.id DESC
            """)
    List<Payment> findByInvoiceIdWithReceiver(@Param("invoiceId") Long invoiceId);

    Optional<Payment> findByTransactionRef(String transactionRef);

    boolean existsByInvoiceIdAndStatus(Long invoiceId, PaymentStatus status);

    List<Payment> findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(Long invoiceId, PaymentStatus status);
}
