package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PurchaseOrderRequestDTO {

    @NotNull(message = "Supplier ID is required")
    @Positive(message = "Supplier ID must be positive")
    private Integer supplierId;

    @NotBlank(message = "Order number is required")
    @Size(max = 100)
    private String orderNumber;

    private LocalDate expectedDeliveryDate;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Size(max = 1000)
    private String notes;
}