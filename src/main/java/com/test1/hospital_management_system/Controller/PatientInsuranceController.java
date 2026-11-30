
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PatientInsuranceRequestDTO;
import com.test1.hospital_management_system.DTO.PatientInsuranceResponseDTO;
import com.test1.hospital_management_system.Service.PatientInsuranceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patient-insurances")
@RequiredArgsConstructor
public class PatientInsuranceController {

    private final PatientInsuranceService patientInsuranceService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientInsuranceResponseDTO create(
            @Valid @RequestBody PatientInsuranceRequestDTO request) {

        return patientInsuranceService.create(request);
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public PatientInsuranceResponseDTO getById(@PathVariable Integer id) {

        return patientInsuranceService.getById(id);
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public List<PatientInsuranceResponseDTO> getAll() {

        return patientInsuranceService.getAll();
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public PatientInsuranceResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody PatientInsuranceRequestDTO request) {

        return patientInsuranceService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {

        patientInsuranceService.delete(id);
    }
}
