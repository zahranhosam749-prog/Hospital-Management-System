
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.StaffShiftRequestDTO;
import com.test1.hospital_management_system.DTO.StaffShiftResponseDTO;
import com.test1.hospital_management_system.Model.StaffType;
import com.test1.hospital_management_system.Service.StaffShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff-shifts")
@RequiredArgsConstructor
public class StaffShiftController {

    private final StaffShiftService staffShiftService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffShiftResponseDTO> createStaffShift(
            @Valid @RequestBody StaffShiftRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffShiftService.createStaffShift(dto));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffShiftResponseDTO> updateStaffShift(
            @PathVariable Integer id,
            @Valid @RequestBody StaffShiftRequestDTO dto) {

        return ResponseEntity.ok(
                staffShiftService.updateStaffShift(id, dto)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<StaffShiftResponseDTO> getStaffShiftById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                staffShiftService.getStaffShiftById(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<StaffShiftResponseDTO>> getAllStaffShifts() {

        return ResponseEntity.ok(
                staffShiftService.getAllStaffShifts()
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/shift/{shiftId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<StaffShiftResponseDTO>> getStaffShiftsByShift(
            @PathVariable Integer shiftId) {

        return ResponseEntity.ok(
                staffShiftService.getStaffShiftsByShift(shiftId)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/staff/{staffType}/{staffId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<StaffShiftResponseDTO>> getStaffShiftsByStaff(
            @PathVariable StaffType staffType,
            @PathVariable Integer staffId) {

        return ResponseEntity.ok(
                staffShiftService.getStaffShiftsByStaff(staffType, staffId)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStaffShift(
            @PathVariable Integer id) {

        staffShiftService.deleteStaffShift(id);

        return ResponseEntity.noContent().build();
    }
}
