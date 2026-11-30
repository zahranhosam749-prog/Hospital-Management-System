package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.AdmissionRequestDTO;
import com.test1.hospital_management_system.DTO.AdmissionResponseDTO;
import com.test1.hospital_management_system.Service.AdmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
public class AdmissionController {

    private final AdmissionService admissionService;

    // ADMIN, DOCTOR or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST')")
    public ResponseEntity<AdmissionResponseDTO> create(
            @Valid @RequestBody AdmissionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(admissionService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<List<AdmissionResponseDTO>> getAll() {
        return ResponseEntity.ok(admissionService.getAll());
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public ResponseEntity<AdmissionResponseDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(admissionService.getById(id));
    }

    // ADMIN or DOCTOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<AdmissionResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody AdmissionRequestDTO request) {
        return ResponseEntity.ok(admissionService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        admissionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}