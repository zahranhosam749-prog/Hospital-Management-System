
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class StockTransferItemRequestDTO {

    @NotNull(message = "Stock transfer ID is required")
    private Integer stockTransferId;

    @NotNull(message = "Medicine ID is required")
    private Integer medicineId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @Size(max = 100)
    private String batchNumber;

    private LocalDate expiryDate;

    @Size(max = 500)
    private String notes;
}
