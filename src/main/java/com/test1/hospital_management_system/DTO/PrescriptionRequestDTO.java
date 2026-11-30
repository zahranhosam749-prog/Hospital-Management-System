package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionRequestDTO {
    private Integer patientId;
    private Integer doctorId;
    private Integer medicalRecordId;
    private LocalDate prescriptionDate;
    private String notes;
}
