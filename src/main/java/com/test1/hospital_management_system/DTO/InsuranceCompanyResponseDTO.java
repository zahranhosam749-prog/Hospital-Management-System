
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InsuranceCompanyStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InsuranceCompanyResponseDTO {

    private Integer id;

    private String name;

    private String phone;

    private String email;

    private String address;

    private String contactPerson;

    private InsuranceCompanyStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
