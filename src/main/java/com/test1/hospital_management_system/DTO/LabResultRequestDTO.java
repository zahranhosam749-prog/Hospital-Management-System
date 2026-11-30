
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabResultRequestDTO {

    @NotNull(message = "Lab request item ID is required!")
    @Positive(message = "Lab request item ID must be positive!")
    private Integer labRequestItemId;

    @NotBlank(message = "Result value is required!")
    @Size(max = 500, message = "Result value must not exceed 500 characters!")
    private String resultValue;

    @Size(max = 255, message = "Reference range must not exceed 255 characters!")
    private String referenceRange;

    private LocalDateTime resultDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters!")
    private String notes;
}
