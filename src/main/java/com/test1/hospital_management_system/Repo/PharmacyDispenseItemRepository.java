
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PharmacyDispenseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacyDispenseItemRepository
        extends JpaRepository<PharmacyDispenseItem, Integer> {

    List<PharmacyDispenseItem> findByPharmacyDispenseId(Integer pharmacyDispenseId);

    List<PharmacyDispenseItem> findByPrescriptionItemId(Integer prescriptionItemId);

    List<PharmacyDispenseItem> findByMedicineBatchId(Integer medicineBatchId);

    Optional<PharmacyDispenseItem> findByIdempotencyKey(String idempotencyKey);

    List<PharmacyDispenseItem> findByIdempotencyKeyStartingWith(String prefix);

    boolean existsByIdempotencyKey(String idempotencyKey);

    @Query("""
            SELECT COALESCE(SUM(item.quantity), 0)
            FROM PharmacyDispenseItem item
            WHERE item.prescriptionItem.id = :prescriptionItemId
            """)
    Long getTotalDispensedQuantity(
            @Param("prescriptionItemId") Integer prescriptionItemId
    );
}
