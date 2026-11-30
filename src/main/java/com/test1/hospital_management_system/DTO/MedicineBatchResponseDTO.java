
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.MedicineBatchStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MedicineBatchResponseDTO {

    private Integer id;

    private Integer warehouseId;
    private String warehouseName;

    private Integer medicineId;
    private String medicineName;

    private String batchNumber;
    private LocalDate expiryDate;

    private Integer quantity;
    private Integer reservedQuantity;
    private Integer availableQuantity;

    private BigDecimal unitCost;

    private LocalDate receivedDate;

    private MedicineBatchStatus status;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
