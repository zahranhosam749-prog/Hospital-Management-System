
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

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
