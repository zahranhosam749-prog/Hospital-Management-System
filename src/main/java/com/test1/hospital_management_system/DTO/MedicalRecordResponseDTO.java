package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MedicalRecordResponseDTO {
    private Integer id;

    private Integer patientId;
    private String patientName;

    private Integer doctorId;
    private String doctorName;

    private Integer appointmentId;
    private LocalDate appointmentDate;

    private String symptoms;
    private String diagnosis;
    private String notes;

    private LocalDateTime createdAt;
}
