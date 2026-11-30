
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PurchaseOrderItemRequestDTO {

    @NotNull(message = "Purchase order ID is required")
    @Positive(message = "Purchase order ID must be positive")
    private Integer purchaseOrderId;

    @NotNull(message = "Medicine ID is required")
    @Positive(message = "Medicine ID must be positive")
    private Integer medicineId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than zero")
    private BigDecimal unitPrice;

    @NotNull(message = "Discount amount is required")
    @DecimalMin(value = "0.00", message = "Discount cannot be negative")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Tax amount is required")
    @DecimalMin(value = "0.00", message = "Tax cannot be negative")
    private BigDecimal taxAmount = BigDecimal.ZERO;

    private LocalDate expiryDate;

    @Size(max = 100, message = "Batch number must not exceed 100 characters")
    private String batchNumber;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
