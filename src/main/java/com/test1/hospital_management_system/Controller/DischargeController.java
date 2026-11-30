package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.DischargeRequestDTO;
import com.test1.hospital_management_system.DTO.DischargeResponseDTO;
import com.test1.hospital_management_system.Service.DischargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discharges")
@RequiredArgsConstructor
public class DischargeController {

    private final DischargeService dischargeService;

    // ADMIN, DOCTOR or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST')")
    public ResponseEntity<DischargeResponseDTO> create(
            @Valid @RequestBody DischargeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dischargeService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<List<DischargeResponseDTO>> getAll() {
        return ResponseEntity.ok(dischargeService.getAll());
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<DischargeResponseDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(dischargeService.getById(id));
    }

    // ADMIN or DOCTOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<DischargeResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody DischargeRequestDTO request) {
        return ResponseEntity.ok(dischargeService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        dischargeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}