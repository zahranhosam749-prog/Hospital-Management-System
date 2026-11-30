package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Integer> {

    List<Shift> findByDepartmentId(Integer departmentId);

    List<Shift> findByShiftDate(LocalDate shiftDate);

    List<Shift> findByDepartmentIdAndShiftDate(
            Integer departmentId,
            LocalDate shiftDate
    );

    List<Shift> findByShiftDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}