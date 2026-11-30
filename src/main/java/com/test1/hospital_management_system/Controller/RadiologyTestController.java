
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RadiologyTestRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyTestResponseDTO;
import com.test1.hospital_management_system.Service.RadiologyTestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/radiology-tests")
@RequiredArgsConstructor
public class RadiologyTestController {

    private final RadiologyTestService radiologyTestService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RadiologyTestResponseDTO> create(
            @Valid @RequestBody RadiologyTestRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(radiologyTestService.create(request));
    }

    // All authenticated users
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RadiologyTestResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(radiologyTestService.getById(id));
    }

    // All authenticated users
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RadiologyTestResponseDTO>> getAll() {

        return ResponseEntity.ok(radiologyTestService.getAll());
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RadiologyTestResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody RadiologyTestRequestDTO request) {

        return ResponseEntity.ok(
                radiologyTestService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        radiologyTestService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
