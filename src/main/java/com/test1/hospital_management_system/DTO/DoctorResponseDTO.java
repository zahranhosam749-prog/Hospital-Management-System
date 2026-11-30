package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class DoctorResponseDTO {
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String specialization;
    private String licenseNumber;
    private Integer yearsOfExperience;
    private String department;
    private Integer userId;

}
