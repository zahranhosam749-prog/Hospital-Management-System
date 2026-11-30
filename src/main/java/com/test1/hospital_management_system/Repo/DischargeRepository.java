
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Discharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DischargeRepository extends JpaRepository<Discharge, Integer> {

    boolean existsByAdmissionId(Integer admissionId);

}
