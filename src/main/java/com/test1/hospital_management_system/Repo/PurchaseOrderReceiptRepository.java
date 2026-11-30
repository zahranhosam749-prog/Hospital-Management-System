package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PurchaseOrderReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderReceiptRepository
        extends JpaRepository<PurchaseOrderReceipt, Integer> {

    Optional<PurchaseOrderReceipt> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<PurchaseOrderReceipt> findByPurchaseOrderItemIdOrderByReceivedAtDesc(
            Integer purchaseOrderItemId
    );
}