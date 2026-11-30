package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.EmergencyVisitRequestDTO;
import com.test1.hospital_management_system.DTO.EmergencyVisitResponseDTO;
import com.test1.hospital_management_system.Service.EmergencyVisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emergency-visits")
@RequiredArgsConstructor
public class EmergencyVisitController {

    private final EmergencyVisitService emergencyVisitService;

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<EmergencyVisitResponseDTO> create(
            @Valid @RequestBody EmergencyVisitRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(emergencyVisitService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<List<EmergencyVisitResponseDTO>> getAll() {
        return ResponseEntity.ok(emergencyVisitService.getAll());
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<EmergencyVisitResponseDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(emergencyVisitService.getById(id));
    }

    // ADMIN, DOCTOR or NURSE
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EmergencyVisitResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody EmergencyVisitRequestDTO request) {
        return ResponseEntity.ok(
                emergencyVisitService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        emergencyVisitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}