
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.SupplierRequestDTO;
import com.test1.hospital_management_system.DTO.SupplierResponseDTO;
import com.test1.hospital_management_system.Service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> createSupplier(
            @Valid @RequestBody SupplierRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(supplierService.createSupplier(dto));
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplierResponseDTO> updateSupplier(
            @PathVariable Integer id,
            @Valid @RequestBody SupplierRequestDTO dto) {

        return ResponseEntity.ok(
                supplierService.updateSupplier(id, dto)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<SupplierResponseDTO> getSupplierById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                supplierService.getSupplierById(id)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<SupplierResponseDTO>> getAllSuppliers() {

        return ResponseEntity.ok(
                supplierService.getAllSuppliers()
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSupplier(
            @PathVariable Integer id) {

        supplierService.deleteSupplier(id);

        return ResponseEntity.noContent().build();
    }
}
