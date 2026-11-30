
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PaymentReceipt;
import com.test1.hospital_management_system.Model.PaymentReceiptStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, Integer> {

    boolean existsByReceiptNumber(String receiptNumber);

    boolean existsByPaymentId(Integer paymentId);

    Optional<PaymentReceipt> findByPaymentId(Integer paymentId);

    List<PaymentReceipt> findByReceiptStatus(PaymentReceiptStatus receiptStatus);

    List<PaymentReceipt> findByIssuedById(Integer issuedById);
}
