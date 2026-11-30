
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.InventoryRequestDTO;
import com.test1.hospital_management_system.DTO.InventoryResponseDTO;
import com.test1.hospital_management_system.Service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<InventoryResponseDTO> createInventory(
            @Valid @RequestBody InventoryRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createInventory(request));
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<InventoryResponseDTO>> getAllInventory() {

        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<InventoryResponseDTO> getInventoryById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(inventoryService.getInventoryById(id));
    }

    // ADMIN or PHARMACIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<InventoryResponseDTO> updateInventory(
            @PathVariable Integer id,
            @Valid @RequestBody InventoryRequestDTO request) {

        return ResponseEntity.ok(
                inventoryService.updateInventory(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInventory(
            @PathVariable Integer id) {

        inventoryService.deleteInventory(id);

        return ResponseEntity.noContent().build();
    }

    // ADMIN or PHARMACIST
    @GetMapping("/warehouse/{warehouseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<InventoryResponseDTO>> getInventoryByWarehouse(
            @PathVariable Integer warehouseId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByWarehouse(warehouseId)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<InventoryResponseDTO>> getInventoryByMedicine(
            @PathVariable Integer medicineId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByMedicine(medicineId)
        );
    }
}
