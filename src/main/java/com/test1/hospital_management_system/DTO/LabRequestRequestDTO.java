
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.LabRequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabRequestRequestDTO {

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Integer patientId;

    @NotNull(message = "Doctor ID is required")
    @Positive(message = "Doctor ID must be positive")
    private Integer doctorId;

    @NotNull(message = "Request date is required")
    private LocalDate requestDate;

    private LabRequestStatus status;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
