
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.EquipmentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MedicalEquipmentResponseDTO {

    private Integer id;

    private String name;

    private String equipmentCode;

    private String serialNumber;

    private String model;

    private String manufacturer;

    private String category;

    private Integer departmentId;

    private LocalDate purchaseDate;

    private BigDecimal purchasePrice;

    private LocalDate warrantyStartDate;

    private LocalDate warrantyEndDate;

    private EquipmentStatus status;

    private String location;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
