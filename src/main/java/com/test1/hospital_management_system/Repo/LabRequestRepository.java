
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.LabRequest;
import com.test1.hospital_management_system.Model.LabRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabRequestRepository extends JpaRepository<LabRequest, Integer> {

    List<LabRequest> findByPatientId(Integer patientId);

    List<LabRequest> findByDoctorId(Integer doctorId);

    List<LabRequest> findByStatus(LabRequestStatus status);

}
