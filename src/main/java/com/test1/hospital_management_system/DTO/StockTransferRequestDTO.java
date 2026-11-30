
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockTransferRequestDTO {

    @NotBlank(message = "Transfer number is required")
    @Size(max = 100, message = "Transfer number must not exceed 100 characters")
    private String transferNumber;

    @NotNull(message = "Source warehouse ID is required")
    @Positive(message = "Source warehouse ID must be positive")
    private Integer sourceWarehouseId;

    @NotNull(message = "Destination warehouse ID is required")
    @Positive(message = "Destination warehouse ID must be positive")
    private Integer destinationWarehouseId;

    @Positive(message = "Requested by ID must be positive")
    private Integer requestedById;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
