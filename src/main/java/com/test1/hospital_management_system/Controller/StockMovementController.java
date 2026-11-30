
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.StockMovementRequestDTO;
import com.test1.hospital_management_system.DTO.StockMovementResponseDTO;
import com.test1.hospital_management_system.Model.StockMovementType;
import com.test1.hospital_management_system.Service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockMovementResponseDTO> create(
            @Valid @RequestBody StockMovementRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stockMovementService.create(request));
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockMovementResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(stockMovementService.getById(id));
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockMovementResponseDTO>> getAll() {

        return ResponseEntity.ok(stockMovementService.getAll());
    }

    // ADMIN or PHARMACIST
    @GetMapping("/warehouse/{warehouseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockMovementResponseDTO>> getByWarehouseId(
            @PathVariable Integer warehouseId) {

        return ResponseEntity.ok(
                stockMovementService.getByWarehouseId(warehouseId)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockMovementResponseDTO>> getByMedicineId(
            @PathVariable Integer medicineId) {

        return ResponseEntity.ok(
                stockMovementService.getByMedicineId(medicineId)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/type/{movementType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockMovementResponseDTO>> getByMovementType(
            @PathVariable StockMovementType movementType) {

        return ResponseEntity.ok(
                stockMovementService.getByMovementType(movementType)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/reference")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockMovementResponseDTO>> getByReference(
            @RequestParam String referenceType,
            @RequestParam Integer referenceId) {

        return ResponseEntity.ok(
                stockMovementService.getByReference(
                        referenceType,
                        referenceId
                )
        );
    }
}
