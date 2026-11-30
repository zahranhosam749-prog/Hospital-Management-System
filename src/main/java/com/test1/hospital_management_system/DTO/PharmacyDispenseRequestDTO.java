
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PharmacyDispenseRequestDTO {

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Integer patientId;

    @Positive(message = "Prescription ID must be positive")
    private Integer prescriptionId;

    @NotNull(message = "Warehouse ID is required")
    @Positive(message = "Warehouse ID must be positive")
    private Integer warehouseId;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;
}
