
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PharmacyDispenseItemResponseDTO {

    private Integer id;

    private Integer pharmacyDispenseId;

    private Integer prescriptionItemId;

    private Integer medicineId;

    private String medicineName;

    private Integer medicineBatchId;

    private String batchNumber;

    private LocalDate expiryDate;

    private Integer stockMovementId;

    private Integer quantity;

    private LocalDateTime createdAt;
}
