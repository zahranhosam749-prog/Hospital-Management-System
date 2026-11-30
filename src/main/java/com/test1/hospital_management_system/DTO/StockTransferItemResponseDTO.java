
package com.test1.hospital_management_system.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class StockTransferItemResponseDTO {

    private Integer id;

    private Integer stockTransferId;
    private String transferNumber;

    private Integer medicineId;
    private String medicineName;

    private Integer quantity;

    private Integer receivedQuantity;

    private String batchNumber;

    private LocalDate expiryDate;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
