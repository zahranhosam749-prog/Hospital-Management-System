package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PatientRequestDTO;
import com.test1.hospital_management_system.DTO.PatientResponseDTO;
import com.test1.hospital_management_system.Service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponseDTO create(
            @Valid @RequestBody PatientRequestDTO request) {
        return patientService.create(request);
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public PatientResponseDTO getById(@PathVariable Integer id) {
        return patientService.getById(id);
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public List<PatientResponseDTO> getAll() {
        return patientService.getAll();
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public PatientResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody PatientRequestDTO request) {
        return patientService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        patientService.delete(id);
    }
}