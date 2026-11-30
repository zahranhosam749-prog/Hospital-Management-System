
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PrescriptionItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, Integer> {

    List<PrescriptionItem> findByPrescriptionId(Integer prescriptionId);

    Optional<PrescriptionItem> findByPrescriptionIdAndId(
            Integer prescriptionId,
            Integer id
    );

    @Query(value = """
        SELECT *
        FROM prescription_items
        WHERE id = :id
        FOR UPDATE
        """, nativeQuery = true)
    Optional<PrescriptionItem> findByIdForUpdate(@Param("id") Integer id);
}
