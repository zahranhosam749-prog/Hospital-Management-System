package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NurseResponseDTO {
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String licenseNumber;
    private String department;
    private Integer userId;
}
