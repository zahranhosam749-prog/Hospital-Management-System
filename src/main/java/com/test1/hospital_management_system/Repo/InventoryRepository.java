
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    boolean existsByWarehouseIdAndMedicineId(Integer warehouseId, Integer medicineId);

    boolean existsByWarehouseIdAndMedicineIdAndIdNot(
            Integer warehouseId,
            Integer medicineId,
            Integer id
    );

    List<Inventory> findByWarehouseId(Integer warehouseId);

    List<Inventory> findByMedicineId(Integer medicineId);

    Optional<Inventory> findByWarehouseIdAndMedicineId(
            Integer warehouseId,
            Integer medicineId
    );
}
