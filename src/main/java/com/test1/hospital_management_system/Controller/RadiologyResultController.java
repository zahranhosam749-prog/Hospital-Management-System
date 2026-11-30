
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RadiologyResultRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyResultResponseDTO;
import com.test1.hospital_management_system.Service.RadiologyResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/radiology-results")
@RequiredArgsConstructor
public class RadiologyResultController {

    private final RadiologyResultService radiologyResultService;

    // ADMIN or RADIOLOGY_TECHNICIAN
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyResultResponseDTO> create(
            @Valid @RequestBody RadiologyResultRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(radiologyResultService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RADIOLOGY_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyResultResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                radiologyResultService.getById(id)
        );
    }

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<List<RadiologyResultResponseDTO>> getAll() {

        return ResponseEntity.ok(
                radiologyResultService.getAll()
        );
    }

    // ADMIN or RADIOLOGY_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyResultResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody RadiologyResultRequestDTO request) {

        return ResponseEntity.ok(
                radiologyResultService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        radiologyResultService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
