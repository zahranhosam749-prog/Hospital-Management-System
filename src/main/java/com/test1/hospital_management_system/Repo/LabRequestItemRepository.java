
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.LabRequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabRequestItemRepository
        extends JpaRepository<LabRequestItem, Integer> {

    List<LabRequestItem> findByLabRequestId(Integer labRequestId);

    List<LabRequestItem> findByLabTestId(Integer labTestId);

    boolean existsByLabRequestIdAndLabTestId(
            Integer labRequestId,
            Integer labTestId
    );
}
