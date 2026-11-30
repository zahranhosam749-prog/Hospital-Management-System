
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.LabRequestItemRequestDTO;
import com.test1.hospital_management_system.DTO.LabRequestItemResponseDTO;
import com.test1.hospital_management_system.Service.LabRequestItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab-request-items")
@RequiredArgsConstructor
public class LabRequestItemController {

    private final LabRequestItemService labRequestItemService;

    // ADMIN, DOCTOR or LAB_TECHNICIAN
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabRequestItemResponseDTO> create(
            @Valid @RequestBody LabRequestItemRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(labRequestItemService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestItemResponseDTO>> findAll() {

        return ResponseEntity.ok(labRequestItemService.findAll());
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabRequestItemResponseDTO> findById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(labRequestItemService.findById(id));
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/lab-request/{labRequestId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestItemResponseDTO>> findByLabRequestId(
            @PathVariable Integer labRequestId) {

        return ResponseEntity.ok(
                labRequestItemService.findByLabRequestId(labRequestId)
        );
    }

    // ADMIN, DOCTOR or LAB_TECHNICIAN
    @GetMapping("/lab-test/{labTestId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestItemResponseDTO>> findByLabTestId(
            @PathVariable Integer labTestId) {

        return ResponseEntity.ok(
                labRequestItemService.findByLabTestId(labTestId)
        );
    }

    // ADMIN, DOCTOR or LAB_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabRequestItemResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody LabRequestItemRequestDTO request) {

        return ResponseEntity.ok(
                labRequestItemService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(
            @PathVariable Integer id) {

        labRequestItemService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
