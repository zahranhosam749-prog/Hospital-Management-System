
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.StockTransferItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockTransferItemRepository
        extends JpaRepository<StockTransferItem, Integer> {

    List<StockTransferItem> findByStockTransferId(Integer stockTransferId);

    List<StockTransferItem> findByMedicineId(Integer medicineId);

    boolean existsByStockTransferIdAndMedicineId(
            Integer stockTransferId,
            Integer medicineId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT item FROM StockTransferItem item WHERE item.id = :id")
    Optional<StockTransferItem> findByIdForUpdate(@Param("id") Integer id);
}
