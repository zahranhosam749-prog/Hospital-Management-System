
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PrescriptionItemRequestDTO;
import com.test1.hospital_management_system.DTO.PrescriptionItemResponseDTO;
import com.test1.hospital_management_system.Service.PrescriptionItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prescription-items")
@RequiredArgsConstructor
public class PrescriptionItemController {

    private final PrescriptionItemService prescriptionItemService;

    // ADMIN or DOCTOR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public PrescriptionItemResponseDTO create(
            @Valid @RequestBody PrescriptionItemRequestDTO request) {
        return prescriptionItemService.create(request);
    }

    // ADMIN, DOCTOR, NURSE or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public PrescriptionItemResponseDTO findById(@PathVariable Integer id) {
        return prescriptionItemService.findById(id);
    }

    // ADMIN, DOCTOR, NURSE or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST')")
    public List<PrescriptionItemResponseDTO> findAll() {
        return prescriptionItemService.getAll();
    }

    // ADMIN or DOCTOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public PrescriptionItemResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody PrescriptionItemRequestDTO request) {
        return prescriptionItemService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) {
        prescriptionItemService.deleteById(id);
    }
}
