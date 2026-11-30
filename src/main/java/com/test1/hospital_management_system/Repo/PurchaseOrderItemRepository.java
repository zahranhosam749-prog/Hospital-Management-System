package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PurchaseOrderItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderItemRepository
        extends JpaRepository<PurchaseOrderItem, Integer> {

    List<PurchaseOrderItem> findByPurchaseOrderId(Integer purchaseOrderId);

    List<PurchaseOrderItem> findByMedicineId(Integer medicineId);

    boolean existsByPurchaseOrderIdAndMedicineId(
            Integer purchaseOrderId,
            Integer medicineId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT item FROM PurchaseOrderItem item WHERE item.id = :id")
    Optional<PurchaseOrderItem> findByIdForUpdate(@Param("id") Integer id);
}