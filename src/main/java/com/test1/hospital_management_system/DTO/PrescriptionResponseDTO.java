package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponseDTO {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private Integer medicalRecordId;
    private LocalDate prescriptionDate;
    private String notes;
}
