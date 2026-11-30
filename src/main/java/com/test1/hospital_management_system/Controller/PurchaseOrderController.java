
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PurchaseOrderRequestDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderResponseDTO;
import com.test1.hospital_management_system.Model.PurchaseOrderStatus;
import com.test1.hospital_management_system.Service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> createPurchaseOrder(
            @Valid @RequestBody PurchaseOrderRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseOrderService.createPurchaseOrder(dto));
    }

    // ADMIN or PHARMACIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> updatePurchaseOrder(
            @PathVariable Integer id,
            @Valid @RequestBody PurchaseOrderRequestDTO dto) {

        return ResponseEntity.ok(
                purchaseOrderService.updatePurchaseOrder(id, dto)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> getPurchaseOrderById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                purchaseOrderService.getPurchaseOrderById(id)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderResponseDTO>> getAllPurchaseOrders() {

        return ResponseEntity.ok(
                purchaseOrderService.getAllPurchaseOrders()
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderResponseDTO>> getBySupplierId(
            @PathVariable Integer supplierId) {

        return ResponseEntity.ok(
                purchaseOrderService.getBySupplierId(supplierId)
        );
    }

    // ADMIN or PHARMACIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<PurchaseOrderResponseDTO>> getByStatus(
            @PathVariable PurchaseOrderStatus status) {

        return ResponseEntity.ok(
                purchaseOrderService.getByStatus(status)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePurchaseOrder(
            @PathVariable Integer id) {

        purchaseOrderService.deletePurchaseOrder(id);

        return ResponseEntity.noContent().build();
    }

    // Submit Purchase Order
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> submitPurchaseOrder(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                purchaseOrderService.submitPurchaseOrder(id)
        );
    }

    // Approve Purchase Order
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PurchaseOrderResponseDTO> approvePurchaseOrder(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                purchaseOrderService.approvePurchaseOrder(id)
        );
    }

    // Mark Purchase Order As Ordered
    @PostMapping("/{id}/mark-ordered")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> markPurchaseOrderAsOrdered(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                purchaseOrderService.markPurchaseOrderAsOrdered(id)
        );
    }
}
