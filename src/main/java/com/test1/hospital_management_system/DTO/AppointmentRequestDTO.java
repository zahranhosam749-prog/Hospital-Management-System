package com.test1.hospital_management_system.DTO;
import com.test1.hospital_management_system.Model.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalTime;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class AppointmentRequestDTO {
    @NotNull
    @Positive
    private Integer patientId;
    @NotNull
    private Integer doctorId;
    @NotNull
    private Integer departmentId;
    @NotNull
    private LocalDate appointmentDate;
    @NotNull
    private LocalTime appointmentTime;
    @Size(max = 255)
    private String reason;
    @NotNull
    private AppointmentStatus status;


}
