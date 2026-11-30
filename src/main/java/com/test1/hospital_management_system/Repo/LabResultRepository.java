
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Integer> {

    List<LabResult> findByLabRequestItemId(Integer labRequestItemId);

    boolean existsByLabRequestItemId(Integer labRequestItemId);
}
