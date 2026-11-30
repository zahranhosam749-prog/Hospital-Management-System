
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.StockMovement;
import com.test1.hospital_management_system.Model.StockMovementType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository
        extends JpaRepository<StockMovement, Integer> {

    List<StockMovement> findByWarehouseId(Integer warehouseId);

    List<StockMovement> findByMedicineId(Integer medicineId);

    List<StockMovement> findByMovementType(
            StockMovementType movementType
    );

    List<StockMovement> findByWarehouseIdAndMedicineId(
            Integer warehouseId,
            Integer medicineId
    );

    List<StockMovement> findByReferenceTypeAndReferenceId(
            String referenceType,
            Integer referenceId
    );
}
