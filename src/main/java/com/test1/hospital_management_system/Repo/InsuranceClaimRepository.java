
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.InsuranceClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Integer> {

    boolean existsByClaimNumber(String claimNumber);

    boolean existsByClaimNumberAndIdNot(String claimNumber, Integer id);
}
