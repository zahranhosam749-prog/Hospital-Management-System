package com.test1.hospital_management_system.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PurchaseOrderReceiptResponseDTO {

    private Integer id;
    private Integer purchaseOrderItemId;
    private Integer warehouseId;
    private String warehouseName;
    private Integer stockMovementId;
    private Integer receivedById;
    private String receivedByName;
    private Integer quantity;
    private String batchNumber;
    private LocalDate expiryDate;
    private String notes;
    private String idempotencyKey;
    private LocalDateTime receivedAt;
}