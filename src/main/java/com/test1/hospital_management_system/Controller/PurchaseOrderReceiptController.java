
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PurchaseOrderReceiptResponseDTO;
import com.test1.hospital_management_system.Service.PurchaseOrderReceiptService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-order-receipts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
public class PurchaseOrderReceiptController {

    private final PurchaseOrderReceiptService receiptService;

    @GetMapping("/item/{itemId}")
    public ResponseEntity<List<PurchaseOrderReceiptResponseDTO>> getReceiptsByPurchaseOrderItem(
            @PathVariable Integer itemId) {

        return ResponseEntity.ok(
                receiptService.getReceiptsByPurchaseOrderItem(itemId)
        );
    }

    @GetMapping("/order/{purchaseOrderId}")
    public ResponseEntity<List<PurchaseOrderReceiptResponseDTO>> getReceiptsByPurchaseOrder(
            @PathVariable Integer purchaseOrderId) {

        return ResponseEntity.ok(
                receiptService.getReceiptsByPurchaseOrder(purchaseOrderId)
        );
    }
}
