
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.LabTestRequestDTO;
import com.test1.hospital_management_system.DTO.LabTestResponseDTO;
import com.test1.hospital_management_system.Service.LabTestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab-tests")
@RequiredArgsConstructor
public class LabTestController {

    private final LabTestService labTestService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestResponseDTO> create(
            @Valid @RequestBody LabTestRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(labTestService.create(request));
    }

    // All authenticated users
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LabTestResponseDTO> findById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(labTestService.findById(id));
    }

    // All authenticated users
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LabTestResponseDTO>> findAll() {

        return ResponseEntity.ok(labTestService.findAll());
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody LabTestRequestDTO request) {

        return ResponseEntity.ok(labTestService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(
            @PathVariable Integer id) {

        labTestService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
