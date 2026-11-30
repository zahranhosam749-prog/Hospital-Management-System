
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabRequestItemRequestDTO {

    @NotNull(message = "Lab request ID is required")
    @Positive(message = "Lab request ID must be positive")
    private Integer labRequestId;

    @NotNull(message = "Lab test ID is required")
    @Positive(message = "Lab test ID must be positive")
    private Integer labTestId;
}
