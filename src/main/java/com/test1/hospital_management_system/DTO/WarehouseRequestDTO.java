
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.WarehouseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WarehouseRequestDTO {

    @NotBlank(message = "Warehouse name is required")
    @Size(max = 150, message = "Name must not exceed 150 characters")
    private String name;

    @Size(max = 255, message = "Location must not exceed 255 characters")
    private String location;

    @Positive(message = "Manager user ID must be positive")
    private Integer managerUserId;

    private WarehouseStatus status;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
