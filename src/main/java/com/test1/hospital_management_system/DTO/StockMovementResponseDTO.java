
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.StockMovementType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class StockMovementResponseDTO {

    private Integer id;

    private Integer warehouseId;
    private String warehouseName;

    private Integer medicineId;
    private String medicineName;

    private StockMovementType movementType;

    private Integer quantity;

    private String referenceType;
    private Integer referenceId;

    private String batchNumber;
    private LocalDate expiryDate;

    private BigDecimal unitCost;

    private LocalDateTime movementDate;

    private Integer performedById;
    private String performedByName;

    private String notes;

    private LocalDateTime createdAt;
}
