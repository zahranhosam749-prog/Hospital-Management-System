
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.StockTransferReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockTransferReceiptRepository
        extends JpaRepository<StockTransferReceipt, Integer> {

    Optional<StockTransferReceipt> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<StockTransferReceipt> findByStockTransferItemIdOrderByReceivedAtDesc(
            Integer stockTransferItemId
    );
}
