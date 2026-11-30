
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PatientInsurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientInsuranceRepository extends JpaRepository<PatientInsurance, Integer> {

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByMemberNumber(String memberNumber);

    boolean existsByPolicyNumberAndIdNot(String policyNumber, Integer id);

    boolean existsByMemberNumberAndIdNot(String memberNumber, Integer id);
}
