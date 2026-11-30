
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.MedicalEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalEquipmentRepository extends JpaRepository<MedicalEquipment, Integer> {

    boolean existsByEquipmentCode(String equipmentCode);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsByEquipmentCodeAndIdNot(String equipmentCode, Integer id);

    boolean existsBySerialNumberAndIdNot(String serialNumber, Integer id);
}
