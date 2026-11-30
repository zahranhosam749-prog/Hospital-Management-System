
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryResponseDTO {

    private Integer id;

    private Integer warehouseId;

    private String warehouseName;

    private Integer medicineId;

    private String medicineName;

    private Integer quantity;

    private Integer reservedQuantity;

    private Integer availableQuantity;

    private Integer minimumStockLevel;

    private Integer maximumStockLevel;

    private Integer reorderLevel;

    private LocalDateTime lastStockUpdate;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
