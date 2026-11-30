
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {

    boolean existsByUserId(Integer userId);

    boolean existsByUserIdAndIdNot(Integer userId, Integer id);
}
