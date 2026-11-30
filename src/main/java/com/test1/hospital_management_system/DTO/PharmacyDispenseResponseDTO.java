
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PharmacyDispenseStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PharmacyDispenseResponseDTO {

    private Integer id;

    private Integer patientId;
    private String patientName;

    private Integer prescriptionId;

    private Integer warehouseId;
    private String warehouseName;

    private Integer dispensedById;
    private String dispensedByName;

    private LocalDateTime dispenseDate;

    private PharmacyDispenseStatus status;

    private String notes;

    private List<PharmacyDispenseItemResponseDTO> items;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
