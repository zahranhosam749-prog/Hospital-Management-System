
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PurchaseOrderItemRequestDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderItemResponseDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderReceiptRequestDTO;
import com.test1.hospital_management_system.Service.PurchaseOrderItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-order-items")
@RequiredArgsConstructor
public class PurchaseOrderItemController {

    private final PurchaseOrderItemService purchaseOrderItemService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderItemResponseDTO> createItem(
            @Valid @RequestBody PurchaseOrderItemRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseOrderItemService.createItem(dto));
    }

    // ADMIN or PHARMACIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderItemResponseDTO> updateItem(
            @PathVariable Integer id,
            @Valid @RequestBody PurchaseOrderItemRequestDTO dto) {

        return ResponseEntity.ok(
                purchaseOrderItemService.updateItem(id, dto)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderItemResponseDTO> getItemById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                purchaseOrderItemService.getItemById(id)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderItemResponseDTO>> getAllItems() {

        return ResponseEntity.ok(
                purchaseOrderItemService.getAllItems()
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/purchase-order/{purchaseOrderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderItemResponseDTO>>
    getItemsByPurchaseOrder(@PathVariable Integer purchaseOrderId) {

        return ResponseEntity.ok(
                purchaseOrderItemService.getItemsByPurchaseOrder(purchaseOrderId)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderItemResponseDTO>>
    getItemsByMedicine(@PathVariable Integer medicineId) {

        return ResponseEntity.ok(
                purchaseOrderItemService.getItemsByMedicine(medicineId)
        );
    }

    // ADMIN or PHARMACIST
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Void> deleteItem(@PathVariable Integer id) {

        purchaseOrderItemService.deleteItem(id);

        return ResponseEntity.noContent().build();
    }
    // Receive Purchase Order Item
    @PostMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderItemResponseDTO> receiveItem(
            @PathVariable Integer id,
            @Valid @RequestBody PurchaseOrderReceiptRequestDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(purchaseOrderItemService.receiveItem(id, dto));
    }
}
