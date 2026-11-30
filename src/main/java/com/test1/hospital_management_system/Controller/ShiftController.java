
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.ShiftRequestDTO;
import com.test1.hospital_management_system.DTO.ShiftResponseDTO;
import com.test1.hospital_management_system.Service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShiftResponseDTO> createShift(
            @Valid @RequestBody ShiftRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shiftService.createShift(dto));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShiftResponseDTO> updateShift(
            @PathVariable Integer id,
            @Valid @RequestBody ShiftRequestDTO dto) {

        return ResponseEntity.ok(shiftService.updateShift(id, dto));
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<ShiftResponseDTO> getShiftById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(shiftService.getShiftById(id));
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<ShiftResponseDTO>> getAllShifts() {

        return ResponseEntity.ok(shiftService.getAllShifts());
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<ShiftResponseDTO>> getShiftsByDepartment(
            @PathVariable Integer departmentId) {

        return ResponseEntity.ok(
                shiftService.getShiftsByDepartment(departmentId)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<ShiftResponseDTO>> getShiftsByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return ResponseEntity.ok(shiftService.getShiftsByDate(date));
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<ShiftResponseDTO>> getShiftsByDateRange(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                shiftService.getShiftsByDateRange(startDate, endDate)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteShift(
            @PathVariable Integer id) {

        shiftService.deleteShift(id);

        return ResponseEntity.noContent().build();
    }
}
