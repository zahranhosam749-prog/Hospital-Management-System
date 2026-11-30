
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PaymentRefund;
import com.test1.hospital_management_system.Model.RefundStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRefundRepository
        extends JpaRepository<PaymentRefund, Integer> {

    boolean existsByRefundReference(String refundReference);

    boolean existsByRefundReferenceAndIdNot(
            String refundReference, Integer id);

    List<PaymentRefund> findByPaymentId(Integer paymentId);

    List<PaymentRefund> findByRefundStatus(RefundStatus refundStatus);

    List<PaymentRefund> findByProcessedById(Integer processedById);

    @Query("""
       SELECT COALESCE(SUM(r.amount), 0)
       FROM PaymentRefund r
       WHERE r.payment.id = :paymentId
       AND r.refundStatus = :status
       """)
    BigDecimal sumRefundsByPaymentIdAndStatus(
            @Param("paymentId") Integer paymentId,
            @Param("status") RefundStatus status
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRefund r WHERE r.id = :id")
    Optional<PaymentRefund> findByIdForUpdate(
            @Param("id") Integer id
    );
}
