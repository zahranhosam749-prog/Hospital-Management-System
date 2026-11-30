package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.LabRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabRequestResponseDTO {

    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private LocalDate requestDate;
    private LabRequestStatus status;
    private String notes;
}
