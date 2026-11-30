
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PharmacyDispenseRequestDTO;
import com.test1.hospital_management_system.DTO.PharmacyDispenseResponseDTO;
import com.test1.hospital_management_system.Model.PharmacyDispenseStatus;
import com.test1.hospital_management_system.Service.PharmacyDispenseService;
import com.test1.hospital_management_system.Service.PharmacyDispenseItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy-dispenses")
@RequiredArgsConstructor
public class PharmacyDispenseController {

    private final PharmacyDispenseService pharmacyDispenseService;
    private final PharmacyDispenseItemService pharmacyDispenseItemService;

    // CREATE DISPENSE
    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PharmacyDispenseResponseDTO> createDispense(
            @Valid @RequestBody PharmacyDispenseRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pharmacyDispenseService.createDispense(dto));
    }

    // GET DISPENSE BY ID
    // ADMIN, PHARMACIST or DOCTOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'DOCTOR')")
    public ResponseEntity<PharmacyDispenseResponseDTO> getDispenseById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                pharmacyDispenseService.getDispenseById(id)
        );
    }

    // GET ALL DISPENSES
    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PharmacyDispenseResponseDTO>> getAllDispenses() {

        return ResponseEntity.ok(
                pharmacyDispenseService.getAllDispenses()
        );
    }

    // GET DISPENSES BY PATIENT
    // ADMIN, PHARMACIST or DOCTOR
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'DOCTOR')")
    public ResponseEntity<List<PharmacyDispenseResponseDTO>> getDispensesByPatient(
            @PathVariable Integer patientId) {

        return ResponseEntity.ok(
                pharmacyDispenseService.getDispensesByPatient(patientId)
        );
    }

    // GET DISPENSES BY STATUS
    // ADMIN or PHARMACIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PharmacyDispenseResponseDTO>> getDispensesByStatus(
            @PathVariable PharmacyDispenseStatus status) {

        return ResponseEntity.ok(
                pharmacyDispenseService.getDispensesByStatus(status)
        );
    }

    // CANCEL DISPENSE
    // ADMIN or PHARMACIST
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PharmacyDispenseResponseDTO> cancelDispense(
            @PathVariable Integer id,
            @RequestParam PharmacyDispenseStatus status) {

        if (status != PharmacyDispenseStatus.CANCELLED) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only CANCELLED status is allowed through this endpoint"
            );
        }

        return ResponseEntity.ok(
                pharmacyDispenseService.updateStatus(id, status)
        );
    }

    // COMPLETE DISPENSE
    // ADMIN or PHARMACIST
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Void> completeDispense(
            @PathVariable Integer id) {

        pharmacyDispenseItemService.completeDispense(id);

        return ResponseEntity.noContent().build();
    }

    // DELETE DISPENSE
    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDispense(
            @PathVariable Integer id) {

        pharmacyDispenseService.deleteDispense(id);

        return ResponseEntity.noContent().build();
    }
}
