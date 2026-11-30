
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MedicalRecordRequestDTO {

    @NotNull(message = "Patient ID is required!")
    @Positive(message = "Patient ID must be positive!")
    private Integer patientId;

    @NotNull(message = "Doctor ID is required!")
    @Positive(message = "Doctor ID must be positive!")
    private Integer doctorId;

    @NotNull(message = "Appointment ID is required!")
    @Positive(message = "Appointment ID must be positive!")
    private Integer appointmentId;

    @Size(max = 500, message = "Symptoms must not exceed 500 characters!")
    private String symptoms;

    @Size(max = 500, message = "Diagnosis must not exceed 500 characters!")
    private String diagnosis;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters!")
    private String notes;
}
