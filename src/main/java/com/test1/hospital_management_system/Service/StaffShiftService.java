
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.StaffShiftRequestDTO;
import com.test1.hospital_management_system.DTO.StaffShiftResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StaffShiftService {

    private final StaffShiftRepository staffShiftRepository;
    private final ShiftRepository shiftRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;

    public StaffShiftService(
            StaffShiftRepository staffShiftRepository,
            ShiftRepository shiftRepository,
            DoctorRepository doctorRepository,
            NurseRepository nurseRepository
    ) {
        this.staffShiftRepository = staffShiftRepository;
        this.shiftRepository = shiftRepository;
        this.doctorRepository = doctorRepository;
        this.nurseRepository = nurseRepository;
    }

    public StaffShiftResponseDTO createStaffShift(
            StaffShiftRequestDTO dto
    ) {
        Shift shift = shiftRepository.findById(dto.getShiftId())
                .orElseThrow(() ->
                        new RuntimeException("Shift not found"));

        validateStaff(dto.getStaffType(), dto.getStaffId());

        if (staffShiftRepository.existsByShiftIdAndStaffTypeAndStaffId(
                dto.getShiftId(),
                dto.getStaffType(),
                dto.getStaffId()
        )) {
            throw new RuntimeException(
                    "This staff member is already assigned to this shift");
        }

        validateNoOverlap(
                shift,
                dto.getStaffType(),
                dto.getStaffId(),
                null
        );

        StaffShift staffShift = new StaffShift();
        staffShift.setShift(shift);
        staffShift.setStaffType(dto.getStaffType());
        staffShift.setStaffId(dto.getStaffId());
        staffShift.setRoleInShift(dto.getRoleInShift());

        return mapToResponse(
                staffShiftRepository.save(staffShift)
        );
    }

    public StaffShiftResponseDTO updateStaffShift(
            Integer id,
            StaffShiftRequestDTO dto
    ) {
        StaffShift staffShift = staffShiftRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Staff shift not found"));

        Shift shift = shiftRepository.findById(dto.getShiftId())
                .orElseThrow(() ->
                        new RuntimeException("Shift not found"));

        validateStaff(dto.getStaffType(), dto.getStaffId());

        boolean duplicate =
                staffShiftRepository.existsByShiftIdAndStaffTypeAndStaffId(
                        dto.getShiftId(),
                        dto.getStaffType(),
                        dto.getStaffId()
                );

        if (duplicate &&
                !(staffShift.getShift().getId().equals(dto.getShiftId()) &&
                        staffShift.getStaffType() == dto.getStaffType() &&
                        staffShift.getStaffId().equals(dto.getStaffId()))) {

            throw new RuntimeException(
                    "This staff member is already assigned to this shift");
        }

        validateNoOverlap(
                shift,
                dto.getStaffType(),
                dto.getStaffId(),
                id
        );

        staffShift.setShift(shift);
        staffShift.setStaffType(dto.getStaffType());
        staffShift.setStaffId(dto.getStaffId());
        staffShift.setRoleInShift(dto.getRoleInShift());

        return mapToResponse(
                staffShiftRepository.save(staffShift)
        );
    }

    @Transactional(readOnly = true)
    public StaffShiftResponseDTO getStaffShiftById(Integer id) {

        StaffShift staffShift = staffShiftRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Staff shift not found"));

        return mapToResponse(staffShift);
    }

    @Transactional(readOnly = true)
    public List<StaffShiftResponseDTO> getAllStaffShifts() {

        return staffShiftRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffShiftResponseDTO> getStaffShiftsByShift(
            Integer shiftId
    ) {
        if (!shiftRepository.existsById(shiftId)) {
            throw new RuntimeException("Shift not found");
        }

        return staffShiftRepository.findByShiftId(shiftId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffShiftResponseDTO> getStaffShiftsByStaff(
            StaffType staffType,
            Integer staffId
    ) {
        validateStaff(staffType, staffId);

        return staffShiftRepository
                .findByStaffTypeAndStaffId(staffType, staffId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void deleteStaffShift(Integer id) {

        StaffShift staffShift = staffShiftRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Staff shift not found"));

        staffShiftRepository.delete(staffShift);
    }

    private void validateStaff(
            StaffType staffType,
            Integer staffId
    ) {
        if (staffType == null || staffId == null) {
            throw new RuntimeException(
                    "Staff type and staff ID are required");
        }

        switch (staffType) {
            case DOCTOR -> {
                if (!doctorRepository.existsById(staffId)) {
                    throw new RuntimeException("Doctor not found");
                }
            }
            case NURSE -> {
                if (!nurseRepository.existsById(staffId)) {
                    throw new RuntimeException("Nurse not found");
                }
            }
        }
    }

    private void validateNoOverlap(
            Shift newShift,
            StaffType staffType,
            Integer staffId,
            Integer excludedStaffShiftId
    ) {
        List<StaffShift> existingAssignments =
                staffShiftRepository.findByStaffTypeAndStaffId(
                        staffType,
                        staffId
                );

        for (StaffShift assignment : existingAssignments) {

            if (excludedStaffShiftId != null &&
                    assignment.getId().equals(excludedStaffShiftId)) {
                continue;
            }

            Shift existingShift = assignment.getShift();

            if (!existingShift.getShiftDate()
                    .equals(newShift.getShiftDate())) {
                continue;
            }

            boolean overlaps =
                    newShift.getStartTime().isBefore(existingShift.getEndTime()) &&
                            existingShift.getStartTime().isBefore(newShift.getEndTime());

            if (overlaps) {
                throw new RuntimeException(
                        "This staff member already has an overlapping shift");
            }
        }
    }

    private StaffShiftResponseDTO mapToResponse(
            StaffShift staffShift
    ) {
        StaffShiftResponseDTO dto = new StaffShiftResponseDTO();

        dto.setId(staffShift.getId());

        Shift shift = staffShift.getShift();

        dto.setShiftId(shift.getId());
        dto.setShiftName(shift.getName());
        dto.setShiftDate(shift.getShiftDate());
        dto.setStartTime(shift.getStartTime());
        dto.setEndTime(shift.getEndTime());

        dto.setStaffType(staffShift.getStaffType());
        dto.setStaffId(staffShift.getStaffId());
        dto.setRoleInShift(staffShift.getRoleInShift());

        if (staffShift.getStaffType() == StaffType.DOCTOR) {

            Doctor doctor = doctorRepository.findById(
                    staffShift.getStaffId()
            ).orElseThrow(() ->
                    new RuntimeException("Assigned doctor not found"));

            dto.setStaffName(doctor.getName());

        } else {

            Nurse nurse = nurseRepository.findById(
                    staffShift.getStaffId()
            ).orElseThrow(() ->
                    new RuntimeException("Assigned nurse not found"));

            dto.setStaffName(nurse.getName());
        }

        return dto;
    }
}
