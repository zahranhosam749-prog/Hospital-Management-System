
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.MedicineBatch;
import com.test1.hospital_management_system.Model.MedicineBatchStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineBatchRepository
        extends JpaRepository<MedicineBatch, Integer> {

    List<MedicineBatch> findByWarehouseId(Integer warehouseId);

    List<MedicineBatch> findByMedicineId(Integer medicineId);

    List<MedicineBatch> findByStatus(MedicineBatchStatus status);

    List<MedicineBatch> findByMedicineIdAndWarehouseId(
            Integer medicineId,
            Integer warehouseId
    );

    Optional<MedicineBatch> findByWarehouseIdAndMedicineIdAndBatchNumber(
            Integer warehouseId,
            Integer medicineId,
            String batchNumber
    );

    // GET BATCH WITH WRITE LOCK
    @Query(value = """
            SELECT *
            FROM medicine_batches
            WHERE warehouse_id = :warehouseId
              AND medicine_id = :medicineId
              AND batch_number = :batchNumber
            FOR UPDATE
            """, nativeQuery = true)
    Optional<MedicineBatch> findByWarehouseIdAndMedicineIdAndBatchNumberForUpdate(
            @Param("warehouseId") Integer warehouseId,
            @Param("medicineId") Integer medicineId,
            @Param("batchNumber") String batchNumber
    );

    // GET AVAILABLE BATCHES USING FEFO
    @Query("""
            SELECT batch
            FROM MedicineBatch batch
            WHERE batch.warehouse.id = :warehouseId
              AND batch.medicine.id = :medicineId
              AND batch.status = :status
              AND batch.expiryDate >= :today
              AND batch.quantity > batch.reservedQuantity
            ORDER BY batch.expiryDate ASC, batch.id ASC
            """)
    List<MedicineBatch> findAvailableBatchesByFEFO(
            @Param("warehouseId") Integer warehouseId,
            @Param("medicineId") Integer medicineId,
            @Param("status") MedicineBatchStatus status,
            @Param("today") LocalDate today
    );
}
