package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class PatientResponseDTO {
    private Integer id;
    private String name;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String phone;
    private String address;
    private String bloodType;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private Integer userId;
}
