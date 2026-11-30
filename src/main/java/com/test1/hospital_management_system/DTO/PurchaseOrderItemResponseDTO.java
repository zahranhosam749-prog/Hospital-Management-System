
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PurchaseOrderItem;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PurchaseOrderItemResponseDTO {

    private Integer id;

    private Integer purchaseOrderId;

    private Integer medicineId;

    private String medicineName;

    private Integer quantity;

    private Integer receivedQuantity;

    private BigDecimal unitPrice;

    private BigDecimal discountAmount;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private LocalDate expiryDate;

    private String batchNumber;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
