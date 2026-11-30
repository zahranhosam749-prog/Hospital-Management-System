
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Payment;
import com.test1.hospital_management_system.Model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    boolean existsByReferenceNumber(String referenceNumber);

    boolean existsByReferenceNumberAndIdNot(String referenceNumber, Integer id);

    boolean existsByReceiptNumber(String receiptNumber);

    boolean existsByReceiptNumberAndIdNot(String receiptNumber, Integer id);

    List<Payment> findByInvoiceId(Integer invoiceId);

    List<Payment> findByCashierId(Integer cashierId);

    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);

    @Query(value = "SELECT * FROM payments WHERE id = :id FOR UPDATE",
            nativeQuery = true)
    Optional<Payment> findByIdForUpdate(@Param("id") Integer id);

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.invoice.id = :invoiceId
        AND p.paymentStatus = :status
        """)
    BigDecimal sumPaymentsByInvoiceIdAndStatus(
            @Param("invoiceId") Integer invoiceId,
            @Param("status") PaymentStatus status
    );
}
