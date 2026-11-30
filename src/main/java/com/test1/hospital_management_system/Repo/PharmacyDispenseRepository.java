
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PharmacyDispense;
import com.test1.hospital_management_system.Model.PharmacyDispenseStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PharmacyDispenseRepository
        extends JpaRepository<PharmacyDispense, Integer> {

    List<PharmacyDispense> findByPatientId(Integer patientId);

    List<PharmacyDispense> findByWarehouseId(Integer warehouseId);

    List<PharmacyDispense> findByDispensedById(Integer userId);

    List<PharmacyDispense> findByStatus(PharmacyDispenseStatus status);

    List<PharmacyDispense> findByPrescriptionId(Integer prescriptionId);

    @Query(value = """
        SELECT *
        FROM pharmacy_dispenses
        WHERE id = :id
        FOR UPDATE
        """, nativeQuery = true)
    Optional<PharmacyDispense> findByIdForUpdate(@Param("id") Integer id);
}
