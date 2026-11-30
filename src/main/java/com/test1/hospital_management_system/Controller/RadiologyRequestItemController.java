
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RadiologyRequestItemRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyRequestItemResponseDTO;
import com.test1.hospital_management_system.Service.RadiologyRequestItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/radiology-request-items")
@RequiredArgsConstructor
public class RadiologyRequestItemController {

    private final RadiologyRequestItemService radiologyRequestItemService;

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyRequestItemResponseDTO> create(
            @Valid @RequestBody RadiologyRequestItemRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(radiologyRequestItemService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or RADIOLOGY_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyRequestItemResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                radiologyRequestItemService.getById(id)
        );
    }

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<List<RadiologyRequestItemResponseDTO>> getAll() {

        return ResponseEntity.ok(
                radiologyRequestItemService.getAll()
        );
    }

    // ADMIN, DOCTOR or RADIOLOGY_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RADIOLOGY_TECHNICIAN')")
    public ResponseEntity<RadiologyRequestItemResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody RadiologyRequestItemRequestDTO request) {

        return ResponseEntity.ok(
                radiologyRequestItemService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        radiologyRequestItemService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
