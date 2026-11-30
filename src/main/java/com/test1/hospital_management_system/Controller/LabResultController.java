
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.LabResultRequestDTO;
import com.test1.hospital_management_system.DTO.LabResultResponseDTO;
import com.test1.hospital_management_system.Service.LabResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab-results")
@RequiredArgsConstructor
public class LabResultController {

    private final LabResultService labResultService;

    // ADMIN or LAB_TECHNICIAN
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabResultResponseDTO> create(
            @Valid @RequestBody LabResultRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(labResultService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabResultResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(labResultService.findById(id));
    }

    // ADMIN, DOCTOR or LAB_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabResultResponseDTO>> getAll() {

        return ResponseEntity.ok(labResultService.findAll());
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/lab-request-item/{labRequestItemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabResultResponseDTO>> getByLabRequestItemId(
            @PathVariable Integer labRequestItemId) {

        return ResponseEntity.ok(
                labResultService.findByLabRequestItemId(labRequestItemId)
        );
    }

    // ADMIN or LAB_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabResultResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody LabResultRequestDTO request) {

        return ResponseEntity.ok(labResultService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(
            @PathVariable Integer id) {

        labResultService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
