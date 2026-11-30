
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryRequestDTO {

    @NotNull(message = "Warehouse ID is required")
    @Positive(message = "Warehouse ID must be positive")
    private Integer warehouseId;

    @NotNull(message = "Medicine ID is required")
    @Positive(message = "Medicine ID must be positive")
    private Integer medicineId;

    private Integer minimumStockLevel;

    private Integer maximumStockLevel;

    private Integer reorderLevel;

    private String notes;
}
