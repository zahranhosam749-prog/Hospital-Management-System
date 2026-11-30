
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NurseRepository extends JpaRepository<Nurse, Integer> {

    // Check duplicate email
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Integer id);

    // Check duplicate license number
    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Integer id);

    // Check user assignment
    boolean existsByUserId(Integer userId);

    boolean existsByUserIdAndIdNot(Integer userId, Integer id);
}
