
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.ShiftRequestDTO;
import com.test1.hospital_management_system.DTO.ShiftResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.Shift;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.ShiftRepository;
import com.test1.hospital_management_system.Repo.StaffShiftRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final DepartmentRepository departmentRepository;
    private final StaffShiftRepository staffShiftRepository;

    public ShiftResponseDTO createShift(ShiftRequestDTO dto) {

        validateShiftTimes(dto);

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Department not found"));

        Shift shift = new Shift();

        shift.setName(dto.getName());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setShiftDate(dto.getShiftDate());
        shift.setDepartment(department);

        return mapToResponse(shiftRepository.save(shift));
    }

    public ShiftResponseDTO updateShift(Integer id, ShiftRequestDTO dto) {

        validateShiftTimes(dto);

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Shift not found"));

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Department not found"));

        shift.setName(dto.getName());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setShiftDate(dto.getShiftDate());
        shift.setDepartment(department);

        return mapToResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public ShiftResponseDTO getShiftById(Integer id) {

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Shift not found"));

        return mapToResponse(shift);
    }

    @Transactional(readOnly = true)
    public List<ShiftResponseDTO> getAllShifts() {

        return shiftRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShiftResponseDTO> getShiftsByDepartment(Integer departmentId) {

        if (!departmentRepository.existsById(departmentId)) {
            throw new EntityNotFoundException("Department not found");
        }

        return shiftRepository.findByDepartmentId(departmentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShiftResponseDTO> getShiftsByDate(LocalDate date) {

        return shiftRepository.findByShiftDate(date)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShiftResponseDTO> getShiftsByDateRange(
            LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        return shiftRepository.findByShiftDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void deleteShift(Integer id) {

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Shift not found"));

        if (!staffShiftRepository.findByShiftId(id).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete shift because staff members are assigned to it");
        }

        shiftRepository.delete(shift);
    }

    private void validateShiftTimes(ShiftRequestDTO dto) {

        if (dto.getStartTime() == null || dto.getEndTime() == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required");
        }

        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new IllegalArgumentException(
                    "Start time must be before end time");
        }
    }

    private ShiftResponseDTO mapToResponse(Shift shift) {

        ShiftResponseDTO dto = new ShiftResponseDTO();

        dto.setId(shift.getId());
        dto.setName(shift.getName());
        dto.setStartTime(shift.getStartTime());
        dto.setEndTime(shift.getEndTime());
        dto.setShiftDate(shift.getShiftDate());

        dto.setDepartmentId(shift.getDepartment().getId());
        dto.setDepartmentName(shift.getDepartment().getName());

        return dto;
    }
}
