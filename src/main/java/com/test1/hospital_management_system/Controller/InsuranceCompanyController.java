
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.InsuranceCompanyRequestDTO;
import com.test1.hospital_management_system.DTO.InsuranceCompanyResponseDTO;
import com.test1.hospital_management_system.Model.InsuranceCompanyStatus;
import com.test1.hospital_management_system.Service.InsuranceCompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance-companies")
@RequiredArgsConstructor
public class InsuranceCompanyController {

    private final InsuranceCompanyService insuranceCompanyService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceCompanyResponseDTO> createInsuranceCompany(
            @Valid @RequestBody InsuranceCompanyRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(insuranceCompanyService.createInsuranceCompany(dto));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceCompanyResponseDTO> updateInsuranceCompany(
            @PathVariable Integer id,
            @Valid @RequestBody InsuranceCompanyRequestDTO dto) {

        return ResponseEntity.ok(
                insuranceCompanyService.updateInsuranceCompany(id, dto)
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<InsuranceCompanyResponseDTO> getInsuranceCompanyById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                insuranceCompanyService.getInsuranceCompanyById(id)
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<List<InsuranceCompanyResponseDTO>> getAllInsuranceCompanies() {

        return ResponseEntity.ok(
                insuranceCompanyService.getAllInsuranceCompanies()
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<InsuranceCompanyResponseDTO> getInsuranceCompanyByName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                insuranceCompanyService.getInsuranceCompanyByName(name)
        );
    }

    // ADMIN only
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceCompanyResponseDTO> updateInsuranceCompanyStatus(
            @PathVariable Integer id,
            @RequestParam InsuranceCompanyStatus status) {

        return ResponseEntity.ok(
                insuranceCompanyService.updateInsuranceCompanyStatus(id, status)
        );
    }
}
