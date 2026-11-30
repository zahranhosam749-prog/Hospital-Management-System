
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabTestRequestDTO {

    @NotBlank(message = "Lab test name is required!")
    @Size(max = 150, message = "Name must not exceed 150 characters!")
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters!")
    private String description;

    @NotNull(message = "Price is required!")
    @DecimalMin(value = "0.00", message = "Price cannot be negative!")
    private BigDecimal price;
}
