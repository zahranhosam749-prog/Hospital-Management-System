package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PurchaseOrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PurchaseOrderResponseDTO {

    private Integer id;

    private Integer supplierId;

    private String supplierName;

    private String orderNumber;

    private LocalDateTime orderDate;

    private LocalDate expectedDeliveryDate;

    private BigDecimal subtotal;

    private BigDecimal discountAmount;

    private BigDecimal taxAmount;

    private BigDecimal shippingCost;

    private BigDecimal totalAmount;

    private PurchaseOrderStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}