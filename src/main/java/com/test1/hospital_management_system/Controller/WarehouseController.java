
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.WarehouseRequestDTO;
import com.test1.hospital_management_system.DTO.WarehouseResponseDTO;
import com.test1.hospital_management_system.Model.WarehouseStatus;
import com.test1.hospital_management_system.Service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WarehouseResponseDTO> createWarehouse(
            @Valid @RequestBody WarehouseRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(warehouseService.createWarehouse(dto));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WarehouseResponseDTO> updateWarehouse(
            @PathVariable Integer id,
            @Valid @RequestBody WarehouseRequestDTO dto) {

        return ResponseEntity.ok(
                warehouseService.updateWarehouse(id, dto)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<WarehouseResponseDTO> getWarehouseById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                warehouseService.getWarehouseById(id)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<WarehouseResponseDTO>> getAllWarehouses() {

        return ResponseEntity.ok(
                warehouseService.getAllWarehouses()
        );
    }

    // ADMIN only
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WarehouseResponseDTO> updateWarehouseStatus(
            @PathVariable Integer id,
            @RequestParam WarehouseStatus status) {

        return ResponseEntity.ok(
                warehouseService.updateWarehouseStatus(id, status)
        );
    }
}
