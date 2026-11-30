
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.AdmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdmissionResponseDTO {

    private Integer id;

    private Integer patientId;

    private Integer doctorId;

    private Integer roomId;

    private Integer bedId;

    private LocalDateTime admissionDate;

    private String reason;

    private AdmissionStatus status;

    private String notes;
}
