
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.MaintenanceStatus;
import com.test1.hospital_management_system.Model.MaintenanceType;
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
public class EquipmentMaintenanceResponseDTO {

    private Integer id;

    private Integer equipmentId;

    private MaintenanceType maintenanceType;

    private LocalDate maintenanceDate;

    private LocalDate nextMaintenanceDate;

    private String performedBy;

    private BigDecimal maintenanceCost;

    private String description;

    private String partsReplaced;

    private MaintenanceStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
