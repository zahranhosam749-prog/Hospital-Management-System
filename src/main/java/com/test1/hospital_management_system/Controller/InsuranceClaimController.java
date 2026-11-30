
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.InsuranceClaimRequestDTO;
import com.test1.hospital_management_system.DTO.InsuranceClaimResponseDTO;
import com.test1.hospital_management_system.Service.InsuranceClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance-claims")
@RequiredArgsConstructor
public class InsuranceClaimController {

    private final InsuranceClaimService insuranceClaimService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InsuranceClaimResponseDTO> createClaim(
            @Valid @RequestBody InsuranceClaimRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(insuranceClaimService.createClaim(request));
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<InsuranceClaimResponseDTO>> getAllClaims() {

        return ResponseEntity.ok(insuranceClaimService.getAllClaims());
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InsuranceClaimResponseDTO> getClaimById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(insuranceClaimService.getClaimById(id));
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InsuranceClaimResponseDTO> updateClaim(
            @PathVariable Integer id,
            @Valid @RequestBody InsuranceClaimRequestDTO request) {

        return ResponseEntity.ok(
                insuranceClaimService.updateClaim(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClaim(@PathVariable Integer id) {

        insuranceClaimService.deleteClaim(id);

        return ResponseEntity.noContent().build();
    }
}
