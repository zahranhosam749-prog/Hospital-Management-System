
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PharmacyDispenseItemRequestDTO;
import com.test1.hospital_management_system.DTO.PharmacyDispenseItemResponseDTO;
import com.test1.hospital_management_system.Service.PharmacyDispenseItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy-dispense-items")
@RequiredArgsConstructor
public class PharmacyDispenseItemController {

    private final PharmacyDispenseItemService itemService;

    // ADD ITEM TO DISPENSE
    // ADMIN or PHARMACIST
    @PostMapping("/{dispenseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PharmacyDispenseItemResponseDTO>> createItem(
            @PathVariable Integer dispenseId,
            @Valid @RequestBody PharmacyDispenseItemRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemService.createItem(dispenseId, request));
    }

    // GET ITEM BY ID
    // ADMIN, PHARMACIST or DOCTOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'DOCTOR')")
    public ResponseEntity<PharmacyDispenseItemResponseDTO> getItemById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(itemService.getItemById(id));
    }

    // GET ITEMS BY DISPENSE
    // ADMIN, PHARMACIST or DOCTOR
    @GetMapping("/dispense/{dispenseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'DOCTOR')")
    public ResponseEntity<List<PharmacyDispenseItemResponseDTO>> getItemsByDispense(
            @PathVariable Integer dispenseId) {

        return ResponseEntity.ok(
                itemService.getItemsByDispense(dispenseId)
        );
    }

    // GET ITEMS BY PRESCRIPTION ITEM
    // ADMIN, PHARMACIST or DOCTOR
    @GetMapping("/prescription-item/{prescriptionItemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'DOCTOR')")
    public ResponseEntity<List<PharmacyDispenseItemResponseDTO>> getItemsByPrescriptionItem(
            @PathVariable Integer prescriptionItemId) {

        return ResponseEntity.ok(
                itemService.getItemsByPrescriptionItem(prescriptionItemId)
        );
    }

    // GET ITEMS BY MEDICINE BATCH
    // ADMIN or PHARMACIST
    @GetMapping("/batch/{batchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PharmacyDispenseItemResponseDTO>> getItemsByBatch(
            @PathVariable Integer batchId) {

        return ResponseEntity.ok(
                itemService.getItemsByBatch(batchId)
        );
    }
}
