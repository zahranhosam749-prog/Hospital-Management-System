
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.EmergencyTriageLevel;
import com.test1.hospital_management_system.Model.EmergencyVisitStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmergencyVisitResponseDTO {

    private Integer id;

    private Integer patientId;

    private Integer doctorId;

    private LocalDateTime arrivalTime;

    private EmergencyTriageLevel triageLevel;

    private String chiefComplaint;

    private EmergencyVisitStatus status;

    private String notes;
}
