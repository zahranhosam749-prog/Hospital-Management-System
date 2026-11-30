
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PurchaseOrderReceiptResponseDTO;
import com.test1.hospital_management_system.Model.PurchaseOrderItem;
import com.test1.hospital_management_system.Model.PurchaseOrderReceipt;
import com.test1.hospital_management_system.Repo.PurchaseOrderItemRepository;
import com.test1.hospital_management_system.Repo.PurchaseOrderReceiptRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOrderReceiptService {

    private final PurchaseOrderReceiptRepository receiptRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;

    public List<PurchaseOrderReceiptResponseDTO> getReceiptsByPurchaseOrderItem(Integer itemId) {

        if (!purchaseOrderItemRepository.existsById(itemId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Purchase order item not found"
            );
        }

        return receiptRepository
                .findByPurchaseOrderItemIdOrderByReceivedAtDesc(itemId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PurchaseOrderReceiptResponseDTO> getReceiptsByPurchaseOrder(Integer purchaseOrderId) {

        List<PurchaseOrderItem> items =
                purchaseOrderItemRepository.findByPurchaseOrderId(purchaseOrderId);

        if (items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Purchase order items not found"
            );
        }

        List<PurchaseOrderReceiptResponseDTO> receipts = new ArrayList<>();

        for (PurchaseOrderItem item : items) {
            List<PurchaseOrderReceipt> itemReceipts =
                    receiptRepository.findByPurchaseOrderItemIdOrderByReceivedAtDesc(item.getId());

            for (PurchaseOrderReceipt receipt : itemReceipts) {
                receipts.add(mapToResponse(receipt));
            }
        }

        return receipts;
    }

    private PurchaseOrderReceiptResponseDTO mapToResponse(PurchaseOrderReceipt receipt) {

        PurchaseOrderReceiptResponseDTO dto =
                new PurchaseOrderReceiptResponseDTO();

        dto.setId(receipt.getId());
        dto.setPurchaseOrderItemId(receipt.getPurchaseOrderItem().getId());
        dto.setWarehouseId(receipt.getWarehouse().getId());
        dto.setWarehouseName(receipt.getWarehouse().getName());
        dto.setStockMovementId(receipt.getStockMovement().getId());
        dto.setReceivedById(receipt.getReceivedBy().getId());
        dto.setReceivedByName(receipt.getReceivedBy().getName());
        dto.setQuantity(receipt.getQuantity());
        dto.setBatchNumber(receipt.getBatchNumber());
        dto.setExpiryDate(receipt.getExpiryDate());
        dto.setNotes(receipt.getNotes());
        dto.setIdempotencyKey(receipt.getIdempotencyKey());
        dto.setReceivedAt(receipt.getReceivedAt());

        return dto;
    }
}
