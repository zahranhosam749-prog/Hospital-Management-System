
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PrescriptionRequestDTO;
import com.test1.hospital_management_system.DTO.PrescriptionResponseDTO;
import com.test1.hospital_management_system.Service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    // ADMIN or DOCTOR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public PrescriptionResponseDTO create(
            @Valid @RequestBody PrescriptionRequestDTO request) {
        return prescriptionService.create(request);
    }

    // ADMIN, DOCTOR, NURSE or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public PrescriptionResponseDTO findById(@PathVariable Integer id) {
        return prescriptionService.findById(id);
    }

    // ADMIN, DOCTOR, NURSE or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public List<PrescriptionResponseDTO> findAll() {
        return prescriptionService.getAll();
    }

    // ADMIN or DOCTOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public PrescriptionResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody PrescriptionRequestDTO request) {
        return prescriptionService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) {
        prescriptionService.deleteById(id);
    }
}
