
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Prescription;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    boolean existsByIdAndPatientId(Integer prescriptionId, Integer patientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT prescription
            FROM Prescription prescription
            WHERE prescription.id = :id
            """)
    Optional<Prescription> findByIdForUpdate(@Param("id") Integer id);
}
