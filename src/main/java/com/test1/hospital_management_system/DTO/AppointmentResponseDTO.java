package com.test1.hospital_management_system.DTO;
import com.test1.hospital_management_system.Model.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentResponseDTO {
    private Integer id;

    private Integer patientId;
    private String patientName;

    private Integer doctorId;
    private String doctorName;

    private Integer departmentId;
    private String departmentName;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    private String reason;

    private AppointmentStatus status;
}
