package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.StaffShift;
import com.test1.hospital_management_system.Model.StaffType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffShiftRepository
        extends JpaRepository<StaffShift, Integer> {

    List<StaffShift> findByShiftId(Integer shiftId);

    List<StaffShift> findByStaffTypeAndStaffId(
            StaffType staffType,
            Integer staffId
    );

    boolean existsByShiftIdAndStaffTypeAndStaffId(
            Integer shiftId,
            StaffType staffType,
            Integer staffId
    );
}