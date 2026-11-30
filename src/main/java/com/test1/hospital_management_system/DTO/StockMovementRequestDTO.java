
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.StockMovementType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class StockMovementRequestDTO {

    @NotNull(message = "Warehouse ID is required")
    @Positive(message = "Warehouse ID must be positive")
    private Integer warehouseId;

    @NotNull(message = "Medicine ID is required")
    @Positive(message = "Medicine ID must be positive")
    private Integer medicineId;

    @NotNull(message = "Movement type is required")
    private StockMovementType movementType;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @Size(max = 100, message = "Reference type must not exceed 100 characters")
    private String referenceType;

    @Positive(message = "Reference ID must be positive")
    private Integer referenceId;

    @Size(max = 100, message = "Batch number must not exceed 100 characters")
    private String batchNumber;

    private LocalDate expiryDate;

    @DecimalMin(value = "0.00", message = "Unit cost cannot be negative")
    private BigDecimal unitCost;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
