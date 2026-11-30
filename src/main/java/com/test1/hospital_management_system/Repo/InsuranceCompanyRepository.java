
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.InsuranceCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InsuranceCompanyRepository
        extends JpaRepository<InsuranceCompany, Integer> {

    Optional<InsuranceCompany> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
