package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.BedRequestDTO;
import com.test1.hospital_management_system.DTO.BedResponseDTO;
import com.test1.hospital_management_system.Service.BedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beds")
@RequiredArgsConstructor
public class BedController {

    private final BedService bedService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BedResponseDTO> create(
            @Valid @RequestBody BedRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bedService.create(request));
    }

    // Any authenticated user
    @GetMapping
    public ResponseEntity<List<BedResponseDTO>> getAll() {
        return ResponseEntity.ok(bedService.getAll());
    }

    // Any authenticated user
    @GetMapping("/{id}")
    public ResponseEntity<BedResponseDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(bedService.getById(id));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BedResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody BedRequestDTO request) {
        return ResponseEntity.ok(bedService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        bedService.delete(id);
        return ResponseEntity.noContent().build();
    }
}