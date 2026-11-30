
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RadiologyRequestRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyRequestResponseDTO;
import com.test1.hospital_management_system.Service.RadiologyRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/radiology-requests")
@RequiredArgsConstructor
public class RadiologyRequestController {

    private final RadiologyRequestService radiologyRequestService;

    // ADMIN or DOCTOR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyRequestResponseDTO> create(
            @Valid @RequestBody RadiologyRequestRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(radiologyRequestService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RADIOLOGY_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyRequestResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(radiologyRequestService.getById(id));
    }

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<List<RadiologyRequestResponseDTO>> getAll() {

        return ResponseEntity.ok(radiologyRequestService.getAll());
    }

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyRequestResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody RadiologyRequestRequestDTO request) {

        return ResponseEntity.ok(
                radiologyRequestService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        radiologyRequestService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
